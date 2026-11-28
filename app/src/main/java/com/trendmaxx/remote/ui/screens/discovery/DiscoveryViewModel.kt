package com.trendmaxx.remote.ui.screens.discovery

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.trendmaxx.remote.data.repository.DeviceRepository
import com.trendmaxx.remote.domain.model.CommandResult
import com.trendmaxx.remote.domain.model.DiscoveredDevice
import com.trendmaxx.remote.domain.model.PairedDevice
import com.trendmaxx.remote.domain.model.ProtocolError
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class DiscoveryUiState(
    val scanning: Boolean = false,
    val devices: List<DiscoveredDevice> = emptyList(),
    val pairedDevice: PairedDevice? = null,
    val pairingDevice: DiscoveredDevice? = null,
    val pairing: Boolean = false,
    val message: String? = null,
)

class DiscoveryViewModel(private val repository: DeviceRepository) : ViewModel() {
    private val scanning = MutableStateFlow(false)
    private val devices = MutableStateFlow<List<DiscoveredDevice>>(emptyList())
    private val pairingDevice = MutableStateFlow<DiscoveredDevice?>(null)
    private val pairing = MutableStateFlow(false)
    private val message = MutableStateFlow<String?>(null)

    @Suppress("UNCHECKED_CAST")
    val uiState: StateFlow<DiscoveryUiState> = combine(
        scanning,
        devices,
        repository.pairedDevice,
        pairingDevice,
        pairing,
        message,
    ) { values ->
        DiscoveryUiState(
            scanning = values[0] as Boolean,
            devices = values[1] as List<DiscoveredDevice>,
            pairedDevice = values[2] as PairedDevice?,
            pairingDevice = values[3] as DiscoveredDevice?,
            pairing = values[4] as Boolean,
            message = values[5] as String?,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DiscoveryUiState())

    fun scan() {
        viewModelScope.launch {
            scanning.value = true
            message.value = null
            runCatching { repository.scan() }
                .onSuccess { found ->
                    devices.value = found
                    if (found.isEmpty()) message.value = "Nenhum dispositivo encontrado. Verifique se o receptor está ligado na mesma rede."
                }
                .onFailure { e ->
                    message.value = e.message ?: "Falha ao buscar dispositivos."
                }
            scanning.value = false
        }
    }

    fun openPairing(device: DiscoveredDevice) {
        pairingDevice.value = device
        message.value = null
    }

    fun dismissPairing() {
        if (!pairing.value) pairingDevice.value = null
    }

    fun pair(code: String) {
        val device = pairingDevice.value ?: return
        viewModelScope.launch {
            pairing.value = true
            message.value = null
            when (val result = repository.pair(device, code)) {
                is CommandResult.Success -> {
                    pairingDevice.value = null
                    message.value = "Dispositivo pareado: ${result.data.alias}"
                }
                is CommandResult.Failure -> {
                    message.value = errorMessage(result.error)
                }
            }
            pairing.value = false
        }
    }

    fun forgetDevice() {
        viewModelScope.launch {
            repository.clear()
            message.value = "Dispositivo removido."
        }
    }

    fun consumeMessage() { message.value = null }

    private fun errorMessage(error: ProtocolError): String = when (error) {
        ProtocolError.Network -> "Falha de rede. Confirme se o celular está na mesma rede do receptor."
        ProtocolError.Timeout -> "Tempo esgotado ao conectar ao receptor."
        ProtocolError.InvalidResponse -> "Resposta inválida do receptor."
        ProtocolError.PairingRejected -> "Código de pareamento rejeitado."
        ProtocolError.Unknown -> "Erro desconhecido do receptor."
        is ProtocolError.Receiver -> "Erro do receptor: ${error.reason}"
    }
}
