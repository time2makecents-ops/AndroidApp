package com.time2makecents.jrvoicetest.data

import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.nio.charset.StandardCharsets
import kotlin.coroutines.cancellation.CancellationException

data class HealthInfo(
    val serviceRunning: Boolean,
    val modelLoaded: Boolean,
    val computeDevice: String,
    val modelIdentifier: String,
)

data class VoiceCatalog(
    val voices: Map<String, List<String>>,
)

data class SpeakRequest(
    val text: String,
    val voice: String,
    val style: String,
    val language: String,
)

class TtsApiClient(
    baseUrl: String,
) {
    private val baseUrl = normalizeBaseUrl(baseUrl)

    fun health(): HealthInfo = performJsonGet("health").let { json ->
        HealthInfo(
            serviceRunning = json.optBoolean("service_running", false),
            modelLoaded = json.optBoolean("model_loaded", false),
            computeDevice = json.optString("compute_device", "unknown"),
            modelIdentifier = json.optString("model_identifier", "unknown"),
        )
    }

    fun voices(): VoiceCatalog = performJsonGet("voices").let { json ->
        val parsed = buildMap<String, List<String>> {
            val voicesObject = json.optJSONObject("voices") ?: JSONObject()
            val keys = voicesObject.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                val styles = voicesObject.optJSONArray(key)
                put(
                    key,
                    buildList {
                        if (styles != null) {
                            for (index in 0 until styles.length()) {
                                add(styles.optString(index))
                            }
                        }
                    },
                )
            }
        }
        VoiceCatalog(parsed)
    }

    fun speak(request: SpeakRequest): ByteArray {
        val connection = openConnection("speak", "POST")
        try {
            connection.setRequestProperty("Content-Type", "application/json; charset=utf-8")
            connection.setRequestProperty("Accept", "audio/wav")
            connection.doOutput = true
            val body = JSONObject()
                .put("text", request.text)
                .put("voice", request.voice)
                .put("style", request.style)
                .put("language", request.language)
                .toString()
            connection.outputStream.use { stream ->
                stream.write(body.toByteArray(StandardCharsets.UTF_8))
            }

            val status = connection.responseCode
            val contentType = connection.contentType.orEmpty()
            val responseBytes = readBytes(connection)
            if (status != HttpURLConnection.HTTP_OK) {
                val message = responseBytes.toString(StandardCharsets.UTF_8)
                throw IOException(message.ifBlank { "HTTP $status" })
            }
            if (!contentType.startsWith("audio/wav")) {
                throw IOException("Unexpected response type: $contentType")
            }
            return responseBytes
        } finally {
            connection.disconnect()
        }
    }

    private fun performJsonGet(path: String): JSONObject {
        val connection = openConnection(path, "GET")
        try {
            val status = connection.responseCode
            val responseBytes = readBytes(connection)
            if (status != HttpURLConnection.HTTP_OK) {
                throw IOException(responseBytes.toString(StandardCharsets.UTF_8).ifBlank { "HTTP $status" })
            }
            return JSONObject(responseBytes.toString(StandardCharsets.UTF_8))
        } finally {
            connection.disconnect()
        }
    }

    private fun openConnection(path: String, method: String): HttpURLConnection {
        val connection = URL(baseUrl + path).openConnection() as HttpURLConnection
        connection.requestMethod = method
        connection.connectTimeout = 15_000
        connection.readTimeout = 60_000
        connection.useCaches = false
        connection.doInput = true
        return connection
    }

    private fun readBytes(connection: HttpURLConnection): ByteArray {
        val stream = try {
            connection.inputStream
        } catch (_: IOException) {
            connection.errorStream
        } ?: return ByteArray(0)
        return stream.use { input ->
            val buffer = ByteArrayOutputStream()
            input.copyTo(buffer)
            buffer.toByteArray()
        }
    }

    private fun normalizeBaseUrl(baseUrl: String): String {
        val trimmed = baseUrl.trim()
        if (trimmed.isEmpty()) {
            throw IllegalArgumentException("Base URL cannot be empty")
        }
        return if (trimmed.endsWith('/')) trimmed else "$trimmed/"
    }
}
