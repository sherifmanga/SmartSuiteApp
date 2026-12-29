package com.sherif.smartsuite.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.sherif.smartsuite.R
import com.sherif.smartsuite.ui.CaptureUiState
import com.sherif.smartsuite.ui.RecordingItem
import com.sherif.smartsuite.ui.SuiteScaffold
import com.sherif.smartsuite.ui.theme.Lilac
import com.sherif.smartsuite.ui.theme.Mint
import com.sherif.smartsuite.ui.theme.Peach
import com.sherif.smartsuite.ui.theme.VioletDeep

@Composable
fun CaptureScreen(
    state: CaptureUiState,
    onStart: () -> Unit,
    onStop: () -> Unit,
    onPause: () -> Unit,
    onScreenshot: () -> Unit,
    onPickFolder: () -> Unit,
    onGrantOverlay: () -> Unit,
    onToggleOverlay: (Boolean) -> Unit,
    onSelectSide: (Boolean) -> Unit,
    onGrantNotifications: () -> Unit,
    onShare: (RecordingItem) -> Unit,
    onTabSelected: (Int) -> Unit
) {
    SuiteScaffold(selected = 1, onTabSelected = onTabSelected) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            Text(
                text = stringResource(R.string.capture_title),
                style = MaterialTheme.typography.headlineLarge,
                color = VioletDeep
            )
            Text(
                text = stringResource(R.string.capture_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(18.dp))

            Card(
                colors = CardDefaults.cardColors(
                    containerColor = when {
                        state.isPaused -> Mint
                        state.isRecording -> Peach
                        else -> Lilac
                    }
                ),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            painter = painterResource(R.drawable.ic_record),
                            contentDescription = null,
                            tint = VioletDeep,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(Modifier.size(8.dp))
                        Text(
                            text = stringResource(
                                when {
                                    state.isPaused -> R.string.capture_status_paused
                                    state.isRecording -> R.string.capture_status_recording
                                    else -> R.string.capture_status_idle
                                }
                            ),
                            style = MaterialTheme.typography.titleMedium,
                            color = VioletDeep
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = stringResource(
                            R.string.capture_codec,
                            "\u2066" + (state.codec ?: stringResource(R.string.capture_codec_unknown)) + "\u2069"
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = VioletDeep.copy(alpha = 0.8f)
                    )
                    Spacer(Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        if (state.isRecording) {
                            Button(
                                onClick = onStop,
                                colors = ButtonDefaults.buttonColors(containerColor = VioletDeep),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(painter = painterResource(R.drawable.ic_stop), contentDescription = null)
                                Spacer(Modifier.size(8.dp))
                                Text(stringResource(R.string.capture_stop))
                            }
                            OutlinedButton(onClick = onPause, modifier = Modifier.weight(1f)) {
                                Text(
                                    stringResource(
                                        if (state.isPaused) R.string.capture_resume else R.string.capture_pause
                                    )
                                )
                            }
                        } else {
                            Button(onClick = onStart, modifier = Modifier.weight(1f)) {
                                Icon(painter = painterResource(R.drawable.ic_record), contentDescription = null)
                                Spacer(Modifier.size(8.dp))
                                Text(stringResource(R.string.capture_start))
                            }
                        }
                    }
                    if (state.isRecording) {
                        Spacer(Modifier.height(8.dp))
                        OutlinedButton(onClick = onScreenshot, modifier = Modifier.fillMaxWidth()) {
                            Icon(painter = painterResource(R.drawable.ic_camera), contentDescription = null)
                            Spacer(Modifier.size(8.dp))
                            Text(stringResource(R.string.capture_take_screenshot))
                        }
                    }
                }
            }

            if (state.error != null) {
                Spacer(Modifier.height(10.dp))
                Surface(color = MaterialTheme.colorScheme.errorContainer, shape = RoundedCornerShape(14.dp)) {
                    Text(
                        text = stringResource(R.string.capture_status_error, state.error),
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
            if (state.savedLabel != null) {
                Spacer(Modifier.height(10.dp))
                Surface(color = Mint, shape = RoundedCornerShape(14.dp)) {
                    Text(
                        text = stringResource(R.string.capture_saved, "\u2066${state.savedLabel}\u2069"),
                        style = MaterialTheme.typography.bodyMedium,
                        color = VioletDeep,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(18.dp)) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.capture_overlay_toggle),
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = stringResource(
                                    if (state.overlayGranted) R.string.capture_overlay_body
                                    else R.string.capture_overlay_denied
                                ),
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                        Switch(checked = state.overlayEnabled, onCheckedChange = onToggleOverlay)
                    }
                    if (state.overlayEnabled) {
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = stringResource(R.string.capture_overlay_side),
                            style = MaterialTheme.typography.labelSmall
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = !state.overlayOnLeft,
                                onClick = { onSelectSide(false) },
                                label = { Text(stringResource(R.string.capture_side_right)) }
                            )
                            FilterChip(
                                selected = state.overlayOnLeft,
                                onClick = { onSelectSide(true) },
                                label = { Text(stringResource(R.string.capture_side_left)) }
                            )
                        }
                    }
                    if (!state.overlayGranted) {
                        Spacer(Modifier.height(8.dp))
                        OutlinedButton(onClick = onGrantOverlay) {
                            Text(stringResource(R.string.capture_overlay_grant))
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
            SettingRow(
                iconRes = R.drawable.ic_folder,
                title = stringResource(R.string.capture_folder_title),
                body = state.folderLabel ?: stringResource(R.string.capture_folder_app),
                actionLabel = stringResource(R.string.capture_folder_pick),
                onAction = onPickFolder
            )
            if (!state.notificationsGranted) {
                Spacer(Modifier.height(10.dp))
                SettingRow(
                    iconRes = R.drawable.ic_bell,
                    title = stringResource(R.string.capture_notification_title),
                    body = stringResource(R.string.capture_notification_denied),
                    actionLabel = stringResource(R.string.capture_overlay_grant),
                    onAction = onGrantNotifications
                )
            }

            Spacer(Modifier.height(22.dp))
            Text(
                text = stringResource(R.string.capture_list_title),
                style = MaterialTheme.typography.headlineSmall,
                color = VioletDeep
            )
            Spacer(Modifier.height(8.dp))
            if (state.recordings.isEmpty()) {
                Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(16.dp)) {
                    Text(
                        text = stringResource(R.string.capture_no_recordings),
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            } else {
                state.recordings.forEach { item ->
                    RecordingRow(item = item, onOpen = { onShare(item) })
                    Spacer(Modifier.height(8.dp))
                }
            }
        }
    }
}

@Composable
private fun SettingRow(
    iconRes: Int,
    title: String,
    body: String,
    actionLabel: String?,
    onAction: () -> Unit
) {
    Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(18.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(8.dp)
            ) {
                Icon(painter = painterResource(iconRes), contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            }
            Spacer(Modifier.size(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, style = MaterialTheme.typography.titleMedium)
                Text(text = body, style = MaterialTheme.typography.labelSmall)
            }
            if (actionLabel != null) {
                OutlinedButton(onClick = onAction) { Text(actionLabel) }
            }
        }
    }
}
