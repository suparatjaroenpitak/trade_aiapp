# AI Trade App

AI-powered trading assistant for Android with ASP.NET Core backend.

## Tech Stack

**Android:** Kotlin, Jetpack Compose, MVVM, Clean Architecture, Hilt, Room, Retrofit, DataStore
**Backend:** ASP.NET Core 8, Entity Framework Core, PostgreSQL, Redis, JWT
**AI:** Ollama (local LLM), supports OpenAI, Gemini, Claude, DeepSeek

## Prerequisites

- Docker & Docker Compose
- .NET 8 SDK
- Android Studio (for Android development)
- Ollama (for local AI)

## Quick Start

### 1. Infrastructure

```bash
docker-compose up -d postgres redis
```

### 2. Backend

```bash
cd backend/AiTradeApp.Api
cp ../../.env .env
dotnet run
```

API available at `http://localhost:5000`
Swagger UI at `http://localhost:5000/swagger`

### 3. Android

Open `android/` in Android Studio.
Update `API_BASE_URL` in `app/build.gradle.kts` to your backend URL.
Run on emulator or device.

### 4. AI (Ollama)

Open `ollama-setup.ipynb` in Google Colab and follow steps.
Set `OLLAMA_BASE_URL` in `.env` to the Colab ngrok URL.

## API Endpoints

| Method | Path | Description |
|--------|------|-------------|
| POST | `/api/auth/register` | Register new user |
| POST | `/api/auth/login` | Login |
| POST | `/api/auth/refresh` | Refresh JWT token |

## Project Structure

```
backend/             # ASP.NET Core Web API
android/             # Android app (Kotlin + Jetpack Compose)
docker-compose.yml   # PostgreSQL + Redis + API
.env                 # Environment variables
ollama-setup.ipynb   # Colab notebook for Ollama
```

## License

MIT
