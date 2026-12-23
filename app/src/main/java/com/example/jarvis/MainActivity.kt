package com.example.jarvis

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.SpeechRecognizer
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.jarvis.ui.JarvisViewModel
import com.example.jarvis.voice.SpeechController
import com.example.jarvis.voice.SpeechSpeaker

private val Bg = Color(0xFF050B16)
private val Panel = Color(0xFF0B1B2B)
private val Cyan = Color(0xFF32D8FF)
private val Blue = Color(0xFF247BFF)
private val Muted = Color(0xFF8BA9C4)

class MainActivity : ComponentActivity() {
    private var speechRecognizer: SpeechRecognizer? = null
    private lateinit var speaker: SpeechSpeaker
    private var stopListening: (() -> Unit)? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        speaker = SpeechSpeaker(this)

        setContent {
            val vm: JarvisViewModel = viewModel(factory = JarvisViewModel.Factory(this))
            val state by vm.state.collectAsState()
            var input by remember { mutableStateOf("") }
            var listening by remember { mutableStateOf(false) }
            val speechController = remember { SpeechController(this) }

            val micPermission = rememberLauncherForActivityResult(
                ActivityResultContracts.RequestPermission()
            ) { granted ->
                if (granted) {
                    startListening(vm) { listening = it }
                    listening = true
                } else vm.addSystemMessage(
                    "Microphone permission was denied. You can still type."
                )
            }

            stopListening = {
                speechRecognizer?.cancel()
                listening = false
            }

            var showSettings by remember { mutableStateOf(false) }
            if (showSettings) SettingsDialog(
                url = state.serverUrl,
                token = state.token,
                onDismiss = { showSettings = false },
                onSave = { url, token -> vm.saveSettings(url, token); showSettings = false }
            )

            JarvisScreen(
                onSettings = { showSettings = true },
                messages = state.messages,
                busy = state.busy,
                ready = state.historyLoaded,
                error = state.error,
                input = input,
                onInputChange = { input = it },
                listening = listening,
                onSend = {
                    val outgoing = input
                    input = ""
                    vm.send(outgoing)
                },
                onMic = {
                    if (listening) {
                        speechRecognizer?.cancel()
                        listening = false
                    } else if (ContextCompat.checkSelfPermission(
                            this, Manifest.permission.RECORD_AUDIO
                        ) == PackageManager.PERMISSION_GRANTED) {
                        if (speechController.isAvailable()) {
                            startListening(vm) { listening = it }
                            listening = true
                        } else vm.addSystemMessage("Speech recognition is not available on this device.")
                    } else {
                        micPermission.launch(Manifest.permission.RECORD_AUDIO)
                    }
                }
            )

            LaunchedEffect(state.messages.size) {
                val latest = state.messages.lastOrNull()
                if (latest != null && !latest.fromUser) speaker.speak(latest.text)
            }
        }
    }

    private fun startListening(vm: JarvisViewModel, setListening: (Boolean) -> Unit = {}) {
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            vm.addSystemMessage("Speech recognition is unavailable.")
            return
        }
        speechRecognizer?.destroy()
        speechRecognizer = SpeechRecognizer.createSpeechRecognizer(this).also { recognizer ->
            recognizer.setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) { setListening(true) }
                override fun onBeginningOfSpeech() {}
                override fun onRmsChanged(rmsdB: Float) {}
                override fun onBufferReceived(buffer: ByteArray?) {}
                override fun onEndOfSpeech() { /* Keep the listening state until results or error arrive. */ }
                override fun onError(error: Int) {
                    setListening(false)
                    vm.addSystemMessage("Speech recognition failed (code $error). Please try again or type.")
                }
                override fun onResults(results: Bundle?) {
                    setListening(false)
                    val text = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        ?.firstOrNull()
                    if (!text.isNullOrBlank()) vm.send(text)
                }
                override fun onPartialResults(partialResults: Bundle?) {}
                override fun onEvent(eventType: Int, params: Bundle?) {}
            })
            runCatching { recognizer.startListening(SpeechController(this).createIntent()) }
                .onFailure { setListening(false); vm.addSystemMessage("Unable to start speech recognition: ${it.message ?: "unknown error"}") }
        }
    }

    override fun onStop() {
        stopListening?.invoke()
        speaker.stop()
        super.onStop()
    }

    override fun onDestroy() {
        speechRecognizer?.destroy()
        speaker.release()
        super.onDestroy()
    }
}

@Composable
private fun JarvisScreen(
    messages: List<com.example.jarvis.ui.ChatMessage>,
    busy: Boolean,
    ready: Boolean,
    error: String?,
    input: String,
    onInputChange: (String) -> Unit,
    listening: Boolean,
    onSend: () -> Unit,
    onSettings: () -> Unit,
    onMic: () -> Unit
) {
    MaterialTheme(colorScheme = darkColorScheme(
        background = Bg, surface = Panel, primary = Cyan, onBackground = Color.White
    )) {
        Column(
            Modifier.fillMaxSize().background(
                Brush.verticalGradient(listOf(Color(0xFF07182A), Bg))
            ).padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("J.A.R.V.I.S", color = Cyan, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                    Text("PERSONAL AI SYSTEM", color = Muted, fontSize = 10.sp, letterSpacing = 2.sp)
                }
                IconButton(onClick = onSettings, enabled = ready) {
                    Icon(Icons.Default.Settings, contentDescription = "Server settings", tint = Cyan)
                }
            }

            Spacer(Modifier.height(12.dp))
            HudCore(listening = listening, busy = busy)
            Spacer(Modifier.height(12.dp))

            Text("COMMUNICATION LOG", color = Cyan, fontSize = 11.sp, letterSpacing = 2.sp)
            Spacer(Modifier.height(8.dp))
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(messages, key = { it.id }) { message ->
                    ChatBubble(message.text, message.fromUser)
                }
                if (busy) item { Text("JARVIS is thinking…", color = Cyan, fontSize = 12.sp) }
                if (!error.isNullOrBlank()) item { Text(error, color = Color(0xFFFF9A9A), fontSize = 12.sp) }
            }

            Row(
                Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(18.dp)).padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BasicTextField(
                    value = input,
                    onValueChange = onInputChange,
                    modifier = Modifier.weight(1f).padding(10.dp),
                    textStyle = TextStyle(color = Color.White, fontSize = 15.sp),
                    cursorBrush = Brush.verticalGradient(listOf(Cyan, Blue)),
                    decorationBox = { inner ->
                        if (input.isEmpty()) Text("Ask JARVIS anything…", color = Muted)
                        inner()
                    }
                )
                IconButton(onClick = onMic, enabled = ready) {
                    Icon(if (listening) Icons.Default.Stop else Icons.Default.Mic,
                        contentDescription = "Voice input", tint = if (listening) Color.Red else Cyan)
                }
                IconButton(onClick = onSend, enabled = ready && input.isNotBlank() && !busy) {
                    Icon(Icons.Default.Send, contentDescription = "Send", tint = Cyan)
                }
            }
            Text(if (ready) "VOICE + TEXT" else "RESTORING LOCAL MEMORY…", color = Muted,
                fontSize = 9.sp, letterSpacing = 1.sp, modifier = Modifier.padding(top = 8.dp))
        }
    }
}

@Composable
private fun HudCore(listening: Boolean, busy: Boolean) {
    val transition = rememberInfiniteTransition(label = "hud")
    val rotation by transition.animateFloat(
        initialValue = 0f, targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(9000, easing = LinearEasing)),
        label = "rotation"
    )
    val pulse by transition.animateFloat(
        initialValue = 0.92f, targetValue = 1.06f,
        animationSpec = infiniteRepeatable(tween(1100), RepeatMode.Reverse),
        label = "pulse"
    )
    Box(
        Modifier.fillMaxWidth().height(170.dp),
        contentAlignment = Alignment.Center
    ) {
        androidx.compose.foundation.Canvas(Modifier.size((128 * pulse).dp)) {
            val stroke = 2.dp.toPx()
            drawCircle(Cyan.copy(alpha = 0.18f), style = androidx.compose.ui.graphics.drawscope.Stroke(stroke))
            drawArc(Cyan, rotation, 105f, false, style = androidx.compose.ui.graphics.drawscope.Stroke(stroke * 2))
            drawArc(Blue, -rotation * 0.7f, 70f, false, style = androidx.compose.ui.graphics.drawscope.Stroke(stroke))
            drawCircle(Cyan.copy(alpha = 0.08f), radius = size.minDimension * 0.34f)
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("J", color = Color.White, fontSize = 42.sp, fontWeight = FontWeight.Light)
            Text(
                when { listening -> "LISTENING"; busy -> "PROCESSING"; else -> "STANDBY" },
                color = Cyan, fontSize = 10.sp, letterSpacing = 2.sp
            )
        }
    }
}

@Composable
private fun ChatBubble(text: String, fromUser: Boolean) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = if (fromUser) Arrangement.End else Arrangement.Start
    ) {
        Column(
            Modifier.widthIn(max = 310.dp)
                .background(if (fromUser) Color(0xFF12345A) else Panel, RoundedCornerShape(14.dp))
                .padding(12.dp)
        ) {
            Text(if (fromUser) "YOU" else "JARVIS",
                color = if (fromUser) Color(0xFF8DC5FF) else Cyan,
                fontSize = 9.sp, letterSpacing = 1.5.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Text(text, color = Color.White, fontSize = 14.sp)
        }
    }
}

@Composable
private fun SettingsDialog(
    url: String,
    token: String,
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit
) {
    var newUrl by remember { mutableStateOf(url) }
    var newToken by remember { mutableStateOf(token) }
    MaterialTheme(colorScheme = darkColorScheme(surface = Panel, primary = Cyan)) {
        AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text("Server settings") },
            text = {
                Column {
                    OutlinedTextField(newUrl, { newUrl = it }, label = { Text("Server address (https://…)") }, singleLine = true)
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(newToken, { newToken = it }, label = { Text("Password") }, singleLine = true,
                        visualTransformation = PasswordVisualTransformation())
                }
            },
            confirmButton = { TextButton(onClick = { onSave(newUrl, newToken) }) { Text("Save") } },
            dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
        )
    }
}
