package com.sherif.smartsuite.ui

data class RecordingItem(
    val name: String,
    val uri: String,
    val sizeLabel: String
)

data class HomeUiState(
    val entryCount: Int = 0,
    val serviceCount: Int = 0,
    val recordingCount: Int = 0,
    val keystoreReady: Boolean = false,
    val recent: List<RecordingItem> = emptyList()
)

data class CaptureUiState(
    val isRecording: Boolean = false,
    val isPaused: Boolean = false,
    val overlayEnabled: Boolean = true,
    val overlayOnLeft: Boolean = false,
    val codec: String? = null,
    val folderLabel: String? = null,
    val overlayGranted: Boolean = false,
    val notificationsGranted: Boolean = true,
    val error: String? = null,
    val savedLabel: String? = null,
    val recordings: List<RecordingItem> = emptyList()
)

data class VaultNode(
    val id: Long,
    val email: String,
    val services: List<String>
)

data class VaultUiState(
    val unlocked: Boolean = false,
    val nodes: List<VaultNode> = emptyList(),
    val search: String = "",
    val message: String? = null,
    val biometricAvailable: Boolean = true
)

sealed class QrPayload {
    abstract val raw: String

    data class Link(val url: String) : QrPayload() {
        override val raw: String get() = url
    }

    data class Wifi(val ssid: String, val security: String) : QrPayload() {
        override val raw: String get() = "WIFI:$ssid"
    }

    data class Otp(val issuer: String, val account: String) : QrPayload() {
        override val raw: String get() = "otpauth://$issuer:$account"
    }

    data class Text(val value: String) : QrPayload() {
        override val raw: String get() = value
    }
}

data class QrUiState(
    val cameraGranted: Boolean = false,
    val scanning: Boolean = true,
    val payload: QrPayload? = null,
    val cameraError: String? = null,
    val history: List<String> = emptyList()
)
