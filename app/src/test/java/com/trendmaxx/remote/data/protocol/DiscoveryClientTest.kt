package com.trendmaxx.remote.data.protocol

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import java.net.DatagramPacket
import java.net.InetAddress

class DiscoveryClientTest {
    @Test
    fun `parsePacket reads legacy discovery response`() {
        val client = DiscoveryClient()
        val payload = """
            {"alias":"Sala","port":"8080","model":"Trend HD Maxx","version":"1.0"}
        """.trimIndent().toByteArray()
        val packet = DatagramPacket(payload, payload.size, InetAddress.getByName("192.168.1.50"), 18888)

        val device = client.parsePacket(packet)

        assertNotNull(device)
        device!!
        assertEquals("Sala", device.alias)
        assertEquals("192.168.1.50", device.ip)
        assertEquals("8080", device.port)
        assertEquals("Trend HD Maxx", device.model)
        assertEquals("1.0", device.version)
    }
}
