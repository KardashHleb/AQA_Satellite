# API Automation

Black-box API tests for the satellite control center project [satellite-manager](https://github.com/KardashHleb/satellite-manager). This project is **not part of** satellite-manager and runs separately.

## Prerequisites

satellite-manager is up and reachable over HTTP (via Docker Compose from the root of the satellite-manager repository):

```bash
docker compose up --build
```

Check:

| Service | URL | Health |
|---------|-----|--------|
| server | http://localhost:8082 | http://localhost:8082/actuator/health |
| mission-service | http://localhost:8083 | http://localhost:8083/actuator/health |
| telemetry-service | http://localhost:8084 | http://localhost:8084/actuator/health |

On first start the server creates the **RU Basic** seed constellation (satellites `Imager-1`, `Comm-1` and others). Some tests read this data, but no test changes it: every test that changes state works on its own temporary constellation.

## Recommended command

```powershell
.\gradlew.bat clean test allureServe --continue
```

## Running the tests

Run the commands from the root of this repository. In **PowerShell** on Windows, `gradlew.bat` needs the `.\` prefix (otherwise the command is not found).

### Tests only

```powershell
# Windows (PowerShell)
.\gradlew.bat clean test
```

```bash
# Linux / macOS
./gradlew clean test
```

Run without cleaning `build/`:

```powershell
.\gradlew.bat test
```

### Tests + Allure in the browser

Allure writes raw results to `build/allure-results` even when tests fail. For **`allureServe` to start after failed tests**, add `--continue`:

```powershell
.\gradlew.bat clean test allureServe --continue
```

Without `--continue`, Gradle stops at `:test FAILED` and never reaches `allureServe`.

Report only, for tests that have already run (results in `build/allure-results`):

```powershell
.\gradlew.bat allureServe
```

Script: tests, then Allure **in any case** (even if tests failed):

```powershell
.\scripts\run-tests-and-allure.ps1
```

### Allure: HTML on disk (no web server)

```powershell
.\gradlew.bat allureReport
```

Open: `build/reports/allure-report/index.html`.

Stop the local Allure server (`allureServe`) with **Ctrl+C**.

### Sample report (screenshot)

The [`png/`](png/) folder contains a screenshot of a local Allure report after a test run, so you can see the report without running `allureServe`. The screenshot was taken before the tests were translated to English and the negative tests were added, so test names and counts in it differ from the current suite.

### Configuration

Service URLs come from `src/test/resources/config.properties` and can be overridden by a system property or an environment variable:

| Property | Environment variable | Default |
|----------|----------------------|---------|
| `server.base.url` | `SERVER_BASE_URL` | http://localhost:8082 |
| `mission.base.url` | `MISSION_BASE_URL` | http://localhost:8083 |
| `telemetry.base.url` | `TELEMETRY_BASE_URL` | http://localhost:8084 |

## Allure: how the report is organized

### Size and test names

- The suite has **33 tests**: one positive test for each of the 25 endpoints plus 8 negative tests (see the coverage tables below).
- The name in the report matches **`@DisplayName`** in Java, for example `GET /api/crud/satellites/{id}` or `GET /api/crud/satellites/{id} - 404 for an unknown id`.
- The method name (`getSatelliteById`, `activateSatellite`, etc.) is also visible in Suites, but the test list shows the **DisplayName** (the API endpoint) first.

### Grouping (Behaviors)

Test classes have Allure **`@Epic`** and **`@Feature`** annotations:

| Epic | Feature (examples) | Class |
|------|--------------------|-------|
| Server | Space operations, CRUD constellations, CRUD satellites, ... | `SpaceOperationApiTest`, `ConstellationCrudApiTest`, ... |
| Telemetry service | Registry | `KnownSatellitesApiTest` |
| Mission service | Gateway | `RemoteOverviewApiTest` |

The **Behaviors** section of the report (Epic -> Feature -> tests tree) shows which API block failed or passed.

### Failure details

Set up in code: `allure-junit5`, `allure-rest-assured`, and the `BaseApiTest` base class, which registers the `AllureRestAssured` filter once per run and enables REST Assured logging on a failed assertion.

For a **failed** test, Allure shows:

| What you see | Where it comes from |
|--------------|---------------------|
| **Error message** | JUnit / REST Assured (for example, `JSON path id doesn't match. Expected: not null Actual: null`) |
| **Stack trace** | the full chain down to the Java line (`TestData`, the test class, REST Assured) |
| **Request** (attachment) | URL, headers, request body (JSON) |
| **HTTP/1.1 ...** (attachment) | response status and server response body |

The attachments show **what kind of failure** happened (wrong status, empty JSON field, broken contract) without rerunning under a debugger. Raw results are written to `build/allure-results` (`src/test/resources/allure.properties`).

The project has **no** separate defect categories: failures are classified by the assertion message and the HTTP attachments.

## API coverage (25 endpoints)

| # | Method | Path | Test class |
|---|--------|------|------------|
| 1 | GET | `/api/constellations` | `SpaceOperationApiTest` |
| 2 | GET | `/api/constellations/{name}` | `SpaceOperationApiTest` |
| 3 | GET | `/api/overview` | `SpaceOperationApiTest` |
| 4 | POST | `/api/add-satellites` | `SpaceOperationApiTest` |
| 5 | POST | `/api/missions` | `SpaceOperationApiTest` |
| 6 | POST | `.../activate` | `SpaceOperationApiTest` |
| 7 | POST | `.../deactivate` | `SpaceOperationApiTest` |
| 8 | POST | `.../photo` | `SpaceOperationApiTest` |
| 9 | POST | `.../send-data` | `SpaceOperationApiTest` |
| 10 | GET | `/api/crud/constellations` | `ConstellationCrudApiTest` |
| 11 | GET | `/api/crud/constellations/{name}` | `ConstellationCrudApiTest` |
| 12 | POST | `/api/crud/constellations` | `ConstellationCrudApiTest` |
| 13 | PUT | `/api/crud/constellations/{name}` | `ConstellationCrudApiTest` |
| 14 | DELETE | `/api/crud/constellations/{name}` | `ConstellationCrudApiTest` |
| 15 | GET | `/api/crud/satellites` | `SatelliteCrudApiTest` |
| 16 | GET | `/api/crud/satellites/by-constellation/{name}` | `SatelliteCrudApiTest` |
| 17 | GET | `/api/crud/satellites/{id}` | `SatelliteCrudApiTest` |
| 18 | POST | `/api/crud/satellites` | `SatelliteCrudApiTest` |
| 19 | DELETE | `/api/crud/satellites/{id}` | `SatelliteCrudApiTest` |
| 20 | GET | `/api/crud/energy-systems/{id}` | `EnergySystemCrudApiTest` |
| 21 | PATCH | `/api/crud/energy-systems/{id}` | `EnergySystemCrudApiTest` |
| 22 | GET | `/api/crud/satellite-states/{id}` | `SatelliteStateCrudApiTest` |
| 23 | PATCH | `/api/crud/satellite-states/{id}` | `SatelliteStateCrudApiTest` |
| 24 | GET | `/api/remote/overview` (mission, :8083) | `RemoteOverviewApiTest` |
| 25 | GET | `/api/telemetry/known-satellites` (:8084) | `KnownSatellitesApiTest` |

### Negative tests

| Method | Path | Case | Expected |
|--------|------|------|----------|
| GET | `/api/constellations/{name}` | unknown constellation | 404 |
| POST | `.../activate` | unknown satellite | 404 |
| POST | `.../photo` | communication satellite | 400 |
| GET | `/api/crud/constellations/{name}` | unknown constellation | 404 |
| POST | `/api/crud/constellations` | blank name | 400 |
| POST | `/api/crud/constellations` | duplicate name | 409 |
| GET | `/api/crud/satellites/{id}` | unknown id | 404 |
| PATCH | `/api/crud/energy-systems/{id}` | battery level above 1.0 | 400 |

### Test data rules

- Each test checks one target endpoint; any data it needs is prepared in the same method.
- Tests that create data use unique names (`<Prefix>-<8 hex chars>`) and delete their temporary constellation in a `finally` block. Cleanup does not assert the status, so a failed cleanup never hides the real failure.
- `known-satellites` is updated asynchronously (server outbox, then Kafka), so its test creates a satellite and polls the telemetry service with Awaitility for up to 30 seconds.

## Stack

- Java 21, Gradle (Groovy DSL)
- JUnit 5, REST Assured, Awaitility
- Allure: Java adapters 2.34.0 (`allure-junit5`, `allure-rest-assured`), commandline 2.42.0 (`allureServe` / `allureReport`)

## Common problems

| Symptom | Cause |
|---------|-------|
| Connection refused | docker compose / the services are not running |
| 404 on `RU Basic` | The server has not created the seed yet; restart `server` |
| Mission test failed | `mission-service` cannot reach the server (`SERVER_URL`) |
| `known-satellites` test times out | Kafka or the telemetry-service consumer is not running, or the outbox relay is stuck |
| Many tests failed | Check all three ports 8082-8084 |
