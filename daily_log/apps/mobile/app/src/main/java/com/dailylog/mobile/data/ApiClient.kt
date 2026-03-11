package com.dailylog.mobile.data

import com.dailylog.mobile.BuildConfig
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import org.json.JSONException
import org.json.JSONObject

class ApiClient(
    private val baseUrl: String = BuildConfig.BACKEND_BASE_URL,
) {

    fun get(path: String, userId: String? = null): JSONObject {
        return request(method = "GET", path = path, userId = userId, payload = null)
    }

    fun post(path: String, userId: String? = null, payload: JSONObject? = null): JSONObject {
        return request(method = "POST", path = path, userId = userId, payload = payload)
    }

    fun delete(path: String, userId: String? = null): JSONObject {
        return request(method = "DELETE", path = path, userId = userId, payload = null)
    }

    private fun request(
        method: String,
        path: String,
        userId: String?,
        payload: JSONObject?,
    ): JSONObject {
        val url = URL("$baseUrl$path")
        val connection = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = method
            connectTimeout = 8_000
            readTimeout = 8_000
            doInput = true
            setRequestProperty("Content-Type", "application/json")
            setRequestProperty("Accept", "application/json")
            if (!userId.isNullOrBlank()) {
                setRequestProperty("x-user-id", userId)
            }
            if (payload != null) {
                doOutput = true
            }
        }

        try {
            if (payload != null) {
                OutputStreamWriter(connection.outputStream, Charsets.UTF_8).use { writer ->
                    writer.write(payload.toString())
                }
            }

            val responseCode = connection.responseCode
            val bodyText = readBody(connection, responseCode)
            val body = parseJsonOrEmpty(bodyText)

            if (responseCode !in 200..299) {
                throw ApiException(
                    statusCode = responseCode,
                    message = body.optString("error").ifBlank {
                        body.optString("message").ifBlank { "요청 처리 중 오류가 발생했습니다." }
                    },
                )
            }

            return body
        } finally {
            connection.disconnect()
        }
    }

    private fun readBody(connection: HttpURLConnection, responseCode: Int): String {
        val stream = if (responseCode in 200..299) {
            connection.inputStream
        } else {
            connection.errorStream
        } ?: return ""

        return stream.bufferedReader(Charsets.UTF_8).use { it.readText() }
    }

    private fun parseJsonOrEmpty(raw: String): JSONObject {
        if (raw.isBlank()) {
            return JSONObject()
        }
        return try {
            JSONObject(raw)
        } catch (_: JSONException) {
            JSONObject()
        }
    }
}

class ApiException(
    val statusCode: Int,
    override val message: String,
) : Exception(message)
