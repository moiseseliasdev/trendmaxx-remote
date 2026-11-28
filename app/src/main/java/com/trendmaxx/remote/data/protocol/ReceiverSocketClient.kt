package com.trendmaxx.remote.data.protocol

import com.trendmaxx.remote.domain.model.ProtocolError
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.ByteArrayOutputStream
import java.net.InetSocketAddress
import java.net.Socket
import java.nio.charset.StandardCharsets

class ReceiverSocketClient(
    private val connectTimeoutMs: Int = 5000,
    private val readTimeoutMs: Int = 5000,
    private val maxResponseBytes: Int = 65_536,
) {
    suspend fun post(
        host: String,
        port: Int,
        target: String,
        body: String,
        expectResponse: Boolean = true,
    ): String? = withContext(Dispatchers.IO) {
        request(host, port, "POST /$target HTTP/1.1", body, expectResponse)
    }

    suspend fun get(
        host: String,
        port: Int,
        target: String,
    ): String = withContext(Dispatchers.IO) {
        request(host, port, "GET /$target HTTP/1.1", null, true)
            ?: throw ProtocolError.InvalidResponse
    }

    private fun request(
        host: String,
        port: Int,
        requestLine: String,
        body: String?,
        expectResponse: Boolean,
    ): String? {
        Socket().use { socket ->
            try {
                socket.connect(InetSocketAddress(host, port), connectTimeoutMs)
                socket.soTimeout = readTimeoutMs
                socket.tcpNoDelay = true

                val payload = buildRequest(requestLine, host, port, body)
                BufferedOutputStream(socket.getOutputStream()).apply {
                    write(payload)
                    flush()
                }

                if (!expectResponse) return null

                val input = BufferedInputStream(socket.getInputStream())
                val (contentLength, initialBody) = readHeadersAndInitialBody(input)
                if (contentLength < 0) throw ProtocolError.InvalidResponse
                val bytesToRead = contentLength.coerceAtMost(maxResponseBytes)
                val bodyBytes = if (initialBody.size >= bytesToRead) {
                    initialBody.copyOf(bytesToRead)
                } else {
                    initialBody + readExact(input, bytesToRead - initialBody.size)
                }
                return bodyBytes.toString(StandardCharsets.UTF_8)
            } catch (e: ProtocolError) {
                throw e
            } catch (_: java.net.SocketTimeoutException) {
                throw ProtocolError.Timeout
            } catch (_: Exception) {
                throw ProtocolError.Network
            }
        }
    }

    internal fun buildRequest(requestLine: String, host: String, port: Int, body: String?): ByteArray {
        val bodyBytes = body?.toByteArray(StandardCharsets.UTF_8) ?: ByteArray(0)
        val header = buildString {
            append(requestLine).append("\r\n")
            append("User-Agent: ALiPlay 2.0 @ Android\r\n")
            append("Host: ").append(host).append(":").append(port).append("\r\n")
            if (body != null) {
                append("Content-Length: ").append(bodyBytes.size).append("\r\n")
            }
            append("\r\n")
        }
        return header.toByteArray(StandardCharsets.UTF_8) + bodyBytes
    }

    private fun readHeadersAndInitialBody(input: BufferedInputStream): Pair<Int, ByteArray> {
        val headerBytes = ByteArrayOutputStream()
        var contentLength = -1
        val delimiter = byteArrayOf(13, 10, 13, 10) // \r\n\r\n

        while (true) {
            val b = input.read()
            if (b == -1) break
            headerBytes.write(b)
            val bytes = headerBytes.toByteArray()
            if (endsWithDelimiter(bytes, delimiter)) {
                val headerText = bytes.toString(StandardCharsets.ISO_8859_1)
                contentLength = parseContentLength(headerText)
                return contentLength to ByteArray(0)
            }
            if (bytes.size > 16_384) break
        }

        // Fallback: try to parse what we got, keep no initial body.
        val headerText = headerBytes.toByteArray().toString(StandardCharsets.ISO_8859_1)
        return parseContentLength(headerText) to ByteArray(0)
    }

    private fun parseContentLength(headerText: String): Int {
        return headerText
            .lineSequence()
            .mapNotNull { line ->
                val parts = line.split(":", limit = 2)
                if (parts.size == 2 && parts[0].trim().equals("Content-Length", ignoreCase = true)) {
                    parts[1].trim().toIntOrNull()
                } else {
                    null
                }
            }
            .firstOrNull() ?: -1
    }

    private fun endsWithDelimiter(bytes: ByteArray, delimiter: ByteArray): Boolean {
        if (bytes.size < delimiter.size) return false
        val offset = bytes.size - delimiter.size
        for (i in delimiter.indices) {
            if (bytes[offset + i] != delimiter[i]) return false
        }
        return true
    }

    private fun readExact(input: BufferedInputStream, length: Int): ByteArray {
        val buffer = ByteArray(length)
        var offset = 0
        while (offset < length) {
            val read = input.read(buffer, offset, length - offset)
            if (read == -1) break
            offset += read
        }
        return if (offset == length) buffer else buffer.copyOf(offset)
    }
}
