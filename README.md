# CyberZone

CyberZone is an Azerbaijani-first learning and cybersecurity platform. Its core feature, **CyberZone AI**, supports school subjects, programming, image-based questions, guided explanations, and safe cybersecurity education.

## Project structure

- `android/` — Kotlin + Jetpack Compose Android client
- `backend/` — FastAPI service for AI chat
- `.github/workflows/` — automated backend checks

## CyberZone AI

- All-subject question answering
- Python and programming help
- Both concise answers and step-by-step explanations
- Image question support (planned API extension)
- Safe cybersecurity learning and CTF guidance
- Isolated Python execution (separate sandbox service; not enabled in this starter)

## Run the backend locally

1. Create a virtual environment and install `backend/requirements.txt`.
2. Copy `backend/.env.example` to `backend/.env` and set your model provider credentials.
3. Run:

```bash
cd backend
uvicorn app.main:app --reload
```

The API is available at `http://127.0.0.1:8000`; health check: `/health`.

## Security

Never put model API keys in the Android app or commit them to Git. Configure secrets on the backend hosting provider. The starter does not execute user-provided code. A future Python runner must use a separate, resource-limited sandbox with no host filesystem or network access.

## Current status

Initial project scaffold. AI responses require a configured OpenAI-compatible provider endpoint and API key.
