package com.trendmaxx.remote.ui.screens.discovery

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.trendmaxx.remote.domain.model.DiscoveredDevice

@Composable
fun DiscoveryScreen(viewModel: DiscoveryViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    PairingDialog(
        device = state.pairingDevice,
        pairing = state.pairing,
        onDismiss = viewModel::dismissPairing,
        onConfirm = viewModel::pair,
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Text("Dispositivos", style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(4.dp))
            Text(
                "Encontre receptores Trend/DuoSat na sua rede local.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        item {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Button(onClick = viewModel::scan, enabled = !state.scanning) {
                    Text(if (state.scanning) "Buscando..." else "Buscar")
                }
                if (state.scanning) {
                    CircularProgressIndicator(modifier = Modifier.height(24.dp), strokeWidth = 2.dp)
                }
            }
        }

        state.pairedDevice?.let { paired ->
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                ) {
                    Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Dispositivo pareado", style = MaterialTheme.typography.labelLarge)
                        Text(paired.alias, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                        Text("${paired.ip}:${paired.port}", style = MaterialTheme.typography.bodyMedium)
                        Text("ID: ${paired.deviceId}", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }

        state.message?.let { msg ->
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        msg,
                        modifier = Modifier.padding(16.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
        }

        if (state.devices.isEmpty() && !state.scanning) {
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Nenhum dispositivo na lista", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Toque em Buscar para enviar o broadcast UDP na porta 18888. O receptor precisa estar ligado e na mesma rede Wi-Fi.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        items(state.devices, key = { "${it.ip}:${it.port}" }) { device ->
            DeviceCard(device = device, onPair = { viewModel.openPairing(device) })
        }
    }
}

@Composable
private fun DeviceCard(device: DiscoveredDevice, onPair: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(device.alias.ifBlank { device.ip }, style = MaterialTheme.typography.titleMedium)
                Text("${device.ip}:${device.port}", style = MaterialTheme.typography.bodyMedium)
                val meta = listOf(device.model, device.version).filter { it.isNotBlank() }.joinToString(" • ")
                if (meta.isNotBlank()) {
                    Text(meta, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            OutlinedButton(onClick = onPair) { Text("Parear") }
        }
    }
}

@Composable
private fun PairingDialog(
    device: DiscoveredDevice?,
    pairing: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
) {
    if (device == null) return
    var code by rememberSaveable(device.ip, device.port) { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Parear com ${device.alias.ifBlank { device.ip }}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Digite o código exibido no receptor.")
                OutlinedTextField(
                    value = code,
                    onValueChange = { code = it.filter(Char::isDigit).take(8) },
                    label = { Text("Código") },
                    singleLine = true,
                )
            }
        },
        confirmButton = {
            Button(onClick = { onConfirm(code) }, enabled = code.isNotBlank() && !pairing) {
                Text(if (pairing) "Pareando..." else "Parear")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !pairing) { Text("Cancelar") }
        },
    )
}
