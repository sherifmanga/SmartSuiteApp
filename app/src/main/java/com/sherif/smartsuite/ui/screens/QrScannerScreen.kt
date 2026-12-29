package com.sherif.smartsuite.ui.screens

import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.sherif.smartsuite.R
import com.sherif.smartsuite.qr.QrAnalyzer
import com.sherif.smartsuite.ui.QrPayload
import com.sherif.smartsuite.ui.QrUiState
import com.sherif.smartsuite.ui.SuiteScaffold
import com.sherif.smartsuite.ui.theme.Mint
import com.sherif.smartsuite.ui.theme.VioletDeep
import java.util.concurrent.Executors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QrScannerScreen(
    state: QrUiState,
    onGrantCamera: () -> Unit,
    onDetected: (QrPayload) -> Unit,
    onRescan: () -> Unit,
    onOpenLink: (String) -> Unit,
    onTabSelected: (Int) -> Unit
) {
    SuiteScaffold(selected = 2, onTabSelected = onTabSelected) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            Text(
                text = stringResource(R.string.qr_title),
                style = MaterialTheme.typography.headlineLarge,
                color = VioletDeep
            )
            Text(
                text = stringResource(R.string.qr_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(16.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(340.dp)
                    .clip(RoundedCornerShape(26.dp))
                    .background(Color(0xFF191128)),
                contentAlignment = Alignment.Center
            ) {
                ScannerFrameOverlay()
                if (state.cameraGranted) {
                    CameraPreview(onDetected = onDetected)
                    Text(
                        text = stringResource(R.string.qr_scanning),
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(18.dp)
                    )
                } else {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CameraAlt,
                            contentDescription = null,
                            tint = Mint,
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = stringResource(R.string.qr_permission_required),
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = stringResource(R.string.qr_camera_permission_body),
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.75f)
                        )
                        Spacer(Modifier.height(14.dp))
                        Button(onClick = onGrantCamera) {
                            Text(stringResource(R.string.qr_grant))
                        }
                    }
                }
            }

            if (state.cameraError != null) {
                Spacer(Modifier.height(10.dp))
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(
                        text = state.cameraError,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            Spacer(Modifier.height(16.dp))
            Text(
                text = stringResource(R.string.qr_result),
                style = MaterialTheme.typography.headlineSmall,
                color = VioletDeep
            )
            Spacer(Modifier.height(8.dp))
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = state.payload?.raw ?: stringResource(R.string.qr_scanning),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(16.dp)
                )
            }
        }

        val payload = state.payload
        if (payload != null) {
            ModalBottomSheet(onDismissRequest = onRescan) {
                PayloadSheet(payload = payload, onOpenLink = onOpenLink, onRescan = onRescan)
            }
        }
    }
}

@Composable
private fun ScannerFrameOverlay() {
    Box(
        modifier = Modifier
            .size(230.dp)
            .clip(RoundedCornerShape(28.dp))
            .background(Color.White.copy(alpha = 0.07f))
    ) {
        androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = 5.dp.toPx()
            val arm = 44.dp.toPx()
            val accent = Color(0xFF9FE3C8)
            val w = size.width
            val h = size.height
            // four corner brackets
            drawLine(accent, androidx.compose.ui.geometry.Offset(0f, 0f), androidx.compose.ui.geometry.Offset(arm, 0f), stroke)
            drawLine(accent, androidx.compose.ui.geometry.Offset(0f, 0f), androidx.compose.ui.geometry.Offset(0f, arm), stroke)
            drawLine(accent, androidx.compose.ui.geometry.Offset(w, 0f), androidx.compose.ui.geometry.Offset(w - arm, 0f), stroke)
            drawLine(accent, androidx.compose.ui.geometry.Offset(w, 0f), androidx.compose.ui.geometry.Offset(w, arm), stroke)
            drawLine(accent, androidx.compose.ui.geometry.Offset(0f, h), androidx.compose.ui.geometry.Offset(arm, h), stroke)
            drawLine(accent, androidx.compose.ui.geometry.Offset(0f, h), androidx.compose.ui.geometry.Offset(0f, h - arm), stroke)
            drawLine(accent, androidx.compose.ui.geometry.Offset(w, h), androidx.compose.ui.geometry.Offset(w - arm, h), stroke)
            drawLine(accent, androidx.compose.ui.geometry.Offset(w, h), androidx.compose.ui.geometry.Offset(w, h - arm), stroke)
        }
    }
}

@Composable
private fun PayloadSheet(payload: QrPayload, onOpenLink: (String) -> Unit, onRescan: () -> Unit) {
    val clipboard = LocalClipboardManager.current
    Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) {
        val title = when (payload) {
            is QrPayload.Link -> stringResource(R.string.qr_type_link)
            is QrPayload.Wifi -> stringResource(R.string.qr_type_wifi)
            is QrPayload.Otp -> stringResource(R.string.qr_type_otp)
            is QrPayload.Text -> stringResource(R.string.qr_type_text)
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = when (payload) {
                    is QrPayload.Link -> Icons.Rounded.Link
                    is QrPayload.Wifi -> Icons.Rounded.Wifi
                    is QrPayload.Otp -> Icons.Rounded.Lock
                    is QrPayload.Text -> Icons.Rounded.Link
                },
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.size(8.dp))
            Text(text = title, style = MaterialTheme.typography.headlineSmall)
        }
        Spacer(Modifier.height(10.dp))
        when (payload) {
            is QrPayload.Link -> {
                Text(text = payload.url, style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(12.dp))
                Button(onClick = { onOpenLink(payload.url) }) {
                    Text(stringResource(R.string.qr_open_link))
                }
            }
            is QrPayload.Wifi -> {
                LabeledValue(stringResource(R.string.qr_wifi_ssid), payload.ssid)
                LabeledValue(stringResource(R.string.qr_wifi_security), payload.security)
            }
            is QrPayload.Otp -> {
                LabeledValue(stringResource(R.string.qr_otp_issuer), payload.issuer)
                LabeledValue(stringResource(R.string.qr_otp_account), payload.account)
                Text(text = stringResource(R.string.qr_otp_hint), style = MaterialTheme.typography.labelSmall)
            }
            is QrPayload.Text -> {
                Text(text = payload.value, style = MaterialTheme.typography.bodyMedium)
            }
        }
        Spacer(Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(onClick = { clipboard.setText(AnnotatedString(payload.raw)) }) {
                Text(stringResource(R.string.qr_copy))
            }
            OutlinedButton(onClick = onRescan) {
                Text(stringResource(R.string.qr_scan_again))
            }
        }
        Spacer(Modifier.height(20.dp))
    }
}

@Composable
private fun LabeledValue(label: String, value: String) {
    Row(modifier = Modifier.padding(vertical = 3.dp)) {
        Text(text = label, style = MaterialTheme.typography.labelSmall)
        Spacer(Modifier.size(8.dp))
        Text(text = value, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun CameraPreview(onDetected: (QrPayload) -> Unit) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val executor = remember { Executors.newSingleThreadExecutor() }
    val analyzer = remember { QrAnalyzer(onDetected) }
    val previewView = remember { PreviewView(context) }

    DisposableEffect(Unit) {
        val future = ProcessCameraProvider.getInstance(context)
        future.addListener({
            val provider = future.get()
            val preview = Preview.Builder().build().also { it.setSurfaceProvider(previewView.surfaceProvider) }
            val analysis = ImageAnalysis.Builder()
                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                .build()
                .also { it.setAnalyzer(executor, analyzer) }
            runCatching {
                provider.unbindAll()
                provider.bindToLifecycle(
                    lifecycleOwner,
                    CameraSelector.DEFAULT_BACK_CAMERA,
                    preview,
                    analysis
                )
            }
        }, ContextCompat.getMainExecutor(context))
        onDispose {
            runCatching { ProcessCameraProvider.getInstance(context).get().unbindAll() }
            analyzer.close()
            executor.shutdown()
        }
    }

    AndroidView(factory = { previewView }, modifier = Modifier.fillMaxSize())
}
