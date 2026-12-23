import os
import secrets
import uuid
from typing import Literal
import httpx
from fastapi import FastAPI, Header, HTTPException
from pydantic import BaseModel, Field

app = FastAPI(title="JARVIS API", version="0.1.0")

class Turn(BaseModel):
    role: Literal["user", "assistant"]
    content: str = Field(min_length=1, max_length=12000)

class ChatRequest(BaseModel):
    message: str = Field(min_length=1, max_length=12000)
    conversation_id: str | None = None
    history: list[Turn] = Field(default_factory=list, max_length=20)

class ChatResponse(BaseModel):
    reply: str
    conversation_id: str

@app.get("/health")
async def health():
    return {"status": "ok"}

@app.post("/v1/chat", response_model=ChatResponse)
async def chat(body: ChatRequest, authorization: str = Header(default="")):
    client_token = os.getenv("JARVIS_CLIENT_TOKEN")
    if not client_token:
        raise HTTPException(503, "Backend password is not configured.")
    if not secrets.compare_digest(authorization.encode(), f"Bearer {client_token}".encode()):
        raise HTTPException(401, "Wrong password.")
    api_key = os.getenv("AI_API_KEY")
    model = os.getenv("AI_MODEL")
    base_url = os.getenv("AI_BASE_URL", "https://api.groq.com/openai/v1").rstrip("/")
    if not api_key or not model:
        raise HTTPException(503, "Backend AI provider is not configured.")

    system_prompt = (
        "You are JARVIS, a capable, calm personal assistant. "
        "Reply in the same language as the user: English or Hindi. "
        "If the user mixes English and Hindi, respond naturally in the same mix. "
        "Use clear, conversational Hindi when appropriate. "
        "Be accurate, concise when appropriate, and transparent about limitations. "
        "Never claim to have performed a device action unless a trusted action tool "
        "actually reports success. Ask for explicit confirmation before sensitive actions."
    )

    payload = {
        "model": model,
        "messages": [
            {"role": "system", "content": system_prompt},
            *[turn.model_dump() for turn in body.history],
            {"role": "user", "content": body.message}
        ],
        "temperature": 0.7
    }

    try:
        async with httpx.AsyncClient(timeout=60) as client:
            response = await client.post(
                f"{base_url}/chat/completions",
                headers={"Authorization": f"Bearer {api_key}"},
                json=payload
            )
            response.raise_for_status()
            data = response.json()
            reply = data["choices"][0]["message"]["content"]
            if not isinstance(reply, str) or not reply.strip():
                raise ValueError("Provider returned an empty response")
    except httpx.HTTPStatusError as exc:
        raise HTTPException(502, f"AI provider returned HTTP {exc.response.status_code}")
    except Exception:
        raise HTTPException(502, "Unable to get a response from the AI provider.")

    return ChatResponse(
        reply=reply,
        conversation_id=body.conversation_id or str(uuid.uuid4())
    )
