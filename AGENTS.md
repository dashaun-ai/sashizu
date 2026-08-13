# AGENTS.md

- Use test-driven development: write a failing test before changing behavior.
- Build only with JDK 25. The pinned SDKMAN runtime is `25.0.3-librca`.
- Keep the package root under `ai.dashaun.sashizu`.
- Use Spring Boot 4.1.x and the compatible Spring Cloud 2025.1.x release train.
- Never commit Git credentials, RabbitMQ credentials, webhook secrets, or configuration secrets.
- Run `./mvnw verify` before considering a change complete.
