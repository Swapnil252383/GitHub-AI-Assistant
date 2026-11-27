# Architecture

## Backend layers

- `controller`: HTTP boundary; validates authentication and maps DTOs.
- `service`: use cases and transactions.
- `github`: GitHub REST API and JGit local clone.
- `entity` / `repository`: JPA persistence.
- `indexing`: repository scanner, chunker and PGVector ingestion.
- `chat`: chat sessions, RAG retrieval and response generation.
- `security`: GitHub OAuth profile persistence.

## Data flow

GitHub OAuth -> User persistence -> GitHub API repository list -> ConnectedRepository -> async JGit clone -> local file scanner -> overlapping chunks -> Gemini embeddings -> PGVector -> scoped similarity search -> Gemini answer -> chat history and source citations.

## Isolation

Every connected repository is owned by a local `User`. API queries include the authenticated user's database ID. Vector metadata contains both `userId` and `githubRepoId`; retrieval filters on both values. The backend does not trust a client-provided local path or clone URL.

## Local files

Clones are under `storage/repositories/user-{userId}/repo-{githubRepoId}`. The root storage folder is excluded from Git. Repository content is untrusted and is never executed.
