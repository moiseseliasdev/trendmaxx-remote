package com.trendmaxx.remote.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.trendmaxx.remote.domain.model.PairedDevice
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONObject

private val Context.deviceDataStore by preferencesDataStore(name = "paired_device")

class PairedDeviceStore(private val context: Context) {
    private val deviceKey = stringPreferencesKey("paired_device_json")

    val pairedDevice: Flow<PairedDevice?> = context.deviceDataStore.data.map { prefs ->
        prefs[deviceKey]?.let { decode(it) }
    }

    suspend fun save(device: PairedDevice) {
        context.deviceDataStore.edit { prefs ->
            prefs[deviceKey] = encode(device)
        }
    }

    suspend fun clear() {
        context.deviceDataStore.edit { prefs ->
            prefs.remove(deviceKey)
        }
    }

    private fun encode(device: PairedDevice): String = JSONObject()
        .put("deviceId", device.deviceId)
        .put("alias", device.alias)
        .put("ip", device.ip)
        .put("port", device.port)
        .put("lastUsedAt", device.lastUsedAt)
        .toString()

    private fun decode(raw: String): PairedDevice? = runCatching {
        val json = JSONObject(raw)
        PairedDevice(
            deviceId = json.getString("deviceId"),
            alias = json.optString("alias", json.optString("ip")),
            ip = json.getString("ip"),
            port = json.getString("port"),
            lastUsedAt = json.optLong("lastUsedAt", System.currentTimeMillis()),
        )
    }.getOrNull()
}
