package com.example.jarvis.ui

data class ChatMessage(
    val id: Long = System.nanoTime(),
    val text: String,
    val fromUser: Boolean,
    val local: Boolean = false // app notices, never sent to the AI
)
