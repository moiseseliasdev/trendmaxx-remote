package com.trendmaxx.remote.ui.screens.remote

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.trendmaxx.remote.data.repository.DeviceRepository
import com.trendmaxx.remote.data.repository.RemoteRepository
import com.trendmaxx.remote.domain.model.CommandResult
import com.trendmaxx.remote.domain.model.PairedDevice
import com.trendmaxx.remote.domain.model.ProtocolError
import com.trendmaxx.remote.domain.model.RemoteKey
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class RemoteUiState(
    val pairedDevice: PairedDevice? = null,
    val sending: Boolean = false,
    val lastKey: RemoteKey? = null,
    val message: String? = null,
)

class RemoteViewModel(
    deviceRepository: DeviceRepository,
    private val remoteRepository: RemoteRepository,
) : ViewModel() {
    private val sending = MutableStateFlow(false)
    private val lastKey = MutableStateFlow<RemoteKey?>(null)
    private val message = MutableStateFlow<String?>(null)
    private val pairedDevice = deviceRepository.pairedDevice
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val uiState: StateFlow<RemoteUiState> = combine(
        pairedDevice,
        sending,
        lastKey,
        message,
    ) { device, isSending, key, msg ->
        RemoteUiState(
            pairedDevice = device,
            sending = isSending,
            lastKey = key,
            message = msg,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), RemoteUiState())

    fun sendKey(key: RemoteKey) {
        val device = pairedDevice.value ?: run {
            message.value = "Nenhum dispositivo pareado. Vá em Dispositivos para parear."
            return
        }
        viewModelScope.launch {
            sending.value = true
            lastKey.value = key
            when (val result = remoteRepository.sendKey(device, key)) {
                is CommandResult.Success -> message.value = null
                is CommandResult.Failure -> message.value = errorMessage(result.error)
            }
            sending.value = false
        }
    }

    fun testConnection() {
        val device = pairedDevice.value ?: return
        viewModelScope.launch {
            sending.value = true
            when (val result = remoteRepository.testConnection(device)) {
                is CommandResult.Success -> message.value = "Conexão OK com ${device.alias}."
                is CommandResult.Failure -> message.value = errorMessage(result.error)
            }
            sending.value = false
        }
    }

    fun consumeMessage() { message.value = null }

    private fun errorMessage(error: ProtocolError): String = when (error) {
        ProtocolError.Network -> "Falha de rede ao enviar comando."
        ProtocolError.Timeout -> "Tempo esgotado ao conectar ao receptor."
        ProtocolError.InvalidResponse -> "Resposta inválida do receptor."
        ProtocolError.PairingRejected -> "Pareamento rejeitado pelo receptor."
        ProtocolError.Unknown -> "Erro desconhecido do receptor."
        is ProtocolError.Receiver -> "Erro do receptor: ${error.reason}"
    }
}
