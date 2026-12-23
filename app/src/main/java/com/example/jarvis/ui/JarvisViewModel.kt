package com.example.jarvis.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.jarvis.data.ChatHistoryStore
import com.example.jarvis.data.ChatRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID

 data class JarvisUiState(
    val messages: List<ChatMessage> = listOf(ChatMessage(text = "Systems online. How may I assist you?", fromUser = false, local = true)),
    val busy: Boolean = false,
    val error: String? = null,
    val conversationId: String? = null,
    val historyLoaded: Boolean = false,
    val serverUrl: String = "",
    val token: String = ""
)

class JarvisViewModel(
    private val repository: ChatRepository = ChatRepository(),
    private val history: ChatHistoryStore
) : ViewModel() {
    private val _state = MutableStateFlow(JarvisUiState())
    val state: StateFlow<JarvisUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            val saved = history.loadMessages()
            val id = history.loadConversationId()
            val (url, token) = history.loadSettings()
            _state.value = _state.value.copy(
                serverUrl = url,
                token = token,
                messages = if (saved.isEmpty()) _state.value.messages else saved,
                conversationId = id,
                historyLoaded = true
            )
        }
    }

    fun send(text: String) {
        val clean = text.trim()
        if (clean.isEmpty() || _state.value.busy || !_state.value.historyLoaded) return
        val earlier = _state.value.messages
        val messages = earlier + ChatMessage(text = clean, fromUser = true)
        _state.value = _state.value.copy(messages = messages, busy = true, error = null)
        persist(messages, _state.value.conversationId)

        viewModelScope.launch {
            try {
                val currentId = _state.value.conversationId ?: UUID.randomUUID().toString()
                val result = repository.send(
                    clean, currentId, earlier, _state.value.serverUrl, _state.value.token
                )
                val updated = _state.value.messages + ChatMessage(text = result.reply, fromUser = false)
                _state.value = _state.value.copy(
                    messages = updated,
                    busy = false,
                    conversationId = result.conversationId ?: currentId,
                    error = null
                )
                persist(updated, _state.value.conversationId)
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    busy = false,
                    error = e.message ?: "Unable to reach JARVIS backend."
                )
            }
        }
    }

    fun addSystemMessage(text: String) {
        val updated = _state.value.messages + ChatMessage(text = text, fromUser = false, local = true)
        _state.value = _state.value.copy(messages = updated)
        persist(updated, _state.value.conversationId)
    }

    fun saveSettings(url: String, token: String) {
        _state.value = _state.value.copy(serverUrl = url.trim(), token = token.trim(), error = null)
        viewModelScope.launch { history.saveSettings(url.trim(), token.trim()) }
    }

    fun clearLocalHistory() {
        viewModelScope.launch {
            history.clear()
            _state.value = JarvisUiState(
                historyLoaded = true, serverUrl = _state.value.serverUrl, token = _state.value.token
            )
        }
    }

    private fun persist(messages: List<ChatMessage>, conversationId: String?) {
        viewModelScope.launch {
            history.saveMessages(messages)
            history.saveConversationId(conversationId)
        }
    }

    class Factory(context: Context) : ViewModelProvider.Factory {
        private val appContext = context.applicationContext
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(JarvisViewModel::class.java)) {
                return JarvisViewModel(history = ChatHistoryStore(appContext)) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
