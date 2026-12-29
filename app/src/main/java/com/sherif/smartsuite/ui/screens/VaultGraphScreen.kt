package com.sherif.smartsuite.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.sherif.smartsuite.R
import com.sherif.smartsuite.ui.SuiteScaffold
import com.sherif.smartsuite.ui.VaultNode
import com.sherif.smartsuite.ui.VaultUiState
import com.sherif.smartsuite.ui.theme.Amber
import com.sherif.smartsuite.ui.theme.Lilac
import com.sherif.smartsuite.ui.theme.Mint
import com.sherif.smartsuite.ui.theme.Peach
import com.sherif.smartsuite.ui.theme.Violet
import com.sherif.smartsuite.ui.theme.VioletDeep
import com.sherif.smartsuite.vault.GraphLayout
import kotlin.math.roundToInt

private val nodePalette = listOf(Peach, Mint, Lilac, Amber)

@Composable
fun VaultGraphScreen(
    state: VaultUiState,
    onUnlock: () -> Unit,
    onSearch: (String) -> Unit,
    onAdd: (String, List<String>) -> Unit,
    onTabSelected: (Int) -> Unit
) {
    var showAdd by remember { mutableStateOf(false) }

    SuiteScaffold(selected = 3, onTabSelected = onTabSelected) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            Text(
                text = stringResource(R.string.vault_title),
                style = MaterialTheme.typography.headlineLarge,
                color = VioletDeep
            )
            Text(
                text = stringResource(R.string.vault_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(12.dp))
            Surface(color = Mint, shape = RoundedCornerShape(12.dp)) {
                Text(
                    text = stringResource(R.string.vault_secure_badge),
                    style = MaterialTheme.typography.labelSmall,
                    color = VioletDeep,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }

            Spacer(Modifier.height(16.dp))

            if (!state.unlocked) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Lilac),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = VioletDeep,
                            modifier = Modifier.size(34.dp)
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(stringResource(R.string.vault_locked_title), style = MaterialTheme.typography.headlineSmall)
                        Text(
                            text = stringResource(R.string.vault_locked_body),
                            style = MaterialTheme.typography.bodyMedium,
                            color = VioletDeep.copy(alpha = 0.8f)
                        )
                        Spacer(Modifier.height(12.dp))
                        Button(onClick = onUnlock) { Text(stringResource(R.string.vault_unlock)) }
                        if (!state.biometricAvailable) {
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = stringResource(R.string.vault_biometric_unavailable),
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                }
                return@Column
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = state.search,
                    onValueChange = onSearch,
                    singleLine = true,
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    placeholder = { Text(stringResource(R.string.vault_search)) },
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.size(8.dp))
                Button(onClick = { showAdd = true }) {
                    Icon(Icons.Rounded.Add, contentDescription = null)
                }
            }

            Spacer(Modifier.height(12.dp))
            Text(
                text = stringResource(
                    R.string.vault_count,
                    state.nodes.size,
                    state.nodes.sumOf { it.services.size }
                ),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(8.dp))

            if (state.nodes.isEmpty()) {
                Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(18.dp)) {
                    Text(
                        text = stringResource(
                            if (state.search.isBlank()) R.string.vault_empty else R.string.vault_no_matches
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            } else {
                VaultGraphCanvas(state.nodes)
                Spacer(Modifier.height(14.dp))
                state.nodes.forEachIndexed { index, node ->
                    AccountRow(node = node, tint = nodePalette[index % nodePalette.size])
                    Spacer(Modifier.height(8.dp))
                }
            }

            if (state.message != null) {
                Spacer(Modifier.height(8.dp))
                Text(text = state.message, style = MaterialTheme.typography.labelSmall)
            }
        }
    }

    if (showAdd) {
        AddAccountDialog(
            onDismiss = { showAdd = false },
            onSave = { email, services ->
                showAdd = false
                onAdd(email, services)
            }
        )
    }
}

@Composable
private fun VaultGraphCanvas(nodes: List<VaultNode>) {
    val density = LocalDensity.current
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .height(330.dp)
            .clip(RoundedCornerShape(26.dp))
            .background(Color(0xFFF6EFFF))
    ) {
        val widthPx = with(density) { maxWidth.toPx() }
        val heightPx = with(density) { maxHeight.toPx() }
        val hub = GraphLayout.Node(widthPx / 2f, heightPx / 2f)
        val ringRadius = minOf(widthPx, heightPx) * 0.32f
        val accountPositions = GraphLayout.ring(nodes.size, hub.x, hub.y, ringRadius)

        Canvas(modifier = Modifier.fillMaxSize()) {
            accountPositions.forEachIndexed { index, position ->
                val control = GraphLayout.controlPoint(hub, position, if (index % 2 == 0) 26f else -26f)
                val path = Path().apply {
                    moveTo(hub.x, hub.y)
                    quadraticBezierTo(control.x, control.y, position.x, position.y)
                }
                drawPath(
                    path = path,
                    color = Violet.copy(alpha = 0.45f),
                    style = Stroke(width = 3f)
                )
                val services = nodes[index].services
                GraphLayout.orbit(position, services.size, ringRadius * 0.38f).forEach { servicePoint ->
                    drawLine(
                        color = VioletDeep.copy(alpha = 0.22f),
                        start = Offset(position.x, position.y),
                        end = Offset(servicePoint.x, servicePoint.y),
                        strokeWidth = 2f
                    )
                    drawCircle(color = Mint, radius = 7f, center = Offset(servicePoint.x, servicePoint.y))
                }
            }
            drawCircle(color = Amber, radius = 30f, center = Offset(hub.x, hub.y))
        }

        // Service initials
        accountPositions.forEachIndexed { index, position ->
            val services = nodes[index].services
            GraphLayout.orbit(position, services.size, ringRadius * 0.38f).forEachIndexed { sIndex, servicePoint ->
                val label = services[sIndex].take(1)
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = VioletDeep,
                    modifier = Modifier.offset {
                        IntOffset(
                            (servicePoint.x - with(density) { 5.dp.toPx() }).roundToInt(),
                            (servicePoint.y - with(density) { 7.dp.toPx() }).roundToInt()
                        )
                    }
                )
            }
        }

        // Account nodes
        accountPositions.forEachIndexed { index, position ->
            val tint = nodePalette[index % nodePalette.size]
            Box(
                modifier = Modifier
                    .offset {
                        IntOffset(
                            (position.x - with(density) { 26.dp.toPx() }).roundToInt(),
                            (position.y - with(density) { 26.dp.toPx() }).roundToInt()
                        )
                    }
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(tint),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val eyeRadius = size.minDimension * 0.07f
                    val eyeY = size.height * 0.42f
                    val leftEyeX = size.width * 0.34f
                    val rightEyeX = size.width * 0.66f
                    drawCircle(VioletDeep, eyeRadius, Offset(leftEyeX, eyeY))
                    drawCircle(VioletDeep, eyeRadius, Offset(rightEyeX, eyeY))
                    drawArc(
                        color = VioletDeep,
                        startAngle = 20f,
                        sweepAngle = 140f,
                        useCenter = false,
                        topLeft = Offset(size.width * 0.32f, size.height * 0.50f),
                        size = androidx.compose.ui.geometry.Size(size.width * 0.36f, size.height * 0.26f),
                        style = Stroke(width = size.minDimension * 0.05f)
                    )
                }
            }
            Text(
                text = nodes[index].email,
                style = MaterialTheme.typography.labelSmall,
                color = VioletDeep,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .offset {
                        IntOffset(
                            (position.x - with(density) { 58.dp.toPx() }).roundToInt(),
                            (position.y + with(density) { 34.dp.toPx() }).roundToInt()
                        )
                    }
                    .size(width = 116.dp, height = 18.dp)
            )
        }
    }
}

@Composable
private fun AccountRow(node: VaultNode, tint: Color) {
    Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(18.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(tint),
                contentAlignment = Alignment.Center
            ) {
                Text(text = node.email.take(1).uppercase(), style = MaterialTheme.typography.titleMedium)
            }
            Spacer(Modifier.size(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = node.email, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = node.services.joinToString(" · "),
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun AddAccountDialog(onDismiss: () -> Unit, onSave: (String, List<String>) -> Unit) {
    var email by remember { mutableStateOf("") }
    var services by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.vault_add)) },
        text = {
            Column {
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    singleLine = true,
                    label = { Text(stringResource(R.string.vault_field_email)) }
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = services,
                    onValueChange = { services = it },
                    singleLine = true,
                    label = { Text(stringResource(R.string.vault_field_service)) }
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val parsed = services.split(',', '،').map { it.trim() }.filter { it.isNotEmpty() }
                onSave(email.trim(), parsed)
            }) { Text(stringResource(R.string.vault_save)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.vault_cancel)) }
        }
    )
}
