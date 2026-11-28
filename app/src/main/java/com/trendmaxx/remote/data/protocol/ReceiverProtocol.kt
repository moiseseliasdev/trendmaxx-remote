package com.trendmaxx.remote.data.protocol

import com.trendmaxx.remote.domain.model.CommandResult
import com.trendmaxx.remote.domain.model.PairedDevice
import com.trendmaxx.remote.domain.model.ProtocolError
import com.trendmaxx.remote.domain.model.RemoteKey
import org.json.JSONObject
import org.json.JSONTokener

class ReceiverProtocol(
    private val client: ReceiverSocketClient = ReceiverSocketClient(),
) {
    suspend fun pair(host: String, port: Int, code: String): CommandResult<PairedDevice> {
        val request = JSONObject()
            .put("request", "pairing")
            .put("code", code)
            .toString()

        return runCatching {
            val response = client.post(host, port, "", request, expectResponse = true)
                ?: throw ProtocolError.InvalidResponse
            val json = parseJson(response)
            ensureSuccess(json)
            val deviceId = json.optString("device_id")
            if (deviceId.isBlank()) throw ProtocolError.InvalidResponse
            PairedDevice(deviceId = deviceId, alias = host, ip = host, port = port.toString())
        }.toCommandResult()
    }

    suspend fun sendKey(host: String, port: Int, deviceId: String, key: RemoteKey): CommandResult<Unit> {
        val request = requestPrefix("key_command", deviceId)
            .put("key", key.protocolValue)
            .toString()

        return runCatching {
            val response = client.post(host, port, "", request, expectResponse = true)
                ?: throw ProtocolError.InvalidResponse
            ensureSuccess(parseJson(response))
        }.toCommandResult()
    }

    suspend fun testConnection(host: String, port: Int, deviceId: String): CommandResult<Unit> {
        val request = requestPrefix("test", deviceId).toString()
        return runCatching {
            val response = client.post(host, port, "", request, expectResponse = true)
                ?: throw ProtocolError.InvalidResponse
            ensureSuccess(parseJson(response))
        }.toCommandResult()
    }

    internal fun requestPrefix(type: String, deviceId: String): JSONObject =
        JSONObject()
            .put("request", type)
            .put("device_id", deviceId)

    internal fun parseJson(response: String): JSONObject {
        val value = JSONTokener(response).nextValue()
        return value as? JSONObject ?: throw ProtocolError.InvalidResponse
    }

    internal fun ensureSuccess(response: JSONObject) {
        if (response.optBoolean("result", false)) return
        val reason = response.optString("reason", "unknown")
        throw mapReceiverError(reason)
    }

    internal fun mapReceiverError(reason: String): ProtocolError {
        val code = when (reason) {
            "request unknown" -> -3
            "format unknown" -> -4
            "code unmatch" -> -5
            "wrong state" -> -6
            "unpaired" -> -7
            "no timer" -> -8
            "invalid" -> -9
            "had passed" -> -10
            "already" -> -11
            else -> -1
        }
        return when (code) {
            -5 -> ProtocolError.PairingRejected
            -1 -> ProtocolError.Unknown
            else -> ProtocolError.Receiver(code, reason)
        }
    }

    private fun <T> Result<T>.toCommandResult(): CommandResult<T> = fold(
        onSuccess = { CommandResult.Success(it) },
        onFailure = { error ->
            val protocolError = error as? ProtocolError ?: ProtocolError.Network
            CommandResult.Failure(protocolError)
        },
    )
}
