# FreshChain

FreshChain is a Java web application for fruit inventory, reservations, deliveries and reporting. A React and TypeScript app communicates with the servlet API. The repository also contains web resources for the legacy interface.

![Reporting dashboard with demand chart and reservation table](docs/media/reporting-demand.png)

[Watch the reporting demo](docs/media/reporting.mp4) · [English captions](docs/media/reporting.vtt)

## Run locally

With Docker Compose installed, create and review the local configuration before starting the stack.

```sh
./bootstrap-env.sh
docker compose up -d --build
docker compose ps
```

Open `http://localhost:8080/app/` if you kept the example port. The first start initializes the database from the bundled SQL. See the [local setup guide](docs/local-development.md) for configuration, other ports and database precautions.

## Find your way

| Goal | Guide |
| --- | --- |
| Configure Docker, the database pool or the Vite dev server | [Local development](docs/local-development.md) |
| Run backend, frontend and reporting checks | [Verification](docs/verification.md) |
| Understand the app boundaries and build | [Architecture](docs/architecture.md) |

## Explore the source

- [Java backend](src/main/java/com/freshchain/) and [backend tests](src/test/java/com/freshchain/)
- [React frontend](frontend/src/) and [browser checks](frontend/scripts/)
- [Compose services](docker-compose.yaml), [container build](docker/Dockerfile) and [database seed](db/setup.sql)

![Warehouse inventory screen with stock records](docs/media/inventory-stock.png)
