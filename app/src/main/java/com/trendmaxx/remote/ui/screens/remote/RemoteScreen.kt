package com.trendmaxx.remote.ui.screens.remote

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.trendmaxx.remote.domain.model.RemoteKey
import com.trendmaxx.remote.ui.screens.settings.SettingsViewModel

@Composable
fun RemoteScreen(viewModel: RemoteViewModel, settingsViewModel: SettingsViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val coloredKeys by settingsViewModel.coloredKeys.collectAsStateWithLifecycle()
    var currentPage by rememberSaveable { mutableIntStateOf(1) }
    val pageLabels = listOf("123", "Controle", "PVR")

    val haptics = LocalHapticFeedback.current
    val enabled = state.pairedDevice != null && !state.sending
    val onKey: (RemoteKey) -> Unit = { key ->
        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        viewModel.sendKey(key)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Controle remoto",
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleMedium,
                )
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .background(
                            color = if (state.pairedDevice != null) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.outline
                            },
                            shape = CircleShape,
                        ),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    if (state.pairedDevice != null) "Conectado" else "Desconectado",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            val paired = state.pairedDevice
            if (paired != null) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "${paired.alias} • ${paired.ip}:${paired.port}",
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    TextButton(
                        onClick = viewModel::testConnection,
                        enabled = !state.sending,
                        modifier = Modifier.height(32.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp),
                    ) {
                        Text("Testar", style = MaterialTheme.typography.labelLarge)
                    }
                }
            } else {
                Text(
                    "Nenhum dispositivo pareado",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            state.message?.let {
                Text(
                    it,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .pointerInput(currentPage) {
                    var totalDrag = 0f
                    detectHorizontalDragGestures(
                        onDragEnd = {
                            when {
                                totalDrag > 80 && currentPage > 0 -> currentPage--
                                totalDrag < -80 && currentPage < 2 -> currentPage++
                            }
                            totalDrag = 0f
                        },
                        onDragCancel = { totalDrag = 0f },
                    ) { _, dragAmount -> totalDrag += dragAmount }
                },
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                when (currentPage) {
                    0 -> NumberPadPage(enabled = enabled, onKey = onKey, modifier = Modifier.padding(horizontal = 20.dp))
                    1 -> RemoteControlPad(enabled = enabled, onKey = onKey, coloredKeys = coloredKeys)
                    else -> PvrPage(enabled = enabled, onKey = onKey, modifier = Modifier.padding(horizontal = 20.dp))
                }
            }
        }

        Surface(color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                pageLabels.forEachIndexed { index, label ->
                    val buttonModifier = Modifier.weight(1f)
                    if (index == currentPage) {
                        FilledTonalButton(onClick = { currentPage = index }, modifier = buttonModifier) {
                            Text(label)
                        }
                    } else {
                        TextButton(onClick = { currentPage = index }, modifier = buttonModifier) {
                            Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}
