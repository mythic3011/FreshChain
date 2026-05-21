# FreshChain

[![Java 21](https://img.shields.io/badge/Java-21-blue)](https://adoptium.net/)
[![Docker](https://img.shields.io/badge/Docker-Ready-blue)](https://www.docker.com/)
[![React SPA](https://img.shields.io/badge/Frontend-React_SPA-blue)](https://react.dev/)
[![Tailwind CSS](https://img.shields.io/badge/Styling-Tailwind_CSS-blue)](https://tailwindcss.com/)

A Java web application for fruit inventory, delivery, reservation, and reporting workflows, hardened as a production-grade deployment project with role-based access control, Docker deployment, observability, and a modernized frontend architecture.

## What this project shows

This project demonstrates:

- role-based access control for administrative, shop, warehouse, and delivery workflows
- modernized architecture migrating from legacy JSP to a React SPA
- reproducible Docker setup with frontend integration
- environment-driven API boundaries and documentation
- testing and verification guardrails

## My role

I designed and implemented the role-based workflows, the database persistence layer, the Dockerized deployment flow, testing boundaries, and the migration strategy for frontend modernization.

## Stack

Java (Servlets & JDBC), MySQL, JSP, React, TypeScript, Vite, Tailwind CSS, Docker Compose, Maven

## Proof points

- Dockerized Java deployment with explicit artifact preparation and embedded frontend build
- Role-based separation of concerns across admin, shop, warehouse, and delivery
- Migration strategy from legacy MVC/JSP rendering to a headless API consumed by a React SPA
- Maven-driven build pipeline that embeds Node + npm for atomic WAR packaging
- Environment-aware endpoints indicating development vs production safety (e.g., API docs)

## Why this repo matters

This is not just a coursework app or a CRUD demo. The repo is structured to show how a legacy architecture can be modernized and deployed efficiently:

- application routing supports explicit boundaries between frontend SPA (`/app`) and backend API
- runtime artifacts are bundled atomically (`frontend/dist` inside the WAR) via Maven plugins
- environment variables explicitly dictate runtime behaviors like Swagger availability
- legacy testing structures coexist with modern Vitest boundaries for regressions tracking

## Repository guide

## Local Bring-Up

For normal local bring-up:

```bash
docker compose up -d --build
```

The combined `docker-compose.yaml` is the main local operator surface.

Copy the example env file if you want a clean local override:

```bash
cp .env.example .env
```

If `.env` is missing, run the bootstrap helper once:

```bash
./bootstrap-env.sh
```

## Deployment

This repo supports multiple execution modes, driven by Docker Compose profiles.

Run the full stack in development mode:

```bash
docker compose up --build
```

Run frontend hot-reload dev server (Vite) in Docker:

```bash
docker compose --profile frontend-dev up --build app frontend-dev
```

Then open:

- Backend app: `http://localhost:8080`
- Frontend dev server (HMR): `http://localhost:${FRONTEND_DEV_PORT:-5173}`
- API docs (dev only): `http://localhost:8080/api/docs/`
- OpenAPI JSON for Apidog import: `http://localhost:8080/api/docs/openapi.json`

The default `.env` enables the dev profile. If `.env` is missing or incomplete, copy [`.env.example`](.env.example) first so Compose fails loudly instead of starting with silent defaults.

The database is only reachable inside the Compose network. The app uses the container host name `db`, and the bootstrap container can be enabled with the `bootstrap` profile when you need to run SQL setup tasks.

The JSP app is also reachable inside the Compose network as `webapp`, which makes it easier for other containers or internal links to refer to the Tomcat host consistently.

## Verification

This project keeps separate verification paths for different levels of confidence.

- `mvn clean test` (Backend testing)
- `npm test` (Frontend testing via Vitest in `frontend/`)
- `mvn clean package -DskipTests` (Atomically build WAR)

## Runtime artifact contract

The production app image builds frontend assets during Docker build via Maven (`frontend-maven-plugin`):

- installs Node + npm
- runs `npm install`
- runs `npm run build`
- packages `frontend/dist` into WAR under `/app`

No runtime frontend build step is required in production.

## Environment behavior

The API docs environment behavior represents an operations safety mechanism:

- `APP_ENV=development` (default): API docs enabled at `/api/docs/`
- `APP_ENV=production` or `APP_ENV=prod`: API docs endpoint returns 404

Do not run production setups with `APP_ENV=development`.
