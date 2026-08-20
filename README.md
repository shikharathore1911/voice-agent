# ElevenLabs Voice Agent — Spring Boot + Frontend

Full working example: a Spring Boot backend that securely issues short-lived
ElevenLabs "signed URLs," and a static frontend that uses that signed URL to
open a live voice conversation directly with your ElevenLabs Conversational AI agent.

Your ElevenLabs API key **never** reaches the browser — only the backend holds it.

## How it works

```
Browser (mic)  ──►  GET /api/get-signed-url  ──►  Spring Boot  ──►  ElevenLabs API
                                                                        │
Browser  ◄──────────────── direct WebSocket voice conversation ────────┘
```

## 1. Prerequisites

- Java 17+
- Maven 3.9+
- An ElevenLabs account with a Conversational AI **Agent** already created
  (Agents Platform → note down the `agent_id`)
- An ElevenLabs API key with Agents read access

## 2. Configure credentials

Set these as environment variables before starting the app (don't hardcode them):

```bash
export ELEVENLABS_API_KEY=sk_xxxxxxxxxxxxxxxxxxxx
export ELEVENLABS_AGENT_ID=agent_xxxxxxxxxxxxxxxx
```

On Windows (PowerShell):

```powershell
$env:ELEVENLABS_API_KEY="sk_xxxxxxxxxxxxxxxxxxxx"
$env:ELEVENLABS_AGENT_ID="agent_xxxxxxxxxxxxxxxx"
```

## 3. Run the backend

```bash
mvn spring-boot:run
```

Backend starts on **http://localhost:8081**.

Since `index.html` sits in `src/main/resources/static/`, Spring Boot serves it
automatically — no separate frontend server needed.

## 4. Open the app

Visit **http://localhost:8081** in your browser, allow microphone access, and
tap the dial to start talking to your agent.

## 5. Test the backend alone (Postman)

```
GET http://localhost:8081/api/get-signed-url
```

Expected response:

```json
{ "signed_url": "wss://api.elevenlabs.io/v1/convai/conversation?agent_id=...&conversation_signature=..." }
```

This URL is valid for **15 minutes** — the frontend fetches a fresh one every
time you start a conversation, so you don't need to worry about expiry.

## Deploying so it stays live (GitHub + Render)

GitHub only stores your code — it doesn't run it. To keep this app live 24/7
you need a hosting service too. These steps use **Render.com** (has a free tier).

### 1. Push the code to GitHub

```bash
cd elevenlabs-voice-agent
git init
git add .
git commit -m "Initial commit"
git branch -M main
git remote add origin https://github.com/YOUR_USERNAME/YOUR_REPO.git
git push -u origin main
```

(Create an empty repo on github.com first, then use its URL above.)

### 2. Deploy on Render

1. Go to [render.com](https://render.com) and sign up / log in (GitHub login is easiest).
2. **New → Web Service**.
3. Connect your GitHub repo.
4. Render will detect the `Dockerfile` automatically — leave the default build settings.
5. Under **Environment**, add these two variables:
   - `ELEVENLABS_API_KEY` = your key
   - `ELEVENLABS_AGENT_ID` = your agent id
6. Click **Create Web Service**. First deploy takes a few minutes (building the Docker image).
7. Once live, Render gives you a public URL like `https://your-app.onrender.com` —
   open it and the whole site (backend + frontend) works from there, no
   localhost needed.

**Note:** Render's free tier spins the service down after inactivity, so the
first request after idle time can take ~30–50 seconds to wake up. That's
normal on the free plan.

### Alternative hosts

The same `Dockerfile` also works as-is on **Railway.app** and **Fly.io** if
you'd rather use one of those.

## Notes / things to adjust before production

- `@CrossOrigin(origins = "*")` in `ElevenLabsAgentController` is wide open for
  local testing — lock it down to your actual frontend domain before deploying.
- If your ElevenLabs agent is set to **public** (no auth required in the
  dashboard), you technically don't need the signed-URL step at all — the
  frontend could connect with just the `agent_id`. The signed-URL flow shown
  here is the recommended approach for **private/authenticated** agents and
  keeps your API key server-side either way.
- `BACKEND_URL` in `index.html` is hardcoded to `http://localhost:8081` —
  update it if you deploy the backend elsewhere.
- The `onMessage` / `onModeChange` payload shapes come from the
  `@elevenlabs/client` SDK and can change between versions — check
  https://elevenlabs.io/docs/agents-platform/libraries/java-script if events
  don't fire as expected.
