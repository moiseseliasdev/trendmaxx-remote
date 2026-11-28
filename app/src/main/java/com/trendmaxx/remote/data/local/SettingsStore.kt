package com.trendmaxx.remote.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.trendmaxx.remote.domain.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore by preferencesDataStore(name = "app_settings")

class SettingsStore(private val context: Context) {
    private val themeModeKey = stringPreferencesKey("theme_mode")
    private val coloredKeysKey = booleanPreferencesKey("colored_keys")

    val themeMode: Flow<ThemeMode> = context.settingsDataStore.data.map { prefs ->
        runCatching {
            ThemeMode.valueOf(prefs[themeModeKey] ?: ThemeMode.SYSTEM.name)
        }.getOrDefault(ThemeMode.SYSTEM)
    }

    val coloredKeys: Flow<Boolean> = context.settingsDataStore.data.map { prefs ->
        prefs[coloredKeysKey] ?: true
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.settingsDataStore.edit { prefs ->
            prefs[themeModeKey] = mode.name
        }
    }

    suspend fun setColoredKeys(enabled: Boolean) {
        context.settingsDataStore.edit { prefs ->
            prefs[coloredKeysKey] = enabled
        }
    }
}
