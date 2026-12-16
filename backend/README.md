# JARVIS API backend — Groq configuration

Groq exposes an OpenAI-compatible Chat Completions endpoint.

## Setup
```bash
python -m venv .venv
# Windows: .venv\\Scripts\\activate
# macOS/Linux: source .venv/bin/activate
pip install -r requirements.txt
```

Create `.env` from `.env.example`, then set:
```env
AI_API_KEY=YOUR_NEW_GROQ_API_KEY
AI_BASE_URL=https://api.groq.com/openai/v1
AI_MODEL=YOUR_CHOSEN_GROQ_MODEL
```
Use a currently available model ID from the Groq console / model documentation.
Do not guess a model name; availability and model IDs can change.

Run locally:
```bash
uvicorn main:app --host 0.0.0.0 --port 8000
```

For Android emulator testing, backend URL from the emulator is typically
`http://10.0.2.2:8000`. For a physical phone, use your computer's LAN IP while
both devices are on the same network. For production, deploy behind HTTPS.

**Security:** The sample backend is a development scaffold. Before public deployment,
add client authentication, rate limiting, request limits, CORS policy, redacted logs,
and proper secret management. Never put the Groq key in the Android APK.
