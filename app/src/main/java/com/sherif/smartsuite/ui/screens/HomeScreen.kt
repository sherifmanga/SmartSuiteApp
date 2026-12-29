package com.sherif.smartsuite.ui.screens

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountTree
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.sherif.smartsuite.R
import com.sherif.smartsuite.ui.HomeUiState
import com.sherif.smartsuite.ui.RecordingItem
import com.sherif.smartsuite.ui.SuiteScaffold
import com.sherif.smartsuite.ui.theme.Amber
import com.sherif.smartsuite.ui.theme.Lilac
import com.sherif.smartsuite.ui.theme.Mint
import com.sherif.smartsuite.ui.theme.Peach
import com.sherif.smartsuite.ui.theme.VioletDeep

@Composable
fun HomeScreen(
    state: HomeUiState,
    onToggleLanguage: () -> Unit,
    onOpenCapture: () -> Unit,
    onOpenQr: () -> Unit,
    onOpenVault: () -> Unit,
    onOpenRecording: (RecordingItem) -> Unit,
    onTabSelected: (Int) -> Unit
) {
    SuiteScaffold(selected = 0, onTabSelected = onTabSelected) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.home_title),
                        style = MaterialTheme.typography.headlineLarge,
                        color = VioletDeep
                    )
                    Text(
                        text = stringResource(R.string.home_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                TextButton(onClick = onToggleLanguage) {
                    Icon(Icons.Rounded.Translate, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.size(6.dp))
                    Text(stringResource(R.string.home_language))
                }
            }

            Spacer(Modifier.height(18.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                StatChip(
                    value = state.entryCount.toString(),
                    label = stringResource(R.string.home_stat_entries),
                    tint = Lilac,
                    modifier = Modifier.weight(1f)
                )
                StatChip(
                    value = state.recordingCount.toString(),
                    label = stringResource(R.string.home_stat_captures),
                    tint = Mint,
                    modifier = Modifier.weight(1f)
                )
                StatChip(
                    value = stringResource(
                        if (state.keystoreReady) R.string.home_storage_keystore_ok else R.string.home_stat_storage
                    ),
                    label = stringResource(R.string.home_storage_keystore),
                    tint = Amber,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(18.dp))

            BentoTile(
                title = stringResource(R.string.home_card_capture_title),
                body = stringResource(R.string.home_card_capture_body),
                icon = Icons.Rounded.Videocam,
                tint = Peach,
                onClick = onOpenCapture,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                BentoTile(
                    title = stringResource(R.string.home_card_qr_title),
                    body = stringResource(R.string.home_card_qr_body),
                    icon = Icons.Rounded.QrCodeScanner,
                    tint = Mint,
                    onClick = onOpenQr,
                    modifier = Modifier.weight(1f)
                )
                BentoTile(
                    title = stringResource(R.string.home_card_vault_title),
                    body = stringResource(R.string.home_card_vault_body),
                    icon = Icons.Rounded.AccountTree,
                    tint = Lilac,
                    onClick = onOpenVault,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(22.dp))

            Text(
                text = stringResource(R.string.home_recent_captures),
                style = MaterialTheme.typography.headlineSmall,
                color = VioletDeep
            )
            Spacer(Modifier.height(8.dp))
            if (state.recent.isEmpty()) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = stringResource(R.string.home_no_captures),
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(16.dp),
                        textAlign = TextAlign.Start
                    )
                }
            } else {
                state.recent.forEach { item ->
                    RecordingRow(item = item, onOpen = { onOpenRecording(item) })
                    Spacer(Modifier.height(8.dp))
                }
            }
        }
    }
}

@Composable
private fun StatChip(value: String, label: String, tint: androidx.compose.ui.graphics.Color, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(tint)
            .padding(horizontal = 12.dp, vertical = 12.dp)
    ) {
        Text(text = value, style = MaterialTheme.typography.titleMedium, color = VioletDeep)
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = VioletDeep)
    }
}

@Composable
private fun BentoTile(
    title: String,
    body: String,
    icon: ImageVector,
    tint: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(containerColor = tint),
        shape = RoundedCornerShape(22.dp),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(VioletDeep.copy(alpha = 0.08f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = VioletDeep)
            }
            Spacer(Modifier.height(10.dp))
            Text(text = title, style = MaterialTheme.typography.titleMedium, color = VioletDeep)
            Spacer(Modifier.height(4.dp))
            Text(text = body, style = MaterialTheme.typography.bodyMedium, color = VioletDeep.copy(alpha = 0.75f))
        }
    }
}

@Composable
fun RecordingRow(item: RecordingItem, onOpen: () -> Unit) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Rounded.Videocam, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.size(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = item.name, style = MaterialTheme.typography.titleMedium)
                Text(text = item.sizeLabel, style = MaterialTheme.typography.labelSmall)
            }
            TextButton(onClick = onOpen) {
                Text(stringResource(R.string.capture_share))
            }
        }
    }
}
