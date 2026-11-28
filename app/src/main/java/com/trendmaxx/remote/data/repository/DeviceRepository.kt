package com.trendmaxx.remote.data.repository

import com.trendmaxx.remote.data.local.PairedDeviceStore
import com.trendmaxx.remote.data.protocol.DiscoveryClient
import com.trendmaxx.remote.data.protocol.ReceiverProtocol
import com.trendmaxx.remote.domain.model.CommandResult
import com.trendmaxx.remote.domain.model.DiscoveredDevice
import com.trendmaxx.remote.domain.model.PairedDevice
import kotlinx.coroutines.flow.Flow

class DeviceRepository(
    private val discoveryClient: DiscoveryClient = DiscoveryClient(),
    private val protocol: ReceiverProtocol = ReceiverProtocol(),
    private val store: PairedDeviceStore,
) {
    val pairedDevice: Flow<PairedDevice?> = store.pairedDevice

    suspend fun scan(): List<DiscoveredDevice> = discoveryClient.scan()

    suspend fun pair(device: DiscoveredDevice, code: String): CommandResult<PairedDevice> {
        val port = device.port.toIntOrNull() ?: return CommandResult.Failure(
            com.trendmaxx.remote.domain.model.ProtocolError.InvalidResponse,
        )
        val result = protocol.pair(device.ip, port, code)
        if (result is CommandResult.Success) {
            val paired = result.data.copy(alias = device.alias.ifBlank { device.ip })
            store.save(paired)
            return CommandResult.Success(paired)
        }
        return result
    }

    suspend fun save(device: PairedDevice) = store.save(device)

    suspend fun clear() = store.clear()
}
