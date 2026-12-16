# JARVIS Android — Codex-ready starter

A native Android voice + text personal assistant with an Iron Man-inspired HUD interface.
This is a native Android assistant foundation. Microphone permission is requested only when
tap-to-talk is used. Local conversation history is persisted on-device. The AI backend is
intentionally disabled because backend credentials/deployment were not approved. It does not
pretend that cloud AI or unimplemented device actions are available.

## Stack
- Kotlin + Jetpack Compose + Material 3
- Android SpeechRecognizer for speech input
- Android TextToSpeech for spoken responses (device voice initially)
- OkHttp for HTTPS calls to your own backend
- DataStore for local preferences
- Android intents for user-approved app / settings actions

## Important security design
Do not place a private AI API key inside the Android app. APKs can be inspected.
The app is configured to call a small HTTPS backend (`JARVIS_BACKEND_URL`), and that
backend stores the provider API key in its environment. When you share your API provider,
model, and voice preference, configure the backend adapter and voice settings. Never paste
a real secret into source code, Git, screenshots, or a Codex prompt.

## Open in Android Studio
1. Open this folder as a project.
2. Let Gradle sync. Use JDK 17 and Android SDK 35.
3. Run on a physical Android phone or emulator. Microphone permission is requested at runtime.
4. AI chat remains disabled until you explicitly approve a backend deployment and configure its HTTPS URL in `AppConfig.kt`.
5. Do not place Groq credentials in the Android project. Keep them only in the backend environment.
6. If testing speech recognition, use a device with a speech recognition service installed and Hindi language data if needed.

## Current capabilities
- Chat screen with text input and conversation bubbles
- Voice input using Android speech recognition
- Spoken assistant responses using Android TTS
- Animated circular HUD / listening state
- Permission-aware action confirmation flow
- Example safe actions: open Android Settings and launch a URL after confirmation
- Persistent local chat history (last 200 messages) using Android DataStore
- Persistent client conversation identifier
- Explicit offline/local mode when no backend is configured

## Not yet enabled
- Groq AI responses / backend connection (intentionally disabled pending your approval)
- Server-side conversation memory and production backend hardening
- Wake word / always-listening microphone (intentionally omitted for battery and privacy)
- Screen reading, accessibility automation, sending messages, purchases, deleting files,
  or other sensitive actions
- Cloud memory and external integrations
These should be added only with explicit user controls, Android permission compliance,
and confirmation gates.

## Backend contract
`POST /v1/chat`
```json
{
  "message": "What can you do?",
  "conversation_id": "optional-client-id"
}
```
Response:
```json
{
  "reply": "I can help with ...",
  "conversation_id": "same-or-new-id"
}
```

`backend/` contains a FastAPI example with a placeholder OpenAI-compatible adapter.
Set `AI_API_KEY`, `AI_BASE_URL` (optional), and `AI_MODEL` in the backend environment.
The API key never goes into the Android app. The app currently has no backend URL configured, so sending a prompt does not make a network request; it shows a clear disabled-backend error while preserving the local transcript.

## Current implementation notes
- The supplied MP3 is stored as a voice-style reference only; Android TextToSpeech is used.
- Voice recognition stops when the activity goes to the background.
- No new Android device-control permissions beyond the approved microphone permission have been added.
- Local history can be cleared by clearing app data; a dedicated in-app clear-history control is not yet exposed.

## Codex task
Ask Codex to:
1. Import and run this Android project.
2. Resolve any SDK / Gradle version differences for the installed Android Studio.
3. Add persistent conversation history using Room or DataStore.
4. Implement a secure backend deployment and configure the API adapter after provider details
   are supplied.
5. Add the selected voice provider only after its API and licensing / usage terms are known.


## User-provided design and voice references
- `design_assets/jarvis_hud_reference.png`: recreate this HUD as responsive Compose UI.
- `design_assets/jarvis_voice_reference.mp3`: target voice sample for provider selection; it is not a TTS model.
- See `design_assets/ASSET_GUIDE.md` for implementation notes.
