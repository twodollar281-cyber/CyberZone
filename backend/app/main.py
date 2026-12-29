import os
from typing import Literal

import httpx
from fastapi import FastAPI, HTTPException
from pydantic import BaseModel, Field

app = FastAPI(title="CyberZone AI API", version="0.2.0")

SYSTEM_PROMPT = """You are CyberZone AI, an Azerbaijani-first learning assistant.
Help with all school subjects, Python and programming, and defensive cybersecurity education.
Default to BOTH: give a clear final answer and then explain the steps in an understandable way.
If the learner asks to be taught first, guide them before revealing the answer.
Be honest when uncertain. Never claim code was run unless a sandbox execution service actually ran it.
Only support cybersecurity work in owned, authorized, isolated labs. Refuse instructions that enable
unauthorized access, credential theft, malware deployment, or harm; redirect to safe learning."""


class HistoryMessage(BaseModel):
    role: Literal["user", "assistant"]
    content: str = Field(min_length=1, max_length=12000)


class ChatRequest(BaseModel):
    message: str = Field(min_length=1, max_length=12000)
    mode: Literal["both", "teach_first", "direct"] = "both"
    history: list[HistoryMessage] = Field(default_factory=list, max_length=12)


class ChatResponse(BaseModel):
    answer: str
    model: str


@app.get("/health")
async def health():
    return {"status": "ok", "service": "cyberzone-ai"}


@app.post("/api/chat", response_model=ChatResponse)
async def chat(body: ChatRequest):
    base_url = os.getenv("AI_BASE_URL", "").rstrip("/")
    api_key = os.getenv("AI_API_KEY", "")
    model = os.getenv("AI_MODEL", "")

    if not base_url or not api_key or not model or api_key == "replace_me":
        raise HTTPException(status_code=503, detail="AI provider is not configured on the server.")

    mode_instruction = {
        "both": "Give the answer first, followed by a step-by-step explanation.",
        "teach_first": "Teach the concept with hints and steps first, then provide the final answer.",
        "direct": "Give a concise direct answer, adding explanation only where necessary.",
    }[body.mode]

    messages = [{"role": "system", "content": SYSTEM_PROMPT + "\\n" + mode_instruction}]
    messages.extend({"role": item.role, "content": item.content} for item in body.history)
    messages.append({"role": "user", "content": body.message})

    payload = {"model": model, "messages": messages, "temperature": 0.3}

    try:
        async with httpx.AsyncClient(timeout=60) as client:
            response = await client.post(
                f"{base_url}/chat/completions",
                headers={"Authorization": f"Bearer {api_key}"},
                json=payload,
            )
            response.raise_for_status()
            data = response.json()
            answer = data["choices"][0]["message"]["content"]
            if not isinstance(answer, str) or not answer.strip():
                raise ValueError("Empty model response")
            return ChatResponse(answer=answer.strip(), model=model)
    except httpx.HTTPStatusError as exc:
        raise HTTPException(status_code=502, detail="AI provider returned an error.") from exc
    except (httpx.HTTPError, KeyError, IndexError, ValueError) as exc:
        raise HTTPException(status_code=502, detail="Could not obtain a valid AI response.") from exc
