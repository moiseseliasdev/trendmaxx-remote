package com.trendmaxx.remote

import android.content.Context
import com.trendmaxx.remote.data.local.PairedDeviceStore
import com.trendmaxx.remote.data.local.SettingsStore
import com.trendmaxx.remote.data.repository.DeviceRepository
import com.trendmaxx.remote.data.repository.RemoteRepository
import com.trendmaxx.remote.data.repository.SettingsRepository

class AppContainer(context: Context) {
    private val appContext = context.applicationContext
    private val pairedDeviceStore = PairedDeviceStore(appContext)
    private val settingsStore = SettingsStore(appContext)

    val deviceRepository = DeviceRepository(store = pairedDeviceStore)
    val remoteRepository = RemoteRepository()
    val settingsRepository = SettingsRepository(store = settingsStore)
}
