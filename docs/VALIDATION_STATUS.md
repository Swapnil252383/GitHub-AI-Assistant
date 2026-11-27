# Validation status for this ZIP

This archive is a clean reference starter project. It is **not** a packaged copy of the user's local IntelliJ/Codex workspace, because that workspace was not uploaded to this conversation.

## Checks completed in the archive-preparation environment

- ZIP archive integrity: passed (`unzip -t`).
- Backend `pom.xml` XML parsing: passed.
- Frontend `package.json` JSON parsing: passed.
- Basic JavaScript configuration-file syntax checks: passed for the checked non-JSX config files.
- Secret-template review: passed; `.env.example` contains placeholders, not usable credentials.

## Checks not completed

- Maven dependency resolution, Java compilation and JUnit tests: **not run to completion**. Maven was not installed in the preparation environment and dependency-registry DNS/network access was unavailable.
- `npm install`, React production build and Vitest tests: **not run to completion**. npm dependency installation could not complete because the package registry could not be reached from the preparation environment.
- Live Neon, GitHub OAuth, GitHub API, Gemini, repository cloning and SSE/RAG integration tests: **not run**. These require the user's own credentials and services.

## Required validation on the user's Windows computer

From the extracted project root:

1. Copy `.env.example` to `.env` and fill in credentials locally.
2. Run `scripts/start-backend.ps1` in PowerShell and verify `Started BackendApplication`.
3. In a second PowerShell window, run `scripts/start-frontend.ps1` and open `http://localhost:5173`.
4. Run backend checks from `backend`:

   ```powershell
   .\mvnw.cmd clean test
   .\mvnw.cmd package
   ```

5. Run frontend checks from `frontend`:

   ```powershell
   npm.cmd install
   npm.cmd run build
   npm.cmd test -- --run
   ```

6. Follow `docs/TESTING.md` for manual GitHub OAuth, repository sync, Neon and RAG checks.

Do not mark live integrations as passed until they have actually been tested with valid credentials. Keep `.env` private and never commit it.
