package com.sherif.smartsuite.ui

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.media.projection.MediaProjectionManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.biometric.BiometricManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.fragment.app.FragmentActivity
import com.sherif.smartsuite.R
import com.sherif.smartsuite.capture.CapturePrefs
import com.sherif.smartsuite.capture.CaptureState
import com.sherif.smartsuite.capture.RecordingsStore
import com.sherif.smartsuite.capture.ScreenCaptureService
import com.sherif.smartsuite.ui.screens.CaptureScreen
import com.sherif.smartsuite.ui.screens.HomeScreen
import com.sherif.smartsuite.ui.screens.QrScannerScreen
import com.sherif.smartsuite.ui.screens.VaultGraphScreen
import com.sherif.smartsuite.vault.BiometricGate
import com.sherif.smartsuite.vault.VaultRepository
import kotlinx.coroutines.launch

@Composable
fun AppRoot(onToggleLanguage: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var tab by rememberSaveable { mutableIntStateOf(0) }

    val repository = remember { VaultRepository(context.applicationContext) }
    var vault by remember { mutableStateOf(VaultUiState()) }
    var home by remember { mutableStateOf(HomeUiState()) }
    var recordings by remember { mutableStateOf(RecordingsStore.list(context)) }

    val isRecording by CaptureState.isRecording.collectAsState()
    val isPaused by CaptureState.isPaused.collectAsState()
    val codec by CaptureState.codec.collectAsState()
    val lastSaved by CaptureState.lastSaved.collectAsState()
    val captureError by CaptureState.error.collectAsState()

    var overlayGranted by remember { mutableStateOf(Settings.canDrawOverlays(context)) }
    var notificationsGranted by remember { mutableStateOf(CapturePrefs.notificationsAllowed(context)) }
    var folderLabel by remember { mutableStateOf(CapturePrefs.folderLabel(context)) }
    var cameraGranted by remember { mutableStateOf(false) }
    var qrPayload by remember { mutableStateOf<QrPayload?>(null) }
    var qrHistory by remember { mutableStateOf<List<String>>(emptyList()) }
    var overlayEnabled by remember { mutableStateOf(CapturePrefs.overlayEnabled(context)) }
    var overlayOnLeft by remember { mutableStateOf(CapturePrefs.overlayOnLeft(context)) }

    fun refreshVault() {
        scope.launch {
            val nodes = repository.load()
            vault = vault.copy(nodes = nodes)
            home = home.copy(entryCount = nodes.size, serviceCount = nodes.sumOf { it.services.size })
        }
    }

    LaunchedEffect(Unit) {
        home = home.copy(
            keystoreReady = repository.keystoreReady(),
            recordingCount = recordings.size,
            recent = recordings.take(3)
        )
        if (vault.unlocked) refreshVault()
    }

    LaunchedEffect(lastSaved) {
        if (lastSaved != null) {
            recordings = RecordingsStore.list(context)
            home = home.copy(recordingCount = recordings.size, recent = recordings.take(3))
        }
    }

    val projectionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val data = result.data
        if (result.resultCode == Activity.RESULT_OK && data != null) {
            ScreenCaptureService.start(context, result.resultCode, data)
        } else {
            CaptureState.setError(context.getString(R.string.capture_permission_required))
        }
    }

    val folderLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocumentTree()
    ) { uri: Uri? ->
        if (uri == null) {
            folderLabel = CapturePrefs.folderLabel(context)
        } else {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                )
            }
            CapturePrefs.setFolder(context, uri.toString())
            folderLabel = CapturePrefs.folderLabel(context)
        }
    }

    val cameraPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> cameraGranted = granted }

    val notificationPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> notificationsGranted = granted }

    val activity = context.findFragmentActivity()

    fun unlockVault() {
        if (activity == null) {
            vault = vault.copy(unlocked = true)
            refreshVault()
            return
        }
        BiometricGate.prompt(
            activity = activity,
            title = activity.getString(R.string.vault_locked_title),
            subtitle = activity.getString(R.string.vault_locked_body),
            onSuccess = {
                vault = vault.copy(unlocked = true, message = null)
                refreshVault()
            },
            onFailure = {
                vault = vault.copy(message = activity.getString(R.string.vault_unlock_failed))
            }
        )
    }

    val shareRecording: (RecordingItem) -> Unit = { item ->
        runCatching {
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "video/mp4"
                putExtra(Intent.EXTRA_STREAM, Uri.parse(item.uri))
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, item.name))
        }
    }

    when (tab) {
        0 -> HomeScreen(
            state = home.copy(recordingCount = recordings.size, recent = recordings.take(3)),
            onToggleLanguage = onToggleLanguage,
            onOpenCapture = { tab = 1 },
            onOpenQr = { tab = 2 },
            onOpenVault = { tab = 3 },
            onOpenRecording = shareRecording,
            onTabSelected = { tab = it }
        )

        1 -> CaptureScreen(
            state = CaptureUiState(
                isRecording = isRecording,
                isPaused = isPaused,
                overlayEnabled = overlayEnabled,
                overlayOnLeft = overlayOnLeft,
                codec = codec,
                folderLabel = folderLabel,
                overlayGranted = overlayGranted,
                notificationsGranted = notificationsGranted,
                error = captureError,
                savedLabel = lastSaved,
                recordings = recordings
            ),
            onStart = {
                CaptureState.clearError()
                val manager = context.getSystemService(MediaProjectionManager::class.java)
                projectionLauncher.launch(manager.createScreenCaptureIntent())
            },
            onStop = { ScreenCaptureService.stop(context) },
            onPause = { ScreenCaptureService.togglePause(context) },
            onScreenshot = { ScreenCaptureService.screenshot(context) },
            onPickFolder = { folderLauncher.launch(null) },
            onToggleOverlay = { enabled ->
                overlayEnabled = enabled
                CapturePrefs.setOverlayEnabled(context, enabled)
                if (enabled && !Settings.canDrawOverlays(context)) {
                    context.startActivity(
                        Intent(
                            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                            Uri.parse("package:" + context.packageName)
                        )
                    )
                }
            },
            onSelectSide = { onLeft ->
                overlayOnLeft = onLeft
                CapturePrefs.setOverlayOnLeft(context, onLeft)
            },
            onGrantOverlay = {
                context.startActivity(
                    Intent(
                        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:" + context.packageName)
                    )
                )
            },
            onGrantNotifications = { notificationPermission.launch(android.Manifest.permission.POST_NOTIFICATIONS) },
            onShare = shareRecording,
            onTabSelected = { tab = it }
        )

        2 -> QrScannerScreen(
            state = QrUiState(
                cameraGranted = cameraGranted,
                payload = qrPayload,
                history = qrHistory
            ),
            onGrantCamera = { cameraPermission.launch(android.Manifest.permission.CAMERA) },
            onDetected = { payload ->
                qrPayload = payload
                qrHistory = (listOf(payload.raw) + qrHistory).take(5)
            },
            onRescan = { qrPayload = null },
            onOpenLink = { url ->
                runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
            },
            onTabSelected = { tab = it }
        )

        else -> VaultGraphScreen(
            state = vault.copy(nodes = filterNodes(vault.nodes, vault.search)),
            onUnlock = { unlockVault() },
            onSearch = { query -> vault = vault.copy(search = query) },
            onAdd = { email, services ->
                scope.launch {
                    repository.add(email, services)
                    refreshVault()
                }
            },
            onTabSelected = { tab = it }
        )
    }
}

private fun filterNodes(nodes: List<VaultNode>, query: String): List<VaultNode> {
    val needle = query.trim()
    if (needle.isEmpty()) return nodes
    return nodes.filter { node ->
        node.email.contains(needle, ignoreCase = true) ||
            node.services.any { it.contains(needle, ignoreCase = true) }
    }
}

private tailrec fun Context.findFragmentActivity(): FragmentActivity? = when (this) {
    is FragmentActivity -> this
    is ContextWrapper -> baseContext.findFragmentActivity()
    else -> null
}

@Suppress("unused")
private fun Activity.unusedMarker() = Unit
