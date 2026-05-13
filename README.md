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

The default `.env` enables the dev profile, so phpMyAdmin comes up without any extra terminal flags. If `.env` is missing or incomplete, copy [`.env.example`](.env.example) first so Compose fails loudly instead of starting with silent defaults.

The database is only reachable inside the Compose network. The app uses the container host name `db`, and the bootstrap container can be enabled with the `bootstrap` profile when you need to run SQL setup tasks.

The JSP app is also reachable inside the Compose network as `webapp`, which makes it easier for other containers or internal links to refer to the Tomcat host consistently.

### Useful files

- `docker-compose.yaml`
- `.env`
- `.env.example`
- `docker/bootstrap.sh`
- `src/main/webapp/`
