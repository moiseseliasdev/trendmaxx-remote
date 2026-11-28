package com.trendmaxx.remote.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.ui.graphics.vector.ImageVector
import com.trendmaxx.remote.ui.icons.AppIcons

enum class AppDestination(
    val route: String,
    val label: String,
    val icon: ImageVector,
) {
    Discovery("discovery", "Dispositivos", AppIcons.Dns),
    Remote("remote", "Controle", AppIcons.SettingsRemote),
    Settings("settings", "Ajustes", Icons.Outlined.Settings),
}
