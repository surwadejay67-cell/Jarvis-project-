package com.example.jarvis.data

object AppConfig {
    // Intentionally empty until the user approves/configures a backend deployment.
    // Never put a Groq/provider API key in this Android project.
    const val BACKEND_BASE_URL = "http://127.0.0.1:8000"
    const val CHAT_PATH = "/v1/chat"
    const val CONNECT_TIMEOUT_SECONDS = 15L
    const val READ_TIMEOUT_SECONDS = 60L
    const val WRITE_TIMEOUT_SECONDS = 30L
}
