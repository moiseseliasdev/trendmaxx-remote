package com.trendmaxx.remote.domain.model

sealed class CommandResult<out T> {
    data class Success<T>(val data: T) : CommandResult<T>()
    data class Failure(val error: ProtocolError) : CommandResult<Nothing>()
}

sealed class ProtocolError(message: String) : Exception(message) {
    data object Network : ProtocolError("Network error")
    data object Timeout : ProtocolError("Connection timed out")
    data object InvalidResponse : ProtocolError("Invalid receiver response")
    data object PairingRejected : ProtocolError("Pairing code rejected")
    data object Unknown : ProtocolError("Unknown receiver error")
    data class Receiver(val code: Int, val reason: String) : ProtocolError(reason)
}
