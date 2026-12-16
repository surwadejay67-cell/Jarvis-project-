# Groq + English/Hindi integration

## Groq
- Provider: Groq
- OpenAI-compatible base URL: `https://api.groq.com/openai/v1`
- Chat endpoint used by backend: `/chat/completions`
- Set `AI_API_KEY` to a newly generated Groq key in the backend environment only.
- Set `AI_MODEL` to a model ID currently available in your Groq account.
- Do not send the secret key in chat, commit it, or put it in Android code.

## Android bilingual voice
- Text-to-speech uses the Android system engine.
- The included `SpeechSpeaker` switches to Hindi (`hi-IN`) when the response contains
  Devanagari characters, otherwise Indian English (`en-IN`).
- This depends on the phone's installed TTS engine and downloaded language data.
- Speech recognition uses `en-IN` as its default and asks for English/Hindi preference.
  Actual bilingual recognition support depends on the phone's recognition service.
- If Hindi recognition does not work, install Hindi speech language support in the phone's
  speech services settings or add an explicit language selector and restart recognition.

## Local backend URL
- Android emulator: `http://10.0.2.2:8000`
- Physical Android device: `http://YOUR_COMPUTER_LAN_IP:8000` on same Wi-Fi
- Production: HTTPS URL only

## Next security work before internet deployment
Add bearer-token validation using `JARVIS_CLIENT_TOKEN`, rate limiting, request quotas,
CORS restrictions if a browser client is added, and secret management. The included
starter is not production-hardened.
