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

Run the full stack in development mode:

```bash
docker compose up --build
```

The default `.env` enables the dev profile, so phpMyAdmin stays available without adding anything to the terminal command.

If `.env` is missing, copy `.env.example` first and adjust it for your environment.

The database is only reachable inside the Compose network. The app uses the container host name `db`, and the bootstrap container can be enabled with the `bootstrap` profile when you need to run SQL setup tasks.

The JSP app is also reachable inside the Compose network as `webapp`, which makes it easier for other containers or internal links to refer to the Tomcat host consistently.

### Useful files

- `docker-compose.yaml`
- `.env`
- `.env.example`
- `docker/bootstrap.sh`
- `src/main/webapp/`
