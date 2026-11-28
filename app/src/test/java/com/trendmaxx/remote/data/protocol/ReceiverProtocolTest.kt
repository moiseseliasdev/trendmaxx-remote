package com.trendmaxx.remote.data.protocol

import com.trendmaxx.remote.domain.model.ProtocolError
import com.trendmaxx.remote.domain.model.RemoteKey
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ReceiverProtocolTest {
    private val protocol = ReceiverProtocol()

    @Test
    fun `request prefix matches legacy format fields`() {
        val json = protocol.requestPrefix("key_command", "device-123")
        assertEquals("key_command", json.getString("request"))
        assertEquals("device-123", json.getString("device_id"))
    }

    @Test
    fun `key command payload uses ordinal protocol value`() {
        val request = protocol.requestPrefix("key_command", "abc")
            .put("key", RemoteKey.V_KEY_POWER.protocolValue)
        assertEquals(19, request.getInt("key"))
    }

    @Test
    fun `pairing payload shape is valid`() {
        val request = JSONObject()
            .put("request", "pairing")
            .put("code", "1234")
        assertEquals("pairing", request.getString("request"))
        assertEquals("1234", request.getString("code"))
    }

    @Test
    fun `successful response passes`() {
        protocol.ensureSuccess(JSONObject("""{"result":true}"""))
    }

    @Test
    fun `code unmatch maps to pairing rejected`() {
        val error = protocol.mapReceiverError("code unmatch")
        assertTrue(error is ProtocolError.PairingRejected)
    }

    @Test
    fun `known receiver reason maps to receiver error`() {
        val error = protocol.mapReceiverError("unpaired")
        assertTrue(error is ProtocolError.Receiver)
        error as ProtocolError.Receiver
        assertEquals(-7, error.code)
        assertEquals("unpaired", error.reason)
    }

    @Test
    fun `unknown reason maps to unknown error`() {
        val error = protocol.mapReceiverError("something else")
        assertTrue(error is ProtocolError.Unknown)
    }

    @Test
    fun `http request builder includes ALiPlay user agent and content length`() {
        val client = ReceiverSocketClient()
        val request = client.buildRequest(
            requestLine = "POST / HTTP/1.1",
            host = "192.168.1.10",
            port = 8080,
            body = "{\"request\":\"test\"}",
        ).toString(Charsets.UTF_8)

        assertTrue(request.contains("User-Agent: ALiPlay 2.0 @ Android\r\n"))
        assertTrue(request.contains("Host: 192.168.1.10:8080\r\n"))
        assertTrue(request.contains("Content-Length: 18\r\n"))
        assertTrue(request.endsWith("\r\n\r\n{\"request\":\"test\"}"))
    }
}
