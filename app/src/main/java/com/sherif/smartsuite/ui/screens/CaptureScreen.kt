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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.FiberManualRecord
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
    onPickFolder: () -> Unit,
    onGrantOverlay: () -> Unit,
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
                colors = CardDefaults.cardColors(containerColor = if (state.isRecording) Peach else Lilac),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (state.isRecording) Icons.Rounded.FiberManualRecord else Icons.Rounded.Layers,
                            contentDescription = null,
                            tint = VioletDeep,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(Modifier.size(8.dp))
                        Text(
                            text = stringResource(
                                if (state.isRecording) R.string.capture_status_recording else R.string.capture_status_idle
                            ),
                            style = MaterialTheme.typography.titleMedium,
                            color = VioletDeep
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = stringResource(
                            R.string.capture_codec,
                            "\u200E" + (state.codec ?: stringResource(R.string.capture_codec_unknown))
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = VioletDeep.copy(alpha = 0.8f)
                    )
                    Spacer(Modifier.height(14.dp))
                    if (state.isRecording) {
                        Button(
                            onClick = onStop,
                            colors = ButtonDefaults.buttonColors(containerColor = VioletDeep),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.Stop, contentDescription = null)
                            Spacer(Modifier.size(8.dp))
                            Text(stringResource(R.string.capture_stop))
                        }
                    } else {
                        Button(onClick = onStart, modifier = Modifier.fillMaxWidth()) {
                            Icon(Icons.Rounded.FiberManualRecord, contentDescription = null)
                            Spacer(Modifier.size(8.dp))
                            Text(stringResource(R.string.capture_start))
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
                        text = stringResource(R.string.capture_saved, state.savedLabel),
                        style = MaterialTheme.typography.bodyMedium,
                        color = VioletDeep,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            SettingRow(
                icon = Icons.Rounded.Folder,
                title = stringResource(R.string.capture_folder_title),
                body = state.folderLabel ?: stringResource(R.string.capture_folder_app),
                actionLabel = stringResource(R.string.capture_folder_pick),
                onAction = onPickFolder
            )
            Spacer(Modifier.height(10.dp))
            SettingRow(
                icon = Icons.Rounded.Layers,
                title = stringResource(R.string.capture_overlay_title),
                body = stringResource(
                    if (state.overlayGranted) R.string.capture_overlay_body else R.string.capture_overlay_denied
                ),
                actionLabel = if (state.overlayGranted) null else stringResource(R.string.capture_overlay_grant),
                onAction = onGrantOverlay
            )
            if (!state.notificationsGranted) {
                Spacer(Modifier.height(10.dp))
                SettingRow(
                    icon = Icons.Rounded.Notifications,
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
    icon: androidx.compose.ui.graphics.vector.ImageVector,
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
            Column(modifier = Modifier
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surface)
                .padding(8.dp)) {
                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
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
