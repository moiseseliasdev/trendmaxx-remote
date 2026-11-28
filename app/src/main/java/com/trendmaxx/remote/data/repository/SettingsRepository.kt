package com.trendmaxx.remote.data.repository

import com.trendmaxx.remote.data.local.SettingsStore
import com.trendmaxx.remote.domain.model.ThemeMode
import kotlinx.coroutines.flow.Flow

class SettingsRepository(private val store: SettingsStore) {
    val themeMode: Flow<ThemeMode> = store.themeMode
    val coloredKeys: Flow<Boolean> = store.coloredKeys

    suspend fun setThemeMode(mode: ThemeMode) = store.setThemeMode(mode)
    suspend fun setColoredKeys(enabled: Boolean) = store.setColoredKeys(enabled)
}
