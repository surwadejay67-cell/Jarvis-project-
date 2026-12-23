package com.example.jarvis.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.jarvis.ui.ChatMessage
import kotlinx.coroutines.flow.first
import org.json.JSONArray
import org.json.JSONObject

private val Context.jarvisDataStore by preferencesDataStore(name = "jarvis_private_data")

/** Local-only conversation history. No messages leave the device unless a backend is configured. */
class ChatHistoryStore(private val context: Context) {
    private val historyKey = stringPreferencesKey("chat_history_v1")
    private val conversationKey = stringPreferencesKey("conversation_id_v1")

    private val urlKey = stringPreferencesKey("server_url")
    private val tokenKey = stringPreferencesKey("server_token")

    suspend fun loadMessages(): List<ChatMessage> {
        val raw = context.jarvisDataStore.data.first()[historyKey] ?: return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            (0 until array.length()).mapNotNull { index ->
                val item = array.optJSONObject(index) ?: return@mapNotNull null
                val text = item.optString("text")
                if (text.isBlank()) null else ChatMessage(
                    id = item.optLong("id", System.nanoTime() + index),
                    text = text,
                    fromUser = item.optBoolean("from_user"),
                    local = item.optBoolean("local")
                )
            }
        }.getOrDefault(emptyList())
    }

    suspend fun saveMessages(messages: List<ChatMessage>) {
        val bounded = messages.takeLast(200)
        val array = JSONArray()
        bounded.forEach { message ->
            array.put(JSONObject()
                .put("id", message.id)
                .put("text", message.text)
                .put("from_user", message.fromUser)
                .put("local", message.local))
        }
        context.jarvisDataStore.edit { it[historyKey] = array.toString() }
    }

    suspend fun loadConversationId(): String? = context.jarvisDataStore.data.first()[conversationKey]

    suspend fun saveConversationId(id: String?) {
        context.jarvisDataStore.edit {
            if (id.isNullOrBlank()) it.remove(conversationKey) else it[conversationKey] = id
        }
    }

    suspend fun loadSettings(): Pair<String, String> {
        val prefs = context.jarvisDataStore.data.first()
        return (prefs[urlKey] ?: "") to (prefs[tokenKey] ?: "")
    }

    suspend fun saveSettings(url: String, token: String) {
        context.jarvisDataStore.edit { it[urlKey] = url; it[tokenKey] = token }
    }

    suspend fun clear() {
        context.jarvisDataStore.edit { it.clear() }
    }
}
