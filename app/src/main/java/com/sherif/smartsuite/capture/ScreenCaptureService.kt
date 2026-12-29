package com.sherif.smartsuite.capture

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.Color
import android.graphics.PixelFormat
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager
import android.net.Uri
import android.os.Build
import android.os.IBinder
import android.provider.DocumentsContract
import android.provider.Settings
import android.util.DisplayMetrics
import android.util.Log
import android.view.Gravity
import android.view.WindowManager
import android.widget.TextView
import androidx.core.app.NotificationCompat
import androidx.core.content.FileProvider
import com.sherif.smartsuite.MainActivity
import com.sherif.smartsuite.R
import java.io.File

class ScreenCaptureService : Service() {

    private var projection: MediaProjection? = null
    private var recorder: ScreenRecorder? = null
    private var currentFile: File? = null
    private var bubble: TextView? = null
    private var windowManager: WindowManager? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        createChannel()
        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START -> handleStart(intent)
            ACTION_STOP -> stopRecording()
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
                stopRecording()
            }
        }, null)

        val metrics = resources.displayMetrics
        val width = (metrics.widthPixels / 16) * 16
        val height = (metrics.heightPixels / 16) * 16
        val file = File(cacheDir, "recording_${System.currentTimeMillis()}.mp4")
        currentFile = file

        val created = runCatching {
            ScreenRecorder(mediaProjection, width, height, metrics.densityDpi, file)
        }
        val newRecorder = created.getOrNull()
        if (newRecorder == null) {
            CaptureState.setError(getString(R.string.capture_error_codec))
            stopSelf()
            return
        }

        val started = runCatching { newRecorder.start() }
        if (started.isFailure) {
            CaptureState.setError(
                getString(R.string.capture_error_start, started.exceptionOrNull()?.message ?: "encoder")
            )
            runCatching { newRecorder.stop() }
            stopSelf()
            return
        }

        recorder = newRecorder
        CaptureState.codec.value = started.getOrNull()
        CaptureState.error.value = null
        CaptureState.isRecording.value = true
        showBubble()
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
            val channel = NotificationChannel(
                CHANNEL_ID,
                getString(R.string.capture_channel_name),
                NotificationManager.IMPORTANCE_LOW
            )
            manager.createNotificationChannel(channel)
        }
    }

    private fun showBubble() {
        if (!Settings.canDrawOverlays(this)) return
        val manager = windowManager ?: return
        if (bubble != null) return
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.END or Gravity.CENTER_VERTICAL
            x = 24
        }
        val view = TextView(this).apply {
            text = getString(R.string.capture_notification_stop)
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.parseColor("#B33B2A55"))
            setPadding(28, 18, 28, 18)
            setOnClickListener { stopRecording() }
        }
        runCatching { manager.addView(view, params) }
        bubble = view
    }

    private fun removeBubble() {
        val view = bubble ?: return
        runCatching { windowManager?.removeView(view) }
        bubble = null
    }

    private fun stopRecording() {
        val activeRecorder = recorder
        val file = currentFile
        recorder = null
        if (activeRecorder != null) {
            runCatching { activeRecorder.stop() }
        }
        runCatching { projection?.stop() }
        projection = null

        if (file != null && file.exists() && file.length() > 0) {
            persistRecording(file)
        } else if (file != null) {
            CaptureState.setError(getString(R.string.capture_error_write))
        }

        CaptureState.isRecording.value = false
        removeBubble()
        stopForeground(true)
        stopSelf()
    }

    private fun persistRecording(file: File) {
        val name = "SmartSuite_${System.currentTimeMillis()}.mp4"
        val folder = CapturePrefs.folderUri(this)
        val savedUri: String? = if (folder != null) copyToFolder(file, folder, name) else null
        val finalUri = savedUri ?: copyToAppStorage(file, name)
        if (finalUri == null) {
            CaptureState.setError(getString(R.string.capture_error_write))
            return
        }
        RecordingsStore.add(this, name, finalUri, file.length())
        CaptureState.lastSaved.value = name
        runCatching { file.delete() }
    }

    private fun copyToFolder(file: File, folder: Uri, name: String): String? = runCatching {
        val documentUri = DocumentsContract.createDocument(
            contentResolver,
            folder,
            "video/mp4",
            name
        ) ?: return@runCatching null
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

    override fun onDestroy() {
        removeBubble()
        runCatching { recorder?.stop() }
        runCatching { projection?.stop() }
        CaptureState.isRecording.value = false
        super.onDestroy()
    }

    companion object {
        private const val CHANNEL_ID = "smart_suite_capture"
        private const val NOTIFICATION_ID = 4211
        const val ACTION_START = "com.sherif.smartsuite.capture.START"
        const val ACTION_STOP = "com.sherif.smartsuite.capture.STOP"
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

        fun stop(context: Context) {
            val intent = Intent(context, ScreenCaptureService::class.java).apply { action = ACTION_STOP }
            runCatching { context.startService(intent) }
                .onFailure { Log.w("ScreenCaptureService", "stop failed", it) }
        }
    }
}
