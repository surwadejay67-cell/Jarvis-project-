package com.example.jarvis.data

object AppConfig {
    // Server address and password are typed into the app's settings screen.
    // Never put a Groq/provider API key in this Android project.
    const val CHAT_PATH = "/v1/chat"
    const val MAX_HISTORY = 20
    const val CONNECT_TIMEOUT_SECONDS = 60L // free hosts can be slow to wake
    const val READ_TIMEOUT_SECONDS = 60L
    const val WRITE_TIMEOUT_SECONDS = 30L
}
