package com.sherif.smartsuite.qr

import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.google.zxing.BarcodeFormat
import com.google.zxing.BinaryBitmap
import com.google.zxing.DecodeHintType
import com.google.zxing.MultiFormatReader
import com.google.zxing.PlanarYUVLuminanceSource
import com.google.zxing.common.HybridBinarizer
import com.sherif.smartsuite.ui.QrPayload

/**
 * Decodes barcodes from camera frames with ZXing on the device. No network, no bundled model:
 * the luminance plane of each frame is decoded locally and the reader is reset between frames.
 */
class QrAnalyzer(private val onDetected: (QrPayload) -> Unit) : ImageAnalysis.Analyzer {

    private val reader = MultiFormatReader().apply {
        setHints(
            mapOf(
                DecodeHintType.POSSIBLE_FORMATS to listOf(
                    BarcodeFormat.QR_CODE,
                    BarcodeFormat.DATA_MATRIX,
                    BarcodeFormat.CODE_128,
                    BarcodeFormat.CODE_39,
                    BarcodeFormat.EAN_13
                )
            )
        )
    }

    fun close() {
        reader.reset()
    }

    override fun analyze(image: ImageProxy) {
        try {
            val text = decode(image)
            if (text != null) onDetected(QrParser.parse(text))
        } catch (_: Throwable) {
            // A frame without a readable code is the normal case; keep scanning.
        } finally {
            image.close()
        }
    }

    private fun decode(image: ImageProxy): String? {
        val plane = image.planes.firstOrNull() ?: return null
        val buffer = plane.buffer
        val width = image.width
        val height = image.height
        val rowStride = plane.rowStride
        val pixelStride = plane.pixelStride
        if (width <= 0 || height <= 0) return null

        val luminance = ByteArray(width * height)
        val row = ByteArray(rowStride)
        buffer.rewind()
        var destination = 0
        for (y in 0 until height) {
            val readable = minOf(rowStride, buffer.remaining())
            if (readable <= 0) break
            buffer.get(row, 0, readable)
            if (pixelStride == 1) {
                System.arraycopy(row, 0, luminance, destination, minOf(width, readable))
            } else {
                var x = 0
                while (x < width && x * pixelStride < readable) {
                    luminance[destination + x] = row[x * pixelStride]
                    x++
                }
            }
            destination += width
        }

        val source = PlanarYUVLuminanceSource(luminance, width, height, 0, 0, width, height, false)
        val bitmap = BinaryBitmap(HybridBinarizer(source))
        return try {
            reader.decodeWithState(bitmap).text
        } catch (_: Throwable) {
            null
        } finally {
            reader.reset()
        }
    }
}
