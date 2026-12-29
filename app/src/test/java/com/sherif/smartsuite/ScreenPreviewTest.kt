package com.sherif.smartsuite

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.LayoutDirection
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.takahirom.roborazzi.captureRoboImage
import com.sherif.smartsuite.capture.RecordingsStore
import com.sherif.smartsuite.ui.CaptureUiState
import com.sherif.smartsuite.ui.HomeUiState
import com.sherif.smartsuite.ui.QrUiState
import com.sherif.smartsuite.ui.RecordingItem
import com.sherif.smartsuite.ui.VaultNode
import com.sherif.smartsuite.ui.VaultUiState
import com.sherif.smartsuite.ui.screens.CaptureScreen
import com.sherif.smartsuite.ui.screens.HomeScreen
import com.sherif.smartsuite.ui.screens.QrScannerScreen
import com.sherif.smartsuite.ui.screens.VaultGraphScreen
import com.sherif.smartsuite.ui.theme.SmartSuiteTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(AndroidJUnit4::class)
@Config(sdk = [33], qualifiers = "ar-rSA-w411dp-h891dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ScreenPreviewTest {

    @get:Rule
    val composeRule = createComposeRule()

    // The preview uses the same formatter the app uses at runtime, so the size direction is real.
    private val recordings = listOf(
        RecordingItem("SmartSuite_1.mp4", "content://demo/1", RecordingsStore.formatSize(19_293_798L)),
        RecordingItem("SmartSuite_2.mp4", "content://demo/2", RecordingsStore.formatSize(7_444_480L))
    )

    private val nodes = listOf(
        VaultNode(1, "sherif@example.com", listOf("Gmail", "Drive", "GitHub")),
        VaultNode(2, "work@company.com", listOf("Slack", "Notion")),
        VaultNode(3, "bank@example.com", listOf("Bank", "Payments"))
    )

    private fun capture(name: String, content: @androidx.compose.runtime.Composable () -> Unit) {
        composeRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                SmartSuiteTheme { content() }
            }
        }
        composeRule.waitForIdle()
        composeRule.onRoot().captureRoboImage("build/outputs/roborazzi/$name.png")
    }

    @Test
    fun homeScreen() = capture("home_ar") {
        HomeScreen(
            state = HomeUiState(
                entryCount = nodes.size,
                serviceCount = nodes.sumOf { it.services.size },
                recordingCount = recordings.size,
                keystoreReady = true,
                recent = recordings
            ),
            onToggleLanguage = {},
            onOpenCapture = {},
            onOpenQr = {},
            onOpenVault = {},
            onOpenRecording = {},
            onTabSelected = {}
        )
    }

    @Test
    fun captureScreen() = capture("capture_ar") {
        CaptureScreen(
            state = CaptureUiState(
                isRecording = false,
                codec = "H.265 (HEVC)",
                folderLabel = "Documents",
                overlayGranted = true,
                notificationsGranted = true,
                recordings = recordings
            ),
            onStart = {},
            onStop = {},
            onPause = {},
            onScreenshot = {},
            onPickFolder = {},
            onGrantOverlay = {},
            onToggleOverlay = {},
            onSelectSide = {},
            onGrantNotifications = {},
            onShare = {},
            onTabSelected = {}
        )
    }

    @Test
    fun captureRecordingScreen() = capture("capture_recording_ar") {
        CaptureScreen(
            state = CaptureUiState(
                isRecording = true,
                isPaused = false,
                codec = "H.265 (HEVC)",
                folderLabel = "Documents",
                overlayGranted = true,
                notificationsGranted = true,
                recordings = recordings
            ),
            onStart = {},
            onStop = {},
            onPause = {},
            onScreenshot = {},
            onPickFolder = {},
            onGrantOverlay = {},
            onToggleOverlay = {},
            onSelectSide = {},
            onGrantNotifications = {},
            onShare = {},
            onTabSelected = {}
        )
    }

    @Test
    fun capturePausedScreen() = capture("capture_paused_ar") {
        CaptureScreen(
            state = CaptureUiState(
                isRecording = true,
                isPaused = true,
                codec = "H.265 (HEVC)",
                folderLabel = "Documents",
                overlayGranted = true,
                notificationsGranted = true,
                recordings = recordings
            ),
            onStart = {},
            onStop = {},
            onPause = {},
            onScreenshot = {},
            onPickFolder = {},
            onGrantOverlay = {},
            onToggleOverlay = {},
            onSelectSide = {},
            onGrantNotifications = {},
            onShare = {},
            onTabSelected = {}
        )
    }

    @Test
    fun qrScannerScreen() = capture("qr_scanner_ar") {
        QrScannerScreen(
            state = QrUiState(
                cameraGranted = false,
                history = listOf("https://example.com/wifi", "otpauth://totp/GitHub:user")
            ),
            onGrantCamera = {},
            onDetected = {},
            onRescan = {},
            onOpenLink = {},
            onTabSelected = {}
        )
    }

    @Test
    fun vaultLockedScreen() = capture("vault_locked_ar") {
        VaultGraphScreen(
            state = VaultUiState(unlocked = false, biometricAvailable = true),
            onUnlock = {},
            onSearch = {},
            onAdd = { _, _ -> },
            onTabSelected = {}
        )
    }

    @Test
    fun vaultGraphScreen() = capture("vault_graph_ar") {
        VaultGraphScreen(
            state = VaultUiState(unlocked = true, nodes = nodes, search = ""),
            onUnlock = {},
            onSearch = {},
            onAdd = { _, _ -> },
            onTabSelected = {}
        )
    }
}
