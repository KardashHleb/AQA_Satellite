# Architecture

Diagrams of how the test suite is built and how it reaches satellite-manager. Back to the [README](../README.md).

## Contents

- [System under test](#system-under-test)
- [Code layers](#code-layers)
- [Test lifecycle](#test-lifecycle)
- [Async check: known satellites](#async-check-known-satellites)
- [Configuration lookup](#configuration-lookup)

## System under test

The tests run outside satellite-manager and reach its services over HTTP only. They do not read the database or Kafka directly.

```mermaid
flowchart LR
    tests["AQA Satellite<br/>JUnit 5 + REST Assured"]

    subgraph sm["satellite-manager (docker compose)"]
        server["server<br/>:8082"]
        mission["mission-service<br/>:8083"]
        telemetry["telemetry-service<br/>:8084"]
        kafka[("Kafka")]
        db[("PostgreSQL")]
    end

    tests -- HTTP --> server
    tests -- HTTP --> mission
    tests -- HTTP --> telemetry
    mission -- proxies overview --> server
    server --> db
    server -- satellite events --> kafka
    kafka --> telemetry
```

| Service | Port | What the tests cover |
|---------|------|----------------------|
| server | 8082 | Space operations and CRUD for constellations, satellites, energy systems, satellite states |
| mission-service | 8083 | Gateway that proxies the server overview |
| telemetry-service | 8084 | Registry of satellites learned from Kafka events |

## Code layers

Test classes describe only the scenario. Paths, request bodies, test data and configuration live in support classes.

```mermaid
flowchart TB
    subgraph tests["tests"]
        server_tests["server/*ApiTest"]
        mission_tests["mission/RemoteOverviewApiTest"]
        telemetry_tests["telemetry/KnownSatellitesApiTest"]
    end

    subgraph support["support"]
        base["BaseApiTest<br/>Allure filter, logging on failure"]
        data["TestData<br/>create, activate, clean up"]
        bodies["JsonBodies<br/>request bodies"]
        paths["ApiPaths<br/>endpoints, seed names"]
    end

    config["config/TestConfig<br/>service URLs"]
    ra["REST Assured"]
    allure["Allure results<br/>build/allure-results"]

    tests --> base
    tests --> data
    tests --> bodies
    tests --> paths
    tests --> config
    data --> bodies
    data --> paths
    base --> ra
    tests --> ra
    ra -- request / response attachments --> allure
```

## Test lifecycle

Every test that needs data follows the same pattern: create temporary data, call the endpoint under test, assert, and always clean up.

```mermaid
sequenceDiagram
    autonumber
    participant T as Test
    participant D as TestData
    participant S as server

    T->>T: Generate unique name, e.g. Prefix-1a2b3c4d
    rect rgba(127, 127, 127, 0.1)
        note over T,S: try
        T->>D: createConstellation / createImagingSatellite
        D->>S: POST /api/crud/...
        S-->>D: 201 + ids
        T->>S: Call under test
        S-->>T: Response
        T->>T: Assert status and body
    end
    rect rgba(127, 127, 127, 0.1)
        note over T,S: finally
        T->>D: deleteConstellationQuietly
        D->>S: DELETE /api/crud/constellations/{name}
        note right of D: Status is not asserted, so cleanup never hides the real failure
    end
```

## Async check: known satellites

The telemetry service learns about satellites asynchronously, so the test polls instead of checking once.

```mermaid
sequenceDiagram
    autonumber
    participant T as Test
    participant S as server
    participant O as Outbox relay
    participant K as Kafka
    participant TS as telemetry-service

    T->>S: POST /api/crud/constellations
    T->>S: POST /api/crud/satellites
    S->>S: Save satellite and outbox event in one transaction
    loop every 5 s
        O->>K: Publish pending events
    end
    K->>TS: Satellite created event
    TS->>TS: Add to registry

    loop every 2 s, up to 30 s (Awaitility)
        T->>TS: GET /api/telemetry/known-satellites
        TS-->>T: Map of constellation to satellite names
    end
    T->>S: DELETE constellation (finally)
```

## Configuration lookup

`TestConfig` resolves each service URL in this order:

```mermaid
flowchart LR
    key["server.base.url"] --> sys{"System property set?"}
    sys -- yes --> use_sys["Use -Dserver.base.url"]
    sys -- no --> env{"Env variable set?"}
    env -- yes --> use_env["Use SERVER_BASE_URL"]
    env -- no --> use_file["Use config.properties"]
```
