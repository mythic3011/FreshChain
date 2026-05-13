## FreshChain

FreshChain is a Java web application for fruit, warehouse, delivery, reservation, and reporting workflows. The project uses JSP, Servlets, and JDBC with a MySQL database, and it separates the UI into role-based areas for admin, shop, warehouse, and delivery staff.

### What is included

- Role-based JSP views for admin, shop, warehouse, delivery, requests, and reports
- Java servlet controllers and JDBC DAO classes
- MySQL schema and seed scripts under `db/`
- Docker support for the app, database, and optional bootstrap execution

### Docker

The project uses a single `docker-compose.yaml` driven by `.env`.

Copy the example env file if you want a clean local override:

```bash
cp .env.example .env
```

If `.env` is missing, run the bootstrap helper once:

```bash
./bootstrap-env.sh
```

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

The default `.env` enables the dev profile, so phpMyAdmin comes up without any extra terminal flags. If `.env` is missing or incomplete, copy [`.env.example`](.env.example) first so Compose fails loudly instead of starting with silent defaults.

The database is only reachable inside the Compose network. The app uses the container host name `db`, and the bootstrap container can be enabled with the `bootstrap` profile when you need to run SQL setup tasks.

The JSP app is also reachable inside the Compose network as `webapp`, which makes it easier for other containers or internal links to refer to the Tomcat host consistently.

### Frontend build in production image

The production app image builds frontend assets during Docker build via Maven (`frontend-maven-plugin`):

- installs Node + npm
- runs `npm install`
- runs `npm run build`
- packages `frontend/dist` into WAR under `/app`

No runtime frontend build step is required in production.

### API docs environment behavior

- `APP_ENV=development` (default): API docs enabled at `/api/docs/`
- `APP_ENV=production` or `APP_ENV=prod`: API docs endpoint returns 404

### Useful files

- `docker-compose.yaml`
- `.env`
- `.env.example`
- `docker/Dockerfile`
- `docker/docker-entrypoint.sh`
- `docker/bootstrap.sh`
- `src/main/webapp/`
