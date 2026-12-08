# GSaathi — Multilingual Government Scheme Assistant (Android + FastAPI Backend)

GSaathi is an accessible, chat-first Jetpack Compose Android application backed by a Python **FastAPI** service, **PostgreSQL** conversation storage, and server-side **Gemini** AI integration. It helps students, farmers, senior citizens, and first-time smartphone users discover Indian government schemes, check eligibility, organize local documents, and track applications.

> **Disclaimer**: GSaathi is an independent informational assistant and is **not affiliated with any government agency**. Always verify eligibility criteria and deadlines on official portals (`myscheme.gov.in`, `mahadbt.maharashtra.gov.in`, `pmkisan.gov.in`).

---

## Architecture Overview

```
Android App (Kotlin / Jetpack Compose / Retrofit + OkHttp + Moshi / Room + DataStore)
   │
   ├── GET  /health                    -> Liveness probe
   ├── GET  /ready                     -> PostgreSQL + GEMINI_API_KEY readiness probe
   ├── POST /api/v1/chat/stream        -> Server-Sent Events (SSE) incremental streaming reply
   ├── POST /api/v1/chat               -> Non-streaming JSON fallback endpoint
   └── GET  /api/v1/conversations/{key}/messages -> Stored PostgreSQL conversation turns
   ▼
Python FastAPI Backend (backend/)
   ├── Multilingual detector: English, Marathi, Hindi, Roman Marathi, Roman Hindi
   ├── PostgreSQL + SQLAlchemy + Alembic migrations (citizens, conversations, messages)
   └── Server-side Gemini client (`google-genai`) using `GEMINI_API_KEY` from environment
```

### Key Implemented Features
- **Real Backend Integration (`BackendAiRepository`)**:
  - Connects to FastAPI via Retrofit + OkHttp (`HttpLoggingInterceptor`, connect/read/write timeouts, automatic connection retry, SSE streaming with `/api/v1/chat` fallback).
  - Surfaces real loading, streaming, timeout, HTTP 502/503/504 unavailable-service states, and retry actions cleanly in `ActiveConversationScreen`.
  - Never fabricates fake/mock AI responses when the backend or `GEMINI_API_KEY` is unavailable.
  - Allows configuring and testing the backend URL (`/ready`) directly inside **Profile & Settings -> Backend Server (FastAPI)** (default emulator host alias: `http://10.0.2.2:8000`).
- **Multilingual Query & UI Support**:
  - UI localized in **English**, **मराठी**, and **हिंदी**.
  - Chat orchestration detects and responds in **English**, **Marathi (Devanagari)**, **Hindi (Devanagari)**, **Roman Marathi**, and **Roman Hindi**.
- **PostgreSQL Persistence & Migrations**:
  - `citizens`, `conversations`, and `messages` tables managed by SQLAlchemy 2.0 and Alembic (`backend/alembic/versions/0001_initial_schema.py`).
  - Bounded conversation history window (`MAX_HISTORY_TURNS=12`) plus local Room cache on the device.

---

## Local Setup & Execution Instructions

### 1. Configure Backend Environment Variables
Copy the template environment file and add your Gemini API key (never commit real keys):

```bash
cp backend/.env.example backend/.env
# Edit backend/.env and set GEMINI_API_KEY=<your-google-ai-studio-key>
```

Available variables (`backend/.env.example`):
- `DATABASE_URL`: PostgreSQL URL (`postgresql+psycopg://gsaathi:gsaathi_dev_password@localhost:5432/gsaathi`)
- `GEMINI_API_KEY`: Required server-side key for live Gemini responses (`503` returned if empty/unset)
- `GEMINI_MODEL`: Default `gemini-2.5-flash`
- `GEMINI_TIMEOUT_SECONDS`: Default `30`
- `MAX_HISTORY_TURNS`: Default `12`

### 2A. Run Backend with Docker Compose (Recommended)
```bash
GEMINI_API_KEY=your_key_here docker compose up --build
```
This starts:
- `gsaathi_postgres` (`postgres:16-alpine` on port `5432` with healthcheck)
- `gsaathi_backend` (runs `alembic upgrade head` then launches `uvicorn app.main:app --host 0.0.0.0 --port 8000`)

Verify readiness:
```bash
curl http://localhost:8000/health
curl http://localhost:8000/ready
```

### 2B. Run Backend Locally with Python Virtual Environment
Requires **Python 3.11+** and a running PostgreSQL 16 instance matching `DATABASE_URL`:

```bash
cd backend
python3 -m venv .venv
source .venv/bin/activate
pip install -r requirements.txt
set -a && source .env && set +a
alembic upgrade head
uvicorn app.main:app --host 0.0.0.0 --port 8000 --reload
```

### 3. Connect and Run the Android App
1. Open the repository root in Android Studio or run `./gradlew :app:assembleDebug`.
2. When running on the **Android Emulator**, keep the default backend URL `http://10.0.2.2:8000` (configured in `UserProfile.backendBaseUrl` and permitted in `app/src/main/res/xml/network_security_config.xml`).
3. When testing on a **physical Android phone** on the same Wi-Fi LAN, open **Profile & Settings -> Backend Server (FastAPI)** and enter `http://<YOUR_MACHINE_LAN_IP>:8000` (note: non-localhost LAN IPs require HTTPS or adding your LAN IP/domain to `network_security_config.xml`), then tap **Save & Test Connection**.

---

## Verification & Testing Commands

### Backend Tests
Run unit tests (works with standard library Python 3.11) and full FastAPI route tests (when `backend/requirements.txt` packages are installed):
```bash
PYTHONPATH=backend python3 -m unittest discover -s backend/tests -v
# Or with pytest installed:
cd backend && PYTHONPATH=. pytest -v
```

### Android Build & Integration Tests
```bash
./gradlew :app:testDebugUnitTest --tests "com.example.GSaathiAuditUnitTest" --tests "com.example.BackendAiRepositoryIntegrationTest" --tests "com.example.ExampleUnitTest"
./gradlew :app:assembleDebug
```
- `BackendAiRepositoryIntegrationTest` starts a local `ServerSocket` HTTP/1.1 + SSE server on `127.0.0.1` to verify `/ready`, SSE chunk streaming + context forwarding, `/api/v1/chat` fallback, HTTP `503` error propagation without fake fallback responses, and socket read timeouts.

### Environment Verification Note
In the cloud container where this project was generated, `pip`, `pytest`, `docker`, and `psql` binaries and outbound network access are not available, so live Docker/PostgreSQL migrations, installed-FastAPI route tests (`test_fastapi_routes.py`), Robolectric artifact downloads, and live Gemini API requests could not be executed inside that container and should be verified locally using the commands above.

---

## Architecture Note (`applicationId`)
- `namespace`: `com.example`
- `applicationId`: `com.aistudio.gsaathi.k9mpxq` (retained unchanged in `app/build.gradle.kts`)
