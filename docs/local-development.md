# Local development

[Back to FreshChain](../README.md)

## Start the stack

Install Docker with Compose. From the repository root, run `./bootstrap-env.sh` to create `.env` from the example if it is missing. Review the values for your environment before starting the stack.

```sh
docker compose up -d --build
docker compose ps
```

Open `/app/` on the configured `APP_PORT`. The example uses port 8080. The API documentation is available at `/api/docs/` in development, with its OpenAPI JSON at `/api/docs/openapi.json`.

To run the Vite development server with the app and database:

```sh
docker compose --profile frontend-dev up --build app frontend-dev
```

Open the configured `FRONTEND_DEV_PORT`, which defaults to 5173. The default development profile also enables phpMyAdmin on `PMA_PORT`.

## Database configuration

Compose builds the connection settings from the `DB_*` values. `FRESHCHAIN_DB_POOL_SIZE` defaults to `10` and must be a positive integer. It limits HikariCP connections per app instance. The minimum idle count is the smaller of `2` and the configured maximum. Size the pool against the database connection limit and the number of app instances.

For direct application startup, provide `FRESHCHAIN_DB_URL`, `FRESHCHAIN_DB_USER`, `FRESHCHAIN_DB_PASSWORD` and `FRESHCHAIN_DB_POOL_SIZE`.

The bundled SQL creates `itp4511_db`. Use that name for a fresh seeded stack. MySQL initializes only an empty data directory. The optional `bootstrap` profile applies SQL files and can replace tables. Use it only with disposable data.

## Readiness and environments

The database health check queries the `user` and `fruit` tables. The app waits for the database and checks both `/app/` and `/api/v1/auth/providers` for HTTP 200. These checks do not validate a login or reporting data. See [Verification](verification.md) for the seeded browser check.

`APP_ENV=development` enables API docs. `APP_ENV=production` and `APP_ENV=prod` return 404 for the docs endpoint. Keep development mode out of production deployments.
