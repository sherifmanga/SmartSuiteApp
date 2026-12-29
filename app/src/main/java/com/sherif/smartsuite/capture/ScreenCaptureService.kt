package com.sherif.smartsuite.capture

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.PixelFormat
import android.hardware.display.DisplayManager
import android.media.ImageReader
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager
import android.net.Uri
import android.os.Build
import android.os.IBinder
import android.provider.DocumentsContract
import android.provider.Settings
import android.util.Log
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.app.NotificationCompat
import androidx.core.content.FileProvider
import com.sherif.smartsuite.MainActivity
import com.sherif.smartsuite.R
import java.io.File

/**
 * Owns the MediaProjection session: video recording, single screenshots, pause/resume and the
 * floating menu. Runs as a foreground service with foregroundServiceType="mediaProjection".
 */
class ScreenCaptureService : Service() {

    private var projection: MediaProjection? = null
    private var recorder: ScreenRecorder? = null
    private var currentFile: File? = null
    private var bubble: View? = null
    private var pauseLabel: TextView? = null
    private var windowManager: WindowManager? = null
    private var paused = false

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        createChannel()
        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START -> handleStart(intent)
            ACTION_TOGGLE_VIDEO -> if (recorder != null) stopVideo() else startVideo()
            ACTION_SCREENSHOT -> captureScreenshot()
            ACTION_TOGGLE_PAUSE -> togglePause()
            ACTION_STOP -> stopEverything()
            else -> Unit
        }
        return START_NOT_STICKY
    }

    private fun handleStart(intent: Intent) {
        startForegroundSafely()
        val resultCode = intent.getIntExtra(EXTRA_RESULT_CODE, 0)
        @Suppress("DEPRECATION")
        val data: Intent? = intent.getParcelableExtra(EXTRA_DATA)
        if (data == null) {
            CaptureState.setError(getString(R.string.capture_error_start, "missing projection data"))
            stopSelf()
            return
        }
        val manager = getSystemService(MediaProjectionManager::class.java)
        val mediaProjection = runCatching { manager.getMediaProjection(resultCode, data) }.getOrNull()
        if (mediaProjection == null) {
            CaptureState.setError(getString(R.string.capture_error_start, "projection denied"))
            stopSelf()
            return
        }
        projection = mediaProjection
        mediaProjection.registerCallback(object : MediaProjection.Callback() {
            override fun onStop() {
                stopEverything()
            }
        }, null)
        showBubble()
        startVideo()
    }

    private fun startVideo() {
        val mediaProjection = projection ?: return
        val metrics = resources.displayMetrics
        val width = (metrics.widthPixels / 16) * 16
        val height = (metrics.heightPixels / 16) * 16
        val file = File(cacheDir, "recording_${System.currentTimeMillis()}.mp4")
        val newRecorder = runCatching {
            ScreenRecorder(mediaProjection, width, height, metrics.densityDpi, file)
        }.getOrNull()
        if (newRecorder == null) {
            CaptureState.setError(getString(R.string.capture_error_codec))
            return
        }
        val started = runCatching { newRecorder.start() }
        if (started.isFailure) {
            CaptureState.setError(
                getString(R.string.capture_error_start, started.exceptionOrNull()?.message ?: "encoder")
            )
            runCatching { newRecorder.stop() }
            return
        }
        recorder = newRecorder
        currentFile = file
        paused = false
        CaptureState.codec.value = started.getOrNull()
        CaptureState.error.value = null
        CaptureState.isRecording.value = true
        CaptureState.isPaused.value = false
    }

    private fun stopVideo() {
        val active = recorder ?: return
        val file = currentFile
        recorder = null
        paused = false
        runCatching { active.stop() }
        if (file != null && file.exists() && file.length() > 0) {
            persist(file, "SmartSuite_${System.currentTimeMillis()}.mp4", "video/mp4", "mp4")
        }
        CaptureState.isRecording.value = false
        CaptureState.isPaused.value = false
    }

    private fun togglePause() {
        val active = recorder ?: return
        paused = !paused
        if (paused) active.pause() else active.resume()
        CaptureState.isPaused.value = paused
        pauseLabel?.text = getString(if (paused) R.string.capture_resume else R.string.capture_pause)
    }

    private fun captureScreenshot() {
        val mediaProjection = projection
        if (mediaProjection == null) {
            CaptureState.setError(getString(R.string.capture_error_start, "no projection"))
            return
        }
        val metrics = resources.displayMetrics
        val width = (metrics.widthPixels / 2) * 2
        val height = (metrics.heightPixels / 2) * 2
        val reader = ImageReader.newInstance(width, height, PixelFormat.RGBA_8888, 2)
        val display = mediaProjection.createVirtualDisplay(
            "SmartSuiteShot",
            width,
            height,
            metrics.densityDpi,
            DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,
            reader.surface,
            null,
            null
        )
        reader.setOnImageAvailableListener({ source ->
            val image = runCatching { source.acquireLatestImage() }.getOrNull()
            if (image != null) {
                runCatching {
                    val plane = image.planes[0]
                    val pixelStride = plane.pixelStride
                    val rowStride = plane.rowStride
                    val rowPadding = rowStride - pixelStride * width
                    val padded = Bitmap.createBitmap(
                        width + rowPadding / pixelStride,
                        height,
                        Bitmap.Config.ARGB_8888
                    )
                    padded.copyPixelsFromBuffer(plane.buffer)
                    val cropped = Bitmap.createBitmap(padded, 0, 0, width, height)
                    val file = File(cacheDir, "shot_${System.currentTimeMillis()}.png")
                    file.outputStream().use { cropped.compress(Bitmap.CompressFormat.PNG, 100, it) }
                    padded.recycle()
                    cropped.recycle()
                    persist(file, file.name.replace("shot_", "SmartSuite_Shot_"), "image/png", "png")
                }.onFailure { Log.w(TAG, "screenshot failed", it) }
                image.close()
            }
            runCatching { source.close() }
            runCatching { display.release() }
        }, null)
    }

    private fun startForegroundSafely() {
        val notification = buildNotification()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
    }

    private fun buildNotification(): Notification {
        val stopIntent = PendingIntent.getService(
            this,
            1,
            Intent(this, ScreenCaptureService::class.java).setAction(ACTION_STOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val openIntent = PendingIntent.getActivity(
            this,
            2,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle(getString(R.string.capture_notification_title))
            .setContentText(getString(R.string.capture_notification_text))
            .setSmallIcon(android.R.drawable.presence_video_online)
            .setOngoing(true)
            .setContentIntent(openIntent)
            .addAction(0, getString(R.string.capture_notification_stop), stopIntent)
            .build()
    }

    private fun createChannel() {
        val manager = getSystemService(NotificationManager::class.java)
        if (manager.getNotificationChannel(CHANNEL_ID) == null) {
            manager.createNotificationChannel(
                NotificationChannel(
                    CHANNEL_ID,
                    getString(R.string.capture_channel_name),
                    NotificationManager.IMPORTANCE_LOW
                )
            )
        }
    }

    private fun showBubble() {
        if (!CapturePrefs.overlayEnabled(this) || !Settings.canDrawOverlays(this)) return
        val manager = windowManager ?: return
        if (bubble != null) return

        val column = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#E63B2A55"))
            setPadding(12, 12, 12, 12)
        }
        fun item(labelRes: Int, action: String): TextView = TextView(this).apply {
            text = getString(labelRes)
            setTextColor(Color.WHITE)
            setPadding(16, 12, 16, 12)
            setOnClickListener { onStartCommand(Intent(this@ScreenCaptureService, ScreenCaptureService::class.java).setAction(action), 0, 0) }
            column.addView(this)
        }
        item(R.string.capture_menu_video, ACTION_TOGGLE_VIDEO)
        item(R.string.capture_menu_image, ACTION_SCREENSHOT)
        pauseLabel = item(R.string.capture_menu_pause, ACTION_TOGGLE_PAUSE)
        item(R.string.capture_menu_stop, ACTION_STOP)

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = (if (CapturePrefs.overlayOnLeft(this@ScreenCaptureService)) Gravity.START else Gravity.END) or
                Gravity.CENTER_VERTICAL
            x = 24
        }
        runCatching { manager.addView(column, params) }
        bubble = column
    }

    private fun removeBubble() {
        val view = bubble ?: return
        runCatching { windowManager?.removeView(view) }
        bubble = null
        pauseLabel = null
    }

    private fun persist(file: File, name: String, mime: String, extension: String) {
        val folder = CapturePrefs.folderUri(this)
        val savedUri = if (folder != null) copyToFolder(file, folder, name, mime) else null
        val finalUri = savedUri ?: copyToAppStorage(file, name)
        if (finalUri == null) {
            CaptureState.setError(getString(R.string.capture_error_write))
            return
        }
        RecordingsStore.add(this, name, finalUri, file.length())
        CaptureState.lastSaved.value = name
        runCatching { file.delete() }
    }

    private fun copyToFolder(file: File, folder: Uri, name: String, mime: String): String? = runCatching {
        val documentUri = DocumentsContract.createDocument(contentResolver, folder, mime, name)
            ?: return@runCatching null
        contentResolver.openOutputStream(documentUri)?.use { output ->
            file.inputStream().use { input -> input.copyTo(output) }
        } ?: return@runCatching null
        documentUri.toString()
    }.getOrNull()

    private fun copyToAppStorage(file: File, name: String): String? = runCatching {
        val dir = File(filesDir, "recordings").apply { mkdirs() }
        val destination = File(dir, name)
        file.copyTo(destination, overwrite = true)
        FileProvider.getUriForFile(this, "$packageName.fileprovider", destination).toString()
    }.getOrNull()

    private fun stopEverything() {
        stopVideo()
        runCatching { projection?.stop() }
        projection = null
        removeBubble()
        CaptureState.isRecording.value = false
        CaptureState.isPaused.value = false
        stopForeground(true)
        stopSelf()
    }

    override fun onDestroy() {
        removeBubble()
        runCatching { recorder?.stop() }
        runCatching { projection?.stop() }
        CaptureState.isRecording.value = false
        CaptureState.isPaused.value = false
        super.onDestroy()
    }

    companion object {
        private const val TAG = "ScreenCaptureService"
        private const val CHANNEL_ID = "smart_suite_capture"
        private const val NOTIFICATION_ID = 4211
        const val ACTION_START = "com.sherif.smartsuite.capture.START"
        const val ACTION_STOP = "com.sherif.smartsuite.capture.STOP"
        const val ACTION_TOGGLE_VIDEO = "com.sherif.smartsuite.capture.TOGGLE_VIDEO"
        const val ACTION_SCREENSHOT = "com.sherif.smartsuite.capture.SCREENSHOT"
        const val ACTION_TOGGLE_PAUSE = "com.sherif.smartsuite.capture.TOGGLE_PAUSE"
        const val EXTRA_RESULT_CODE = "result_code"
        const val EXTRA_DATA = "result_data"

        fun start(context: Context, resultCode: Int, data: Intent) {
            val intent = Intent(context, ScreenCaptureService::class.java).apply {
                action = ACTION_START
                putExtra(EXTRA_RESULT_CODE, resultCode)
                putExtra(EXTRA_DATA, data)
            }
            context.startForegroundService(intent)
        }

        fun screenshot(context: Context) = send(context, ACTION_SCREENSHOT)
        fun togglePause(context: Context) = send(context, ACTION_TOGGLE_PAUSE)
        fun toggleVideo(context: Context) = send(context, ACTION_TOGGLE_VIDEO)

        fun stop(context: Context) = send(context, ACTION_STOP)

        private fun send(context: Context, action: String) {
            val intent = Intent(context, ScreenCaptureService::class.java).apply { this.action = action }
            runCatching { context.startService(intent) }
                .onFailure { Log.w(TAG, "action $action failed", it) }
        }
    }
}
