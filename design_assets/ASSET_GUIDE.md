# JARVIS reference assets

## jarvis_hud_reference.png
User-provided visual reference for the Android UI.
Recreate its visual language in responsive Jetpack Compose:
- black / very dark navy background
- electric cyan and blue neon accents
- central circular JARVIS HUD / reactor motif
- top navigation labels: SYSTEM, ANALYSIS, CONTROL, COMMUNICATION, SETTINGS
- system-health panel, active tasks, weather, voice/status panel, globe visual,
  and quick commands
- thin glowing borders, technical typography, subtle animated rings and waveforms

Do not simply stretch the screenshot as the entire app screen. Build real responsive
Compose components so controls work and the layout adapts to portrait Android screens.
Do not invent live system metrics or weather: label unavailable data or connect a real source.

## jarvis_voice_reference.mp3
User-provided target voice sample (about 17.3 seconds).
Use it as a voice-style reference when configuring the selected speech provider.
This audio file is NOT itself a reusable text-to-speech voice model. Do not claim
voice cloning is implemented. If the chosen provider supports custom voice creation,
check its requirements and obtain any required rights / consent before uploading it.
Otherwise use the closest available licensed male voice and allow the user to change it.
