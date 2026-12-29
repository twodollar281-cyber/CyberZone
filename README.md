# CyberZone

CyberZone is an Azerbaijani-first learning and cybersecurity platform. Its core feature, **CyberZone AI**, supports school subjects, programming, guided explanations, and safe cybersecurity education.

## Project structure

- `android/` — Kotlin + Jetpack Compose Android client
- `backend/` — FastAPI service for AI chat
- `.github/workflows/` — automated backend checks and Android build

## Run the backend

1. Install Python 3.12+.
2. Install dependencies: `pip install -r backend/requirements.txt`.
3. Set server environment variables:
   - `AI_BASE_URL`: OpenAI-compatible API base URL, e.g. `https://api.openai.com/v1`
   - `AI_API_KEY`: secret API key
   - `AI_MODEL`: model identifier available to your provider
4. Run: `cd backend && uvicorn app.main:app --host 0.0.0.0 --port 8000`.

Health endpoint: `/health`. Chat endpoint: `POST /api/chat`.

## Android backend URL

Build with a deployed HTTPS backend URL:

```bash
gradle assembleDebug -PCYBERZONE_API_URL=https://your-backend.example
```

Do not use a localhost URL for a phone build unless the phone can actually reach that host. The app uses HTTPS and does not enable cleartext traffic.

## Security and current limitations

- Keep provider keys only in backend hosting secrets. Never put them in Android or Git.
- Chat history is sent with each request, limited to the latest 12 messages.
- Image question support and isolated Python execution are planned but not implemented yet.
- The starter does not execute user-provided code. A future Python runner must use a separate, resource-limited sandbox with no host filesystem or network access.
- AI requests require a configured provider and may incur usage charges.

This repository currently contains the initial app and backend foundation; a production deployment and provider credentials are still required for live AI answers.
