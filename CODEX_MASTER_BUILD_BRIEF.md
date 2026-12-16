# CODEX MASTER BUILD BRIEF — JARVIS ANDROID

You are working in this repository. Treat `design_assets/jarvis_hud_reference.png` as the visual
source of truth and `design_assets/jarvis_voice_reference.mp3` as a voice-style reference.

## Product
Build a native Android personal assistant named JARVIS for Android phones.
Communication is voice + text. The UI should strongly resemble the supplied Stark Industries HUD:
black/navy background, cyan/blue neon, top navigation, central circular reactor, system status,
active tasks, weather panel, voice waveform, globe motif, quick commands. Adapt the layout for
portrait screens; do not place the landscape screenshot as a background image.

## Non-negotiable engineering rules
1. Never put a private AI API key in Android code, resources, assets, Gradle config, or the APK.
2. The user pasted a key into chat. Treat it as compromised and do not reuse it. The user must
   revoke it and create a replacement in their provider dashboard.
3. The replacement key belongs only in the backend environment (`AI_API_KEY`).
4. The provider, API base URL, model ID, and voice vendor have not yet been identified.
   Keep provider adapters configurable; do not invent these values.
5. Do not claim the MP3 is a voice model. It is a reference sample. If a voice vendor offers
   custom voice creation, check consent, rights, verification and vendor requirements first.
6. No always-on microphone. Use tap-to-talk by default, show clear listening state, and stop
   listening when the app is backgrounded.
7. Every device action must be allowlisted, previewed and explicitly confirmed before execution.
   Do not execute arbitrary AI-generated shell commands, accessibility actions, or code.
8. Ask for Android runtime permissions only at the moment a feature needs them.
9. Never fake live weather, battery, CPU, RAM or storage readings. Use real Android APIs where
   available and show “Unavailable” where Android does not expose a metric.
10. Add tests for command parsing, API failures, and confirmation gating.

## Required screens
- SYSTEM: central animated JARVIS reactor, system status, voice status, active tasks, quick actions.
- ANALYSIS: chat transcript and assistant response.
- CONTROL: allowlisted actions with a confirmation dialog.
- COMMUNICATION: voice settings, speech locale, speech rate, microphone state.
- SETTINGS: backend endpoint, privacy, permissions, clear local data.

## Voice
- Speech-to-text: Android SpeechRecognizer with runtime RECORD_AUDIO permission.
- Speech output: Android TextToSpeech initially. Build an interface `SpeechOutput` so a provider
  voice can replace it after provider selection.
- Voice sample reference is in `design_assets/jarvis_voice_reference.mp3`.
- Provide a settings control to choose system TTS voice when available, and speech rate.
- Do not bundle copyrighted voice assets or imitate a real person's voice without authorization.

## AI backend
- FastAPI HTTPS backend, provider-compatible chat adapter.
- Environment: `AI_API_KEY`, `AI_BASE_URL`, `AI_MODEL`.
- Request and response schema must match Android `ChatRepository`.
- Maintain conversation context server-side by `conversation_id` with bounded history.
- Add authentication token between Android client and backend, rate limiting, CORS policy,
  request limits, redacted logs, health endpoint and clear errors before public deployment.
- Local development may use emulator host mapping, but production must use HTTPS.
- If API provider is not OpenAI-compatible, implement a dedicated adapter after the user identifies it.

## Actions
Implement a local allowlist only:
- open Android Settings
- open a validated HTTP(S) URL after user confirmation
- optionally open an installed app by package resolved from Android package manager, after confirmation
Never allow sending messages, deleting files, purchases, payments, installing APKs, changing security
settings, or reading private content without a separately designed permission and confirmation flow.
For sensitive actions, require a second confirmation and explain consequences.

## Delivery
- Make the project compile with the installed stable Android Studio / SDK; use JDK 17.
- Add unit tests and a README with exact run instructions.
- Do not leave inert buttons. Every visible button must work or be visibly disabled with an explanation.
- Before finishing, run Gradle tests/build where the environment allows and report exact results.
- Do not claim a build was tested if it was not.


## Confirmed user configuration
- AI provider: Groq (OpenAI-compatible API).
- Voice: Android system TextToSpeech, not custom voice cloning.
- Languages: English and Hindi. Reply in user's language; TTS selects hi-IN for Devanagari and en-IN otherwise.
- Use `GROQ_AND_BILINGUAL_SETUP.md` for exact integration details.
