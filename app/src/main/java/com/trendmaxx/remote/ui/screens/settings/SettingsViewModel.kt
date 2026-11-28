package com.trendmaxx.remote.ui.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.trendmaxx.remote.data.repository.SettingsRepository
import com.trendmaxx.remote.domain.model.ThemeMode
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(private val settingsRepository: SettingsRepository) : ViewModel() {
    val themeMode: StateFlow<ThemeMode> = settingsRepository.themeMode
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ThemeMode.SYSTEM)

    val coloredKeys: StateFlow<Boolean> = settingsRepository.coloredKeys
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), true)

    fun setThemeMode(mode: ThemeMode) {
        if (themeMode.value == mode) return
        viewModelScope.launch {
            settingsRepository.setThemeMode(mode)
        }
    }

    fun setColoredKeys(enabled: Boolean) {
        if (coloredKeys.value == enabled) return
        viewModelScope.launch {
            settingsRepository.setColoredKeys(enabled)
        }
    }
}
