"""JARVIS server for Termux. Standard library only. Listens on this phone only."""
import getpass
import json
import os
import secrets
import urllib.error
import urllib.request
import uuid
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer

CONFIG = os.path.expanduser("~/.jarvis.json")
BASE_URL = os.getenv("AI_BASE_URL", "https://api.groq.com/openai/v1").rstrip("/")
PROMPT = (
    "You are JARVIS, a capable, calm personal assistant. Reply in the user's language: "
    "English, Hindi, or the same mix. Be accurate and concise. "
    "Never claim to have performed a device action."
)


def load_config():
    if os.path.exists(CONFIG):
        with open(CONFIG) as f:
            return json.load(f)
    config = {
        "key": getpass.getpass("Groq API key (hidden while you paste): ").strip(),
        "model": input("Groq model ID: ").strip(),
        "password": input("Make up an app password: ").strip(),
    }
    if not all(config.values()):
        raise SystemExit("All three are needed. Run again.")
    with os.fdopen(os.open(CONFIG, os.O_WRONLY | os.O_CREAT, 0o600), "w") as f:
        json.dump(config, f)
    return config


def ask_ai(config, history, message):
    turns = [
        {"role": t["role"], "content": str(t["content"])[:12000]}
        for t in history[-20:]
        if t.get("role") in ("user", "assistant")
    ]
    payload = {
        "model": config["model"],
        "messages": [{"role": "system", "content": PROMPT}, *turns,
                     {"role": "user", "content": message}],
    }
    request = urllib.request.Request(
        BASE_URL + "/chat/completions",
        data=json.dumps(payload).encode(),
        headers={"Authorization": "Bearer " + config["key"],
                 "Content-Type": "application/json",
                 "User-Agent": "jarvis-termux/1.0"},
    )
    with urllib.request.urlopen(request, timeout=55) as response:
        return json.load(response)["choices"][0]["message"]["content"]


class Handler(BaseHTTPRequestHandler):
    def send(self, code, data):
        body = json.dumps(data).encode()
        self.send_response(code)
        self.send_header("Content-Type", "application/json")
        self.send_header("Content-Length", str(len(body)))
        self.end_headers()
        self.wfile.write(body)

    def do_POST(self):
        if self.path != "/v1/chat":
            return self.send(404, {"detail": "Not found"})
        expected = ("Bearer " + self.server.config["password"]).encode()
        if not secrets.compare_digest(self.headers.get("Authorization", "").encode("latin-1"), expected):
            return self.send(401, {"detail": "Wrong password"})
        try:
            size = int(self.headers.get("Content-Length", 0))
            if not 0 < size <= 1_000_000:
                raise ValueError
            body = json.loads(self.rfile.read(size))
            message = body["message"]
            reply = ask_ai(self.server.config, body.get("history", []), message)
        except urllib.error.HTTPError as error:
            detail = error.read().decode(errors="replace")[:300]
            print("Groq error", error.code, detail)
            return self.send(502, {"detail": "AI provider error"})
        except Exception as error:
            print("Error:", type(error).__name__, error)
            return self.send(502, {"detail": "Request failed"})
        self.send(200, {"reply": reply,
                        "conversation_id": body.get("conversation_id") or str(uuid.uuid4())})


if __name__ == "__main__":
    server = ThreadingHTTPServer(("127.0.0.1", 8000), Handler)
    server.config = load_config()
    print("JARVIS is running. In the app use http://localhost:8000")
    server.serve_forever()
