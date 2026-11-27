# Project scope and limitations

This ZIP is a reference implementation for the project roadmap: environment/database setup, JPA user management, GitHub OAuth, React UI, repository listing, JGit cloning, repository status, RAG indexing, and chat foundations.

External services are not pre-provisioned: you must create Neon/GitHub/Google AI credentials. Real GitHub login, API quotas, private repository access and Gemini calls cannot be verified without your own credentials.

The app is a learning project, not a production-hardened multi-tenant service. Review all security and operational choices before deployment. In particular:

- GitHub classic OAuth `repo` scope is broad.
- OAuth tokens live server-side and are not exposed to React.
- Local cloned files are untrusted and should not be executed.
- Size/file limits are safeguards, not a complete sandbox.
- Re-indexing and deleting vector documents need lifecycle management before large-scale use.
- Review rate limits and retention requirements before connecting many repositories.
