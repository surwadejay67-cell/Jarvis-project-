package com.example.jarvis.data

import com.example.jarvis.ui.ChatMessage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.TimeUnit

data class ChatReply(val reply: String, val conversationId: String?)

class ChatRepository {
    private val client = OkHttpClient.Builder()
        .connectTimeout(AppConfig.CONNECT_TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .readTimeout(AppConfig.READ_TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .writeTimeout(AppConfig.WRITE_TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .build()

    suspend fun send(
        message: String,
        conversationId: String?,
        history: List<ChatMessage>,
        serverUrl: String,
        token: String
    ): ChatReply =
        withContext(Dispatchers.IO) {
            require(message.isNotBlank()) { "Message cannot be empty." }
            val baseUrl = serverUrl.trim().trimEnd('/')
            if (baseUrl.isBlank()) {
                throw IllegalStateException("Tap the settings icon and enter your server address and password.")
            }
            val parsed = baseUrl.toHttpUrlOrNull()
                ?: throw IllegalStateException("The configured JARVIS backend URL is invalid.")
            if (parsed.scheme != "https" && parsed.host != "10.0.2.2" && parsed.host != "localhost") {
                throw IllegalStateException("Use HTTPS for a deployed JARVIS backend.")
            }

            val payload = JSONObject().put("message", message)
            if (!conversationId.isNullOrBlank()) payload.put("conversation_id", conversationId)
            val turns = JSONArray()
            history.filter { !it.local }.takeLast(AppConfig.MAX_HISTORY).forEach {
                turns.put(JSONObject()
                    .put("role", if (it.fromUser) "user" else "assistant")
                    .put("content", it.text.take(12000)))
            }
            payload.put("history", turns)
            val body = payload.toString().toRequestBody("application/json; charset=utf-8".toMediaType())
            val request = Request.Builder()
                .url(baseUrl + AppConfig.CHAT_PATH)
                .post(body)
                .header("Accept", "application/json")
                .header("Authorization", "Bearer ${token.trim()}")
                .build()

            try {
                client.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) {
                        val safeMessage = when (response.code) {
                            401, 403 -> "Wrong password. Check it in settings."
                            429 -> "JARVIS is receiving too many requests. Please wait and retry."
                            in 500..599 -> "The JARVIS backend or AI provider is temporarily unavailable."
                            else -> "JARVIS backend request failed (HTTP ${response.code})."
                        }
                        throw IOException(safeMessage)
                    }
                    val json = JSONObject(response.body?.string().orEmpty())
                    val reply = json.optString("reply").trim()
                    if (reply.isBlank()) throw IOException("The JARVIS backend returned an empty reply.")
                    ChatReply(reply, json.optString("conversation_id").takeIf { it.isNotBlank() })
                }
            } catch (e: IOException) {
                throw IOException(e.message?.takeIf { it.isNotBlank() } ?: "Unable to reach the JARVIS backend. Check your connection.", e)
            }
        }
}
