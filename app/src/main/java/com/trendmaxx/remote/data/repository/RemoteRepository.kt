package com.trendmaxx.remote.data.repository

import com.trendmaxx.remote.data.protocol.ReceiverProtocol
import com.trendmaxx.remote.domain.model.CommandResult
import com.trendmaxx.remote.domain.model.PairedDevice
import com.trendmaxx.remote.domain.model.RemoteKey

class RemoteRepository(
    private val protocol: ReceiverProtocol = ReceiverProtocol(),
) {
    suspend fun sendKey(device: PairedDevice, key: RemoteKey): CommandResult<Unit> {
        val port = device.port.toIntOrNull() ?: return CommandResult.Failure(
            com.trendmaxx.remote.domain.model.ProtocolError.InvalidResponse,
        )
        return protocol.sendKey(device.ip, port, device.deviceId, key)
    }

    suspend fun testConnection(device: PairedDevice): CommandResult<Unit> {
        val port = device.port.toIntOrNull() ?: return CommandResult.Failure(
            com.trendmaxx.remote.domain.model.ProtocolError.InvalidResponse,
        )
        return protocol.testConnection(device.ip, port, device.deviceId)
    }
}
