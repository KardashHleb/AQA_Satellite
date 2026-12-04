# AQA Satellite

![Java](https://img.shields.io/badge/Java-21-orange?logo=openjdk&logoColor=white)
![Gradle](https://img.shields.io/badge/Gradle-8.14-02303A?logo=gradle&logoColor=white)
![JUnit 5](https://img.shields.io/badge/JUnit-5.11-25A162?logo=junit5&logoColor=white)
![REST Assured](https://img.shields.io/badge/REST%20Assured-5.5-6DB33F)
![Allure](https://img.shields.io/badge/Allure-2.34-FF6C37)

Black-box API tests for [satellite-manager](https://github.com/KardashHleb/satellite-manager), a satellite control center built from Spring Boot microservices.

The tests live in their own repository and talk to the running services over HTTP only: no shared code, no access to the database.

| | |
|---|---|
| **Endpoints covered** | 25 of 25 |
| **Tests** | 33 (25 positive, 8 negative) |
| **Services under test** | server, mission-service, telemetry-service |
| **Report** | Allure, with request and response attached to every call |

## Documentation

| Document | What it covers |
|----------|----------------|
| [README](README.md) | Quick start, running the tests, configuration, coverage (this page) |
| [Architecture](docs/architecture.md) | Diagrams: system under test, code layers, test lifecycle, async telemetry check |
| [API testing criteria (POC)](docs/api-testing-criteria.md) | Scope, what every API check verifies, design rules, entry and exit criteria, roadmap |
| [Allure 3 migration](docs/allure-3-migration.md) | How to move the report from Allure 2 to Allure 3 |

## Contents

- [Quick start](#quick-start)
- [Running the tests](#running-the-tests)
- [Configuration](#configuration)
- [Allure report](#allure-report)
- [API coverage](#api-coverage)
- [Test design](#test-design)
- [Project structure](#project-structure)
- [Troubleshooting](#troubleshooting)

## Quick start

**1. Start satellite-manager** from the root of its repository:

```bash
docker compose up --build
```

**2. Check that the services are healthy:**

| Service | URL | Health |
|---------|-----|--------|
| server | http://localhost:8082 | http://localhost:8082/actuator/health |
| mission-service | http://localhost:8083 | http://localhost:8083/actuator/health |
| telemetry-service | http://localhost:8084 | http://localhost:8084/actuator/health |

On first start the server creates the **RU Basic** seed constellation (`Imager-1`, `Comm-1` and others). Some tests read it, none change it.

**3. Run the tests and open the report:**

```powershell
.\gradlew.bat clean test allureServe --continue
```

`--continue` lets `allureServe` start even when some tests fail.

## Running the tests

Run the commands from the root of this repository. In PowerShell, `gradlew.bat` needs the `.\` prefix.

| Goal | Windows (PowerShell) | Linux / macOS |
|------|----------------------|---------------|
| Tests only | `.\gradlew.bat clean test` | `./gradlew clean test` |
| Tests, keep `build/` | `.\gradlew.bat test` | `./gradlew test` |
| Tests + report in the browser | `.\gradlew.bat clean test allureServe --continue` | `./gradlew clean test allureServe --continue` |
| Report for the last run | `.\gradlew.bat allureServe` | `./gradlew allureServe` |
| Static HTML report | `.\gradlew.bat allureReport` | `./gradlew allureReport` |
| Tests, then report in any case | `.\scripts\run-tests-and-allure.ps1` | - |

The static report is written to `build/reports/allure-report/index.html`. Stop `allureServe` with **Ctrl+C**.

## Configuration

Service URLs come from [`config.properties`](src/test/resources/config.properties). Each one can be overridden by a system property or an environment variable, in this order of priority:

| System property | Environment variable | Default |
|-----------------|----------------------|---------|
| `server.base.url` | `SERVER_BASE_URL` | http://localhost:8082 |
| `mission.base.url` | `MISSION_BASE_URL` | http://localhost:8083 |
| `telemetry.base.url` | `TELEMETRY_BASE_URL` | http://localhost:8084 |

Example:

```powershell
$env:SERVER_BASE_URL = "http://staging-host:8082"
.\gradlew.bat test
```

## Allure report

![Allure report](png/allure-report.png)

*The screenshot was taken before the suite was translated to English and the negative tests were added, so names and counts differ from the current run.*

**Test names.** Each test shows its `@DisplayName`, which is the endpoint under test, for example `GET /api/crud/satellites/{id}` or `GET /api/crud/satellites/{id} - 404 for an unknown id`.

**Behaviors.** Test classes are grouped with `@Epic` and `@Feature`, so the Behaviors tab shows which part of the API failed:

| Epic | Features | Classes |
|------|----------|---------|
| Server | Space operations, CRUD constellations, CRUD satellites, CRUD energy systems, CRUD satellite states | `SpaceOperationApiTest`, `ConstellationCrudApiTest`, `SatelliteCrudApiTest`, `EnergySystemCrudApiTest`, `SatelliteStateCrudApiTest` |
| Mission service | Gateway | `RemoteOverviewApiTest` |
| Telemetry service | Registry | `KnownSatellitesApiTest` |

**Failure details.** `BaseApiTest` registers the `AllureRestAssured` filter once per run, so every failed test carries:

| What you see | Where it comes from |
|--------------|---------------------|
| Error message | JUnit / REST Assured assertion, e.g. `JSON path id doesn't match` |
| Stack trace | Down to the line in the test class or `TestData` |
| Request attachment | URL, headers, JSON body |
| Response attachment | Status code and response body |

That is usually enough to tell a wrong status from a broken contract without rerunning under a debugger.

**Allure 3.** The project runs on Allure 2. If you need to move to Allure 3, see the [migration guide](docs/allure-3-migration.md).

## API coverage

<details>
<summary><b>Positive tests: 25 endpoints</b></summary>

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
| 24 | GET | `/api/remote/overview` (mission-service) | `RemoteOverviewApiTest` |
| 25 | GET | `/api/telemetry/known-satellites` (telemetry-service) | `KnownSatellitesApiTest` |

`...` stands for `/api/constellations/{constellationName}/satellites/{satelliteName}`.

</details>

<details>
<summary><b>Negative tests: 8 cases</b></summary>

| Method | Path | Case | Expected |
|--------|------|------|----------|
| GET | `/api/constellations/{name}` | Unknown constellation | 404 |
| POST | `.../activate` | Unknown satellite | 404 |
| POST | `.../photo` | Communication satellite | 400 |
| GET | `/api/crud/constellations/{name}` | Unknown constellation | 404 |
| POST | `/api/crud/constellations` | Blank name | 400 |
| POST | `/api/crud/constellations` | Duplicate name | 409 |
| GET | `/api/crud/satellites/{id}` | Unknown id | 404 |
| PATCH | `/api/crud/energy-systems/{id}` | Battery level above 1.0 | 400 |

</details>

## Test design

The full criteria are in [API testing criteria (POC)](docs/api-testing-criteria.md), and the test lifecycle diagram is in [Architecture](docs/architecture.md#test-lifecycle). In short:

- **One endpoint per test.** Each test checks one target call; any data it needs is created in the same method.
- **No shared state changes.** Tests that activate satellites, run missions, take photos or send data work on their own temporary constellation, never on the `RU Basic` seed.
- **Unique names.** Temporary data is named `<Prefix>-<8 hex chars>`, so parallel or repeated runs do not collide.
- **Cleanup that never hides a failure.** Temporary constellations are deleted in `finally` without asserting the status, so the report shows the real failure, not a cleanup error.
- **Waiting for async events.** `known-satellites` is filled from Kafka through the server outbox, so its test polls the telemetry service with Awaitility for up to 30 seconds.

## Project structure

```text
src/test/java/com/satellite/api
├── config
│   └── TestConfig.java            # service URLs: system property -> env variable -> config.properties
├── support
│   ├── ApiPaths.java              # endpoint paths and seed data names
│   ├── BaseApiTest.java           # Allure filter and REST Assured logging
│   ├── JsonBodies.java            # request bodies
│   ├── SatelliteIds.java          # ids returned when a satellite is created
│   └── TestData.java              # create / activate / clean up test data
└── tests
    ├── mission                    # mission-service
    ├── server                     # server: space operations and CRUD
    └── telemetry                  # telemetry-service
```

## Tech stack

| Tool | Version | Used for |
|------|---------|----------|
| Java | 21 | Language |
| Gradle (Groovy DSL) | 8.14 | Build |
| JUnit 5 | 5.11.4 | Test runner |
| REST Assured | 5.5.0 | HTTP calls and assertions |
| Awaitility | 4.2.2 | Waiting for asynchronous updates |
| Allure | 2.34.0 adapters, 2.42.0 commandline | Reporting |

## Troubleshooting

| Symptom | Cause |
|---------|-------|
| `Connection refused` | docker compose or one of the services is not running |
| 404 on `RU Basic` | The server has not created the seed yet; restart `server` |
| Mission test fails | mission-service cannot reach the server (`SERVER_URL`) |
| `known-satellites` test times out | Kafka or the telemetry-service consumer is not running, or the outbox relay is stuck |
| Many tests fail | Check all three ports, 8082-8084 |
