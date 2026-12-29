# Verification

[Back to FreshChain](../README.md)

## Backend and frontend

The backend requires Java 21 and Maven. From the repository root, run the backend tests and build the WAR.

```sh
mvn clean test
mvn clean package -DskipTests
```

For frontend checks, use Node.js and npm from the versions configured in `pom.xml`.

```sh
cd frontend
npm ci
npm test
npm run build
```

## Seeded reporting browser check

Start a disposable [local stack](local-development.md) with the bundled seed. In `frontend/`, install the Chromium headless shell and run the check against the stack’s loopback URL.

```sh
npx playwright install chromium --only-shell
FRESHCHAIN_BROWSER_URL=http://127.0.0.1:18080/app/ \
  FRESHCHAIN_BROWSER_CREDENTIALS=/path/to/fixture.json \
  npm run test:reporting-browser
```

The local fixture JSON must contain `username` and `password` for a seeded Admin. Keep it outside the repository. Set `FRESHCHAIN_BROWSER_EXECUTABLE` if using an existing Chromium executable. Replace the example port with the one assigned to the disposable stack.

The check verifies anonymous access is denied, signs in, waits for the demand chart to settle, checks the 20 complete rows, and confirms that searching for Orange returns one row. Clearing the search restores the full table.

When capturing the dashboard, crop between the fixed header and footer and include only complete rows. See the [reporting demo](media/reporting.mp4) and [captions](media/reporting.vtt).
