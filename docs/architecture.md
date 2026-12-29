# Architecture

[Back to FreshChain](../README.md)

## Application boundaries

The Java servlet API handles authentication, administration, inventory, delivery, requests and reporting. Services and repositories separate workflow rules from persistence. The React app calls the API from the corresponding modules under `frontend/src/modules/`.

Legacy web resources remain in `src/main/webapp/`. The SPA is served under `/app/`, and the versioned API is under `/api/v1/`.

## Build and runtime

Maven builds the frontend and packages its assets into the WAR. The [Docker build](../docker/Dockerfile) packages the application for Tomcat. The [Compose configuration](../docker-compose.yaml) starts MySQL and the application with readiness checks. Runtime settings come from the environment. See [Local development](local-development.md) for the database and API docs settings.

## Further reading

- [Java modules](../src/main/java/com/freshchain/)
- [React modules](../frontend/src/modules/)
