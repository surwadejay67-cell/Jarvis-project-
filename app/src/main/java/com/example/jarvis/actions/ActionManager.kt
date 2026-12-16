package com.example.jarvis.actions

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings

sealed class JarvisAction(val title: String, val description: String) {
    data object OpenSettings : JarvisAction(
        "Open Android Settings", "Launches the Android system settings screen."
    )
    data class OpenWebsite(val url: String) : JarvisAction(
        "Open website", "Opens $url in your browser."
    )
}

class ActionManager(private val context: Context) {
    fun execute(action: JarvisAction) {
        when (action) {
            JarvisAction.OpenSettings -> {
                context.startActivity(Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            }
            is JarvisAction.OpenWebsite -> {
                val uri = Uri.parse(action.url)
                require(uri.scheme == "https" || uri.scheme == "http") { "Only HTTP(S) links are allowed." }
                context.startActivity(Intent(Intent.ACTION_VIEW, uri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            }
        }
    }
}
