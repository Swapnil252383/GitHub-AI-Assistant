# Manual testing checklist

## A. Start services

1. Configure root `.env`.
2. Run `scripts/start-backend.ps1`.
3. Wait for `Started BackendApplication`.
4. In a second terminal run `scripts/start-frontend.ps1`.
5. Open `http://localhost:5173`.

## B. Public health check

Open `http://localhost:8080/api/health`. Expected: HTTP 200 and `GitHub AI Assistant is running`.

## C. OAuth login

1. Click Continue with GitHub.
2. Approve the requested scopes.
3. Confirm the browser returns to `/dashboard`.
4. Dashboard should show the GitHub user from `GET /api/me`.
5. Open DevTools > Network. Confirm `/api/me` is HTTP 200.
6. Do not inspect/copy OAuth access tokens.

## D. Session security

1. Open an incognito window and visit `http://localhost:8080/api/me`; expected HTTP 401.
2. In the authenticated browser, refresh dashboard; profile should remain loaded.
3. Click Logout; backend session should be invalidated.
4. After logout, `GET /api/me` should return HTTP 401.

## E. Repository list

1. While logged in, open dashboard.
2. Confirm `GET /api/github/repos` returns actual GitHub repositories.
3. If no repositories are returned, verify the account and granted scope.
4. For private repositories, confirm the OAuth app has the `repo` scope and re-authorize after changing scope.

## F. Clone one small repository

1. Select a small public repository first.
2. Click Sync.
3. Expect the sync API to return HTTP 202.
4. Status should move from CLONING to CLONED (Phase 6 does not yet mean AI indexed).
5. Check `storage/repositories/user-{id}/repo-{githubRepoId}`.
6. Run `git -C "PATH_TO_CLONED_FOLDER" status`.
7. Inspect the remote URL; it must not contain a token.

## G. Database verification

Run in Neon SQL Editor:

```sql
SELECT id, github_id, username, email, created_at FROM users;
SELECT id, github_repo_id, name, full_name, status, user_id, last_synced_at
FROM connected_repositories;
```

## H. Indexing and RAG

1. Only index a repository whose status is CLONED.
2. Click Index Repository.
3. Status should become INDEXING then READY.
4. Ask a question grounded in a file in that repository.
5. Verify response citations refer to retrieved metadata and real files.
6. The AI must say when the indexed context is insufficient.

## I. Build/test commands

Backend (from `backend`):

```powershell
.\mvnw.cmd clean test
.\mvnw.cmd package
```

Frontend (from `frontend`):

```powershell
npm.cmd install
npm.cmd run build
npm.cmd test -- --run
```

If an integration test requires actual Neon, GitHub or Gemini credentials, mark it as blocked/not run instead of reporting a false pass.
