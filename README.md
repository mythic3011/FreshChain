## FreshChain

FreshChain is a Java web application for fruit, warehouse, delivery, reservation, and reporting workflows. The project uses JSP, Servlets, and JDBC with a MySQL database, and it separates the UI into role-based areas for admin, shop, warehouse, and delivery staff.

### What is included

- Role-based JSP views for admin, shop, warehouse, delivery, requests, and reports
- Java servlet controllers and JDBC DAO classes
- MySQL schema and seed scripts under `db/`
- Docker support for the app, database, and optional bootstrap execution

### Docker

The project uses a single `docker-compose.yaml` driven by `.env`.

Create `.env` before the first run so Compose has the database and app settings it needs:

```bash
cp .env.example .env
```

Run the full stack:

```bash
docker compose up --build
```

If `.env` is missing or incomplete, the stack will fail fast instead of starting with silent defaults.

Keep `COMPOSE_PROFILES=dev` in `.env` for the default development setup. Clear it in `.env` when you want phpMyAdmin disabled.

The database is only reachable inside the Compose network. The app uses the container host name `db`, and the bootstrap container can be enabled with the `bootstrap` profile when you need to run SQL setup tasks.

The JSP app is also reachable inside the Compose network as `webapp`, which makes it easier for other containers or internal links to refer to the Tomcat host consistently.

### Useful files

- `docker-compose.yaml`
- `.env`
- `.env.example`
- `docker/bootstrap.sh`
- `src/main/webapp/`
