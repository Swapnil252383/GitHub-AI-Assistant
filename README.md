# GitHub AI Assistant (No Docker)

A beginner-friendly reference project for connecting GitHub repositories to an AI code assistant.

## What is included

- Java 21 + Spring Boot 4.2.0 backend.
- Spring Security GitHub OAuth2 login with server-side sessions.
- Neon PostgreSQL persistence for users, repositories, chat sessions and messages.
- GitHub REST API repository listing with pagination.
- JGit shallow clone into local Windows storage (no Docker).
- Asynchronous repository synchronization with status tracking.
- React + Vite frontend with login, dashboard, repository cards and chat UI.
- Spring AI 2.1.0 Gemini chat + embeddings and PGVector indexing/retrieval foundations.
- Windows PowerShell start scripts and `.env.example` templates.

> This is a clean reference implementation, not a copy of your local Codex workspace. Your existing IntelliJ/Codex files were not uploaded to this chat, so this ZIP cannot contain your personal changes or credentials. Review the code and configure your own environment values before running it.

## Requirements

- JDK 21
- Node.js LTS (Node 20.19+ or 22.12+ recommended for current Vite)
- Internet connection for Maven/npm and GitHub/Gemini API calls
- Neon PostgreSQL database with `vector` extension enabled
- GitHub OAuth App
- Google AI Studio API key

No Docker, Docker Compose or local PostgreSQL server is required.

## 1. Configure Neon

Create a Neon project and run `database/neon-init.sql` in its SQL Editor. Copy the JDBC connection URL, database username and password.

## 2. Configure GitHub OAuth App

In GitHub Developer Settings, create an OAuth App:

- Homepage URL: `http://localhost:5173`
- Callback URL: `http://localhost:8080/login/oauth2/code/github`

For public repository access, the sample asks for `read:user,user:email,public_repo`. For private repository access, replace `public_repo` with `repo` in `backend/src/main/resources/application.properties`, then re-authorize the app. GitHub's classic `repo` scope is broad; use it only when you understand the permissions.

## 3. Configure secrets

Copy `.env.example` to `.env` in the project root and fill in your values. Never commit `.env` or share screenshots containing secret values. The PowerShell script reads `.env` and passes its values to the backend process.

Required keys:

- `DB_URL` — use a JDBC URL like `jdbc:postgresql://HOST/DB?sslmode=require`
- `DB_USERNAME`
- `DB_PASSWORD`
- `GEMINI_API_KEY`
- `GITHUB_CLIENT_ID`
- `GITHUB_CLIENT_SECRET`

## 4. Start backend on Windows

From PowerShell at the project root:

```powershell
Copy-Item .env.example .env
# Edit .env and fill in your own credentials
.\scripts\start-backend.ps1
```

Or open the `backend` folder in IntelliJ IDEA, let IntelliJ import the Maven project, configure the same environment variables in Run > Edit Configurations, then run `BackendApplication`.

The wrapper downloads Maven 3.9.11 on first use if it is not already installed. No Docker is used.

Backend: `http://localhost:8080`

## 5. Start frontend on Windows

Open a second PowerShell terminal at the project root:

```powershell
.\scripts\start-frontend.ps1
```

Frontend: `http://localhost:5173`

## Main endpoints

- `GET /api/health` — public health check
- `GET /api/csrf` — creates/returns CSRF token for browser clients
- `GET /api/me` — authenticated user's profile
- `POST /api/logout` — invalidates current session (CSRF required)
- `GET /api/github/repos` — repositories accessible to logged-in GitHub user
- `GET /api/repositories` — this user's connected repositories
- `POST /api/repositories/{githubRepoId}/sync` — starts asynchronous clone (CSRF required)
- `GET /api/repositories/{githubRepoId}/status` — synchronization status
- `POST /api/repositories/{githubRepoId}/index` — starts RAG indexing (CSRF required)
- `POST /api/repositories/{githubRepoId}/sessions` — create chat session (CSRF required)
- `GET /api/repositories/{githubRepoId}/sessions` — list chat sessions
- `GET /api/sessions/{sessionId}/messages` — list messages
- `POST /api/sessions/{sessionId}/messages` — non-streaming RAG answer
- `POST /api/sessions/{sessionId}/messages/stream` — SSE response (CSRF required)

## Important behavior

- At the end of cloning the repository status is `CLONED`. It becomes `READY` only after indexing succeeds.
- The GitHub token stays on the backend. It is never returned to React or saved in the repository entity.
- Local clones are stored under `storage/repositories/user-{userId}/repo-{githubRepoId}` and excluded from Git.
- Repository files are treated as untrusted data. The app does not execute repository code.
- This is a learning project. Before production use, add stronger rate limiting, observability, user-data retention controls, OAuth app review, secrets management and robust re-clone/update workflows.

## Verification

Backend:

```powershell
cd backend
.\mvnw.cmd clean test
.\mvnw.cmd spring-boot:run
```

Frontend (second terminal):

```powershell
cd frontend
npm.cmd install
npm.cmd run build
npm.cmd run dev
```

See `docs/TESTING.md` for manual browser, API, database and filesystem tests.
