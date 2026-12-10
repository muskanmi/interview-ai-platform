# AI Mock Interview Platform

[![CI](https://github.com/muskanmi/interview-ai-platform/actions/workflows/ci.yml/badge.svg)](https://github.com/muskanmi/interview-ai-platform/actions/workflows/ci.yml)

Upload your resume and practise a realistic interview built from **your own experience**. Gemini generates the
questions, evaluates every answer against a rubric, asks follow-ups, and writes a final report you can download.

![Home dashboard](docs/screenshots/home.png)

<details>
<summary>More screenshots</summary>

| Progress and achievements | Interview room |
| --- | --- |
| ![Progress](docs/screenshots/progress.png) | ![Interview room](docs/screenshots/interview-room.png) |

| Final report | Dark mode results |
| --- | --- |
| ![Report](docs/screenshots/report.png) | ![Dashboard in dark mode](docs/screenshots/dashboard-dark.png) |

</details>

## Features

- **Accounts** - register and sign in with JWT authentication. Each user only ever sees their own resumes and interviews.
- **Resume analysis** - PDF upload (validated by extension and file signature), text extraction, strengths,
  weaknesses, missing skills and suggestions.
- **Job match (ATS style)** - paste a job description and get a match score, matched and missing keywords.
- **Configurable interviews** - choose target role, experience level, type (technical, behavioural, system design,
  mixed), difficulty, number of questions, and optionally a job description to tailor the questions.
- **Rubric scoring** - every answer is scored for accuracy, depth and clarity, with written feedback, concrete
  improvements and a model answer. The overall score is calculated by the application, not by the model.
- **Follow-up questions** - ask for a deeper follow-up on any answer and get that scored too.
- **Voice dictation** - answer by speaking (browser speech recognition) and see a per-question timer.
- **Results and report** - per-topic skill breakdown, hiring recommendation, strengths, weaknesses, next steps, PDF download.
- **My interviews** - history of all interviews with a score trend chart; delete any interview or retake it with the
  same settings.
- **Home dashboard** - headline numbers, a "continue where you left off" card and a resume library, so you can start
  a new interview without uploading again.
- **Progress and achievements** - score trend, practice streak, strongest and weakest topics, and eight badges.
- **Shareable reports** - turn on a secret public link for a report (and turn it off again at any time).
- **Account settings** - change your name or password and permanently delete your account and all of its data.
- **Dark mode and responsive layout** - a shared design system, toasts, skeleton loaders and mobile support.

## Architecture

```mermaid
flowchart LR
    UI[React + MUI<br/>Vite] -- REST + JWT --> API[Spring Boot 3 API]
    API --> SEC[Security filters<br/>JWT, rate limit]
    SEC --> SVC[Resume / Interview services]
    SVC --> DB[(PostgreSQL)]
    SVC --> GW[LlmGateway]
    GW -- Spring AI --> G[Gemini 2.5 Flash]
```

Design decisions worth knowing about:

- **The LLM is treated as an unreliable dependency.** `LlmGateway` extracts JSON from messy model output, retries
  once, and turns every failure into a clean `502` instead of a stack trace.
- **Prompt-injection hardening.** Resume text, job descriptions and answers are wrapped in delimiter tags and the
  system prompt tells the model to treat them as data, never as instructions.
- **Scores are computed locally.** The model returns rubric criteria; the app clamps them to 0-10 and computes the
  weighted overall score and the averages, so a confused model cannot produce a 47/10.
- **No database transaction is held open during an LLM call** (`TransactionTemplate` around the writes only).
- **Ownership checks return 404, not 403**, so other users' ids cannot be probed.
- **Per-user rate limiting** on the endpoints that call the model (sliding window, `Retry-After` header on 429).
- **Uniform error body** from one `@RestControllerAdvice`; internal details are never exposed.

## Tech stack

| Layer | Technology |
| --- | --- |
| Backend | Java 21, Spring Boot 3.5, Spring Security, Spring Data JPA, Spring AI (Google GenAI), jjwt, PDFBox, springdoc |
| Database | PostgreSQL (H2 in tests) |
| Frontend | React 19, Vite, Material UI, React Router, Axios |
| Quality | JUnit 5, Mockito, MockMvc integration tests, ESLint, GitHub Actions CI |

## API

Base path: `/api/v1`. Everything except `/api/auth/register`, `/api/auth/login`, `/api/public/**` and the health endpoint needs
`Authorization: Bearer <token>`. Interactive docs are at `/api/v1/swagger-ui.html`.

| Method | Path | Description |
| --- | --- | --- |
| POST | `/api/auth/register` | Create an account, returns a token |
| POST | `/api/auth/login` | Sign in, returns a token |
| GET | `/api/auth/me` | Current user |
| PUT | `/api/auth/me` | Update your name |
| POST | `/api/auth/change-password` | Change your password |
| DELETE | `/api/auth/me` | Delete your account and all data (needs password) |
| GET | `/api/stats` | Stats, trend, strongest/weakest topics, streak and badges |
| POST | `/api/resumes/upload` | Upload a PDF resume |
| GET | `/api/resumes` | List your resumes |
| GET | `/api/resumes/{id}/analysis` | AI analysis of a resume |
| POST | `/api/resumes/{id}/job-match` | Match a resume against a job description |
| POST | `/api/interviews/start/{resumeId}` | Start an interview (optional configuration body) |
| GET | `/api/interviews` | List your interviews |
| GET | `/api/interviews/{id}/question` | Current question |
| POST | `/api/interviews/{id}/answer` | Submit an answer, get the evaluation |
| POST | `/api/interviews/{id}/followup` | Generate a follow-up question |
| POST | `/api/interviews/followup/{followupId}/answer` | Answer a follow-up |
| GET | `/api/interviews/{id}/status` | Progress |
| GET | `/api/interviews/{id}/history` | All answers with feedback |
| GET | `/api/interviews/{id}/dashboard` | Score summary and skill breakdown |
| POST | `/api/interviews/{id}/complete` | Finish and generate the report |
| GET | `/api/interviews/{id}/final-report` | The final report |
| DELETE | `/api/interviews/{id}` | Delete an interview |
| POST | `/api/interviews/{id}/retake` | Start a new interview with the same settings |
| POST / DELETE | `/api/interviews/{id}/share` | Create or revoke the public report link |
| GET | `/api/public/reports/{token}` | Read a shared report (no sign-in) |
| DELETE | `/api/resumes/{id}` | Delete a resume and its interviews |

## Running it

### Docker (everything)

```bash
cp .env.example .env        # add GOOGLE_API_KEY and a JWT_SECRET
docker compose up --build
```

Frontend: http://localhost:3000 - API: http://localhost:8080/api/v1

### Without Docker

Requirements: Java 21, Node 22, PostgreSQL, a [Google AI Studio](https://aistudio.google.com/) API key.

```bash
# backend
export SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/interview_ai
export SPRING_DATASOURCE_USERNAME=postgres
export SPRING_DATASOURCE_PASSWORD=postgres
export GOOGLE_API_KEY=...
export JWT_SECRET=$(openssl rand -base64 48)
./mvnw spring-boot:run

# frontend (in another terminal)
cd frontend
cp .env.example .env        # VITE_API_URL=http://localhost:8080/api/v1
npm install
npm run dev
```

### Free deployment (no credit card)

1. **Database:** create a free project at [Neon](https://neon.tech) and copy the host, database, user and password.
2. **Backend:** on [Render](https://render.com) choose *New > Blueprint*, select this repo (it reads `render.yaml`) and fill in
   `SPRING_DATASOURCE_URL` (`jdbc:postgresql://<host>/<db>?sslmode=require`), `SPRING_DATASOURCE_USERNAME`,
   `SPRING_DATASOURCE_PASSWORD` and `GOOGLE_API_KEY`. `JWT_SECRET` is generated for you.
   The free instance sleeps after 15 idle minutes, so the first request after a pause takes about a minute.
3. **Frontend:** on [Vercel](https://vercel.com) set `VITE_API_URL` to `https://<your-render-service>.onrender.com/api/v1` and redeploy.

### Configuration

| Variable | Default | Purpose |
| --- | --- | --- |
| `SPRING_DATASOURCE_URL` / `_USERNAME` / `_PASSWORD` | - | PostgreSQL connection |
| `GOOGLE_API_KEY` | - | Gemini API key |
| `JWT_SECRET` | random per start | Token signing key, 32+ characters. **Set it in production**, otherwise everyone is signed out on each restart |
| `JWT_EXPIRATION_MINUTES` | `720` | Token lifetime |
| `CORS_ALLOWED_ORIGINS` | localhost and the Vercel app | Comma separated list of allowed browser origins |
| `AI_RATE_LIMIT_PER_MINUTE` | `30` | AI calls per user per minute |
| `PORT` | `8080` | HTTP port |
| `VITE_API_URL` (frontend) | hosted API | API base URL, including `/api/v1` |

## Testing

```bash
./mvnw verify          # unit tests + Spring integration tests (H2, no API key needed)
cd frontend && npm run lint && npm run build
```

The suite covers score maths, JSON extraction from model output, the rate limiter, the error handler, prompt
construction, the interview service (completion, follow-ups, scoring), JWT handling and an end-to-end authentication and
ownership flow. GitHub Actions runs both the backend and frontend checks on every push.
