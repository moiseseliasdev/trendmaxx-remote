package com.trendmaxx.remote.ui.screens.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.trendmaxx.remote.R
import com.trendmaxx.remote.domain.model.ThemeMode
import com.trendmaxx.remote.ui.icons.AppIcons
import com.trendmaxx.remote.ui.screens.discovery.DiscoveryViewModel

@Composable
fun SettingsScreen(
    viewModel: DiscoveryViewModel,
    settingsViewModel: SettingsViewModel,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val themeMode by settingsViewModel.themeMode.collectAsStateWithLifecycle()
    val coloredKeys by settingsViewModel.coloredKeys.collectAsStateWithLifecycle()
    val paired = state.pairedDevice

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Text("Ajustes", style = MaterialTheme.typography.headlineMedium)
            Text(
                "Configurações do app e informações do dispositivo.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(stringResource(R.string.settings_theme), style = MaterialTheme.typography.titleMedium)
                    Text(
                        stringResource(R.string.settings_theme_description),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ThemeMode.entries.forEach { mode ->
                            FilterChip(
                                selected = themeMode == mode,
                                onClick = { settingsViewModel.setThemeMode(mode) },
                                label = {
                                    Text(
                                        themeModeLabel(mode),
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1,
                                    )
                                },
                                leadingIcon = if (themeMode == mode) {
                                    {
                                        Icon(
                                            themeModeIcon(mode),
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp),
                                        )
                                    }
                                } else {
                                    null
                                },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }
        }

        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(stringResource(R.string.settings_remote_appearance), style = MaterialTheme.typography.titleMedium)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                            Text(stringResource(R.string.settings_colored_keys), style = MaterialTheme.typography.bodyLarge)
                            Text(
                                stringResource(R.string.settings_colored_keys_description),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Switch(
                            checked = coloredKeys,
                            onCheckedChange = settingsViewModel::setColoredKeys,
                        )
                    }
                }
            }
        }

        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Dispositivo atual", style = MaterialTheme.typography.titleMedium)
                    if (paired != null) {
                        Text("${paired.alias} — ${paired.ip}:${paired.port}", style = MaterialTheme.typography.bodyMedium)
                        Text("ID: ${paired.deviceId}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        OutlinedButton(
                            onClick = viewModel::forgetDevice,
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                        ) {
                            Text("Esquecer dispositivo")
                        }
                    } else {
                        Text(
                            "Nenhum dispositivo pareado. Use a aba Dispositivos para buscar e parear.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        item {
            SettingCard(
                "Rede",
                "O protocolo legado usa HTTP/TCP cleartext na rede local. O app já inclui network security config para permitir isso. O receptor e o celular devem estar na mesma rede.",
            )
        }

        item {
            val uriHandler = LocalUriHandler.current
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Sobre", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "TrendMaxx Remote — recriação moderna do controle DuoSat Trend Maxx. v1 com paridade funcional: descoberta, pareamento, três páginas de controle e comandos remotos.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        "Desenvolvido por Moisés",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    androidx.compose.material3.TextButton(
                        onClick = { uriHandler.openUri("https://github.com/moiseseliasdev") },
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp),
                    ) {
                        Text("github.com/moiseseliasdev")
                    }
                }
            }
        }
    }
}

@Composable
private fun themeModeLabel(mode: ThemeMode): String = when (mode) {
    ThemeMode.LIGHT -> stringResource(R.string.settings_theme_light)
    ThemeMode.DARK -> stringResource(R.string.settings_theme_dark)
    ThemeMode.SYSTEM -> stringResource(R.string.settings_theme_system)
}

@Composable
private fun themeModeIcon(mode: ThemeMode): ImageVector = when (mode) {
    ThemeMode.LIGHT -> AppIcons.LightMode
    ThemeMode.DARK -> AppIcons.DarkMode
    ThemeMode.SYSTEM -> AppIcons.BrightnessAuto
}

@Composable
private fun SettingCard(title: String, description: String) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
