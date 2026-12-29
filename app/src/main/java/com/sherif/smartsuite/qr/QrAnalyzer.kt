package com.sherif.smartsuite.qr

import android.content.Context
import android.net.Uri
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.google.mlkit.vision.barcode.BarcodeScanner
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.common.InputImage
import com.sherif.smartsuite.ui.QrPayload

/**
 * On-device scanning with the bundled ML Kit barcode model: the model ships inside the APK, so
 * scanning works with no network and without Google Play services.
 */
class QrAnalyzer(private val onDetected: (QrPayload) -> Unit) : ImageAnalysis.Analyzer {

    private val scanner: BarcodeScanner = BarcodeScanning.getClient()

    @ExperimentalGetImage
    override fun analyze(image: ImageProxy) {
        val mediaImage = image.image
        if (mediaImage == null) {
            image.close()
            return
        }
        val input = InputImage.fromMediaImage(mediaImage, image.imageInfo.rotationDegrees)
        scanner.process(input)
            .addOnSuccessListener { barcodes ->
                val raw = barcodes.firstOrNull { it.rawValue != null }?.rawValue
                if (raw != null) onDetected(QrParser.parse(raw))
            }
            .addOnCompleteListener { image.close() }
    }

    fun close() {
        runCatching { scanner.close() }
    }
}

/** Reads a code out of a picture the user picked from the gallery, still fully on device. */
object QrImageReader {
    fun read(context: Context, uri: Uri, onResult: (QrPayload?) -> Unit) {
        val input = runCatching { InputImage.fromFilePath(context, uri) }.getOrNull()
        if (input == null) {
            onResult(null)
            return
        }
        val scanner = BarcodeScanning.getClient()
        scanner.process(input)
            .addOnSuccessListener { barcodes ->
                val raw = barcodes.firstOrNull { it.rawValue != null }?.rawValue
                onResult(raw?.let { QrParser.parse(it) })
            }
            .addOnFailureListener { onResult(null) }
            .addOnCompleteListener { runCatching { scanner.close() } }
    }
}
