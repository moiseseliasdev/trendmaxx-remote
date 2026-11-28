package com.trendmaxx.remote.data.protocol

import com.trendmaxx.remote.domain.model.DiscoveredDevice
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import org.json.JSONTokener
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetSocketAddress
import java.net.SocketTimeoutException
import java.nio.charset.StandardCharsets

class DiscoveryClient(
    private val broadcastAddress: String = "255.255.255.255",
    private val discoverPort: Int = 18888,
    private val timeoutMs: Int = 3000,
) {
    suspend fun scan(): List<DiscoveredDevice> = withContext(Dispatchers.IO) {
        val payload = """{"version": "2.0", "os": "Android"}""".toByteArray(StandardCharsets.UTF_8)
        val sendAddress = InetSocketAddress(broadcastAddress, discoverPort)
        val recvBuffer = ByteArray(1024)
        val recvPacket = DatagramPacket(recvBuffer, recvBuffer.size)
        val found = linkedMapOf<String, DiscoveredDevice>()

        DatagramSocket().use { socket ->
            socket.soTimeout = timeoutMs
            socket.broadcast = true
            socket.send(DatagramPacket(payload, payload.size, sendAddress))

            while (true) {
                try {
                    socket.receive(recvPacket)
                    val device = parsePacket(recvPacket)
                    if (device != null) {
                        found[device.ip] = device
                    }
                } catch (_: SocketTimeoutException) {
                    break
                } catch (_: Exception) {
                    // Ignore malformed packets and keep listening until timeout.
                }
            }
        }

        found.values.toList()
    }

    internal fun parsePacket(packet: DatagramPacket): DiscoveredDevice? {
        val raw = String(packet.data, 0, packet.length, StandardCharsets.UTF_8)
        val json = JSONTokener(raw).nextValue() as? JSONObject ?: return null
        val ip = packet.address?.hostAddress ?: return null
        return DiscoveredDevice(
            alias = json.optString("alias", ip),
            ip = ip,
            port = json.optString("port", ""),
            model = json.optString("model", ""),
            version = json.optString("version", ""),
        )
    }
}
