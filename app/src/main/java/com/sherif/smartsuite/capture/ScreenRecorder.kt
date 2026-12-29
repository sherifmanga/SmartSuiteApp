package com.sherif.smartsuite.capture

import android.hardware.display.DisplayManager
import android.hardware.display.VirtualDisplay
import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaFormat
import android.media.MediaMuxer
import android.media.projection.MediaProjection
import android.os.Handler
import android.os.HandlerThread
import android.util.Log
import java.io.File

/**
 * Records the screen surface into an MP4 with MediaCodec. H.265 (HEVC) is tried first and the
 * recorder falls back to H.264 when the device has no HEVC encoder.
 */
class ScreenRecorder(
    private val projection: MediaProjection,
    private val width: Int,
    private val height: Int,
    private val densityDpi: Int,
    private val outputFile: File
) {
    private var encoder: MediaCodec? = null
    private var muxer: MediaMuxer? = null
    private var virtualDisplay: VirtualDisplay? = null
    private var inputSurface: android.view.Surface? = null
    private var drainThread: Thread? = null
    private var handlerThread: HandlerThread? = null

    @Volatile
    private var running = false
    private var trackIndex = -1
    private var muxerStarted = false
    private var mimeType: String = ""

    val codecLabel: String
        get() = when (mimeType) {
            MediaFormat.MIMETYPE_VIDEO_HEVC -> "H.265 (HEVC)"
            MediaFormat.MIMETYPE_VIDEO_AVC -> "H.264 (AVC)"
            else -> "unknown"
        }

    fun start(): String {
        val candidates = listOf(MediaFormat.MIMETYPE_VIDEO_HEVC, MediaFormat.MIMETYPE_VIDEO_AVC)
        var created: MediaCodec? = null
        for (candidate in candidates) {
            created = runCatching { MediaCodec.createEncoderByType(candidate) }.getOrNull()
            if (created != null) {
                mimeType = candidate
                break
            }
        }
        val codec = created ?: throw IllegalStateException("no video encoder")
        encoder = codec

        val format = MediaFormat.createVideoFormat(mimeType, width, height).apply {
            setInteger(
                MediaFormat.KEY_COLOR_FORMAT,
                MediaCodecInfo.CodecCapabilities.COLOR_FormatSurface
            )
            setInteger(MediaFormat.KEY_BIT_RATE, 6_000_000)
            setInteger(MediaFormat.KEY_FRAME_RATE, 30)
            setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, 1)
        }
        codec.configure(format, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
        val surface = codec.createInputSurface()
        inputSurface = surface
        codec.start()

        val thread = HandlerThread("smart-suite-muxer").also { it.start() }
        handlerThread = thread
        val handler = Handler(thread.looper)

        virtualDisplay = projection.createVirtualDisplay(
            "SmartSuiteCapture",
            width,
            height,
            densityDpi,
            DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,
            surface,
            null,
            handler
        )

        outputFile.parentFile?.mkdirs()
        muxer = MediaMuxer(outputFile.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
        running = true
        drainThread = Thread({ drain(codec) }, "smart-suite-encoder").also { it.start() }
        return codecLabel
    }

    private fun drain(codec: MediaCodec) {
        val bufferInfo = MediaCodec.BufferInfo()
        try {
            while (running) {
                val status = codec.dequeueOutputBuffer(bufferInfo, 10_000)
                when {
                    status == MediaCodec.INFO_TRY_AGAIN_LATER -> Unit
                    status == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
                        val mux = muxer ?: continue
                        trackIndex = mux.addTrack(codec.outputFormat)
                        mux.start()
                        muxerStarted = true
                    }
                    status >= 0 -> {
                        val buffer = codec.getOutputBuffer(status)
                        if (buffer != null) {
                            if (bufferInfo.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG != 0) {
                                bufferInfo.size = 0
                            }
                            if (bufferInfo.size > 0 && muxerStarted) {
                                buffer.position(bufferInfo.offset)
                                buffer.limit(bufferInfo.offset + bufferInfo.size)
                                muxer?.writeSampleData(trackIndex, buffer, bufferInfo)
                            }
                        }
                        codec.releaseOutputBuffer(status, false)
                    }
                }
            }
        } catch (error: Exception) {
            Log.e("ScreenRecorder", "encoder loop failed", error)
        }
    }

    fun pause() {
        runCatching { virtualDisplay?.setSurface(null) }
    }

    fun resume() {
        runCatching { virtualDisplay?.setSurface(inputSurface) }
    }

    fun stop() {
        running = false
        runCatching { encoder?.signalEndOfInputStream() }
        runCatching { drainThread?.join(2_000) }
        runCatching { virtualDisplay?.release() }
        runCatching { encoder?.stop() }
        runCatching { encoder?.release() }
        runCatching { handlerThread?.quitSafely() }
        if (muxerStarted) {
            runCatching { muxer?.stop() }
        }
        runCatching { muxer?.release() }
        encoder = null
        muxer = null
        virtualDisplay = null
    }
}
