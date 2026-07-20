package com.example.networkmcq.network

import java.io.OutputStreamWriter
import java.net.InetSocketAddress
import java.net.Socket
import java.net.SocketTimeoutException
import org.json.JSONArray
import org.json.JSONObject

object SocketClient {
    private const val HOST = "10.0.2.2"
    private const val PORT = 5000
    private const val TIMEOUT_MS = 4000

    sealed class SocketResult {
        data class Success(val payload: Map<String, Any>) : SocketResult()
        data class Error(val message: String) : SocketResult()
    }

    fun request(payload: Map<String, Any>): SocketResult {
        return try {
            Socket().use { socket ->
                socket.connect(InetSocketAddress(HOST, PORT), TIMEOUT_MS)
                socket.soTimeout = TIMEOUT_MS

                val writer = OutputStreamWriter(socket.getOutputStream(), "UTF-8")
                writer.write(JSONObject(payload).toString() + "\n")
                writer.flush()

                val response = socket.getInputStream().bufferedReader(Charsets.UTF_8).readLine()
                if (response.isNullOrBlank()) {
                    return SocketResult.Error("Empty response from server")
                }

                val json = JSONObject(response)
                val status = json.optString("status")
                if (status == "error") {
                    return SocketResult.Error(json.optString("message", "Server returned an error"))
                }

                SocketResult.Success(json.toMap())
            }
        } catch (exception: SocketTimeoutException) {
            SocketResult.Error("Server is not responding. Start the backend server on port 5000.")
        } catch (exception: Exception) {
            SocketResult.Error(exception.message ?: "Socket request failed")
        }
    }

    private fun JSONObject.toMap(): Map<String, Any> {
        val map = mutableMapOf<String, Any>()
        val iterator = keys()
        while (iterator.hasNext()) {
            val key = iterator.next()
            val value = this[key]
            map[key] = when (value) {
                is JSONObject -> value.toMap()
                is JSONArray -> value.toList()
                else -> value
            }
        }
        return map
    }

    private fun JSONArray.toList(): List<Any> {
        val list = mutableListOf<Any>()
        for (index in 0 until length()) {
            val value = this[index]
            list += when (value) {
                is JSONObject -> value.toMap()
                is JSONArray -> value.toList()
                else -> value
            }
        }
        return list
    }
}
