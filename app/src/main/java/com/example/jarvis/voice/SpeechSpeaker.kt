package com.example.jarvis.voice

import android.content.Context
import android.speech.tts.TextToSpeech
import java.util.Locale

class SpeechSpeaker(context: Context) : TextToSpeech.OnInitListener {
    private var engine: TextToSpeech? = TextToSpeech(context.applicationContext, this)
    private var ready = false

    override fun onInit(status: Int) {
        ready = status == TextToSpeech.SUCCESS
        if (ready) {
            // Prefer Indian English as the default; switch to Hindi per response below.
            val englishIndia = Locale("en", "IN")
            if ((engine?.isLanguageAvailable(englishIndia) ?: TextToSpeech.LANG_NOT_SUPPORTED)
                >= TextToSpeech.LANG_AVAILABLE) {
                engine?.language = englishIndia
            } else {
                engine?.language = Locale.US
            }
        }
    }

    fun speak(text: String) {
        if (!ready || text.isBlank()) return

        // Basic script detection: Devanagari text -> Hindi; otherwise Indian English.
        val containsHindi = text.any { it.code in 0x0900..0x097F }
        val target = if (containsHindi) Locale("hi", "IN") else Locale("en", "IN")
        val availability = engine?.isLanguageAvailable(target) ?: TextToSpeech.LANG_NOT_SUPPORTED

        if (availability >= TextToSpeech.LANG_AVAILABLE) {
            engine?.language = target
        } else {
            // Fall back gracefully to the Android engine's default language.
            engine?.language = Locale.getDefault()
        }

        engine?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "jarvis_reply")
    }

    fun stop() { engine?.stop() }

    fun release() {
        engine?.stop()
        engine?.shutdown()
        engine = null
    }
}
