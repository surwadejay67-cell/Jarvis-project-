# JARVIS implementation status

## User-approved scope
- Microphone: approved for runtime tap-to-talk only.
- Groq backend: not approved; no credentials configured and no outbound AI request is made.
- Additional Android permissions/device controls: ask before adding any.

## Implemented in this revision
- Preserved the Kotlin/Jetpack Compose JARVIS HUD.
- Runtime microphone permission request remains tap-initiated.
- Speech recognition is stopped when the app backgrounds.
- Android TextToSpeech remains the speech output; Hindi/Indian-English locale switching is retained.
- Persistent on-device conversation transcript (bounded to 200 messages) and conversation ID via DataStore.
- Explicit local-only / AI-backend-disabled UI status.
- More defensive backend URL validation, timeout handling, and non-secret error messages.
- Manifest declares microphone as optional and adds speech-recognition service visibility.
- No new Android permissions or unapproved device-control features were added.
- The supplied MP3 is retained as a voice reference, not represented as a trained voice model.

## Not enabled
- Groq cloud responses and backend deployment (awaiting user approval).
- A custom voice model/provider (the MP3 alone is not a TTS model).
- Device controls requiring additional permissions.
- Production backend authentication, rate limiting, and server-side durable conversation storage.

## Validation performed
- Python backend syntax compilation: PASS.
- AndroidManifest XML parse: PASS.
- Scan for hardcoded provider API key patterns: PASS.
- Android Gradle compilation and unit tests: NOT RUN. This environment has no Gradle executable,
  Gradle wrapper, Android SDK, or Android build tools installed. The project targets SDK 35 and
  Java 17; open it in Android Studio with JDK 17 and allow Gradle sync before device testing.
