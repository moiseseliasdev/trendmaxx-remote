package com.trendmaxx.remote.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.trendmaxx.remote.AppContainer
import com.trendmaxx.remote.ui.screens.discovery.DiscoveryViewModel
import com.trendmaxx.remote.ui.screens.remote.RemoteViewModel
import com.trendmaxx.remote.ui.screens.settings.SettingsViewModel

class AppViewModelFactory(private val container: AppContainer) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T = when {
        modelClass.isAssignableFrom(DiscoveryViewModel::class.java) -> {
            DiscoveryViewModel(container.deviceRepository) as T
        }
        modelClass.isAssignableFrom(RemoteViewModel::class.java) -> {
            RemoteViewModel(container.deviceRepository, container.remoteRepository) as T
        }
        modelClass.isAssignableFrom(SettingsViewModel::class.java) -> {
            SettingsViewModel(container.settingsRepository) as T
        }
        else -> throw IllegalArgumentException("Unknown ViewModel: ${modelClass.name}")
    }
}
