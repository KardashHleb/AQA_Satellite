# API Testing Criteria (Proof of Concept)

This document is a proof of concept for the API test approach in this project: what we test, what each test must check, when a run counts as passed, and what is planned next. It is a training project, but the criteria follow the same structure as a test strategy for a real service.

Back to the [README](../README.md).

## Contents

- [Goal](#goal)
- [Scope](#scope)
- [Test types](#test-types)
- [What every API check verifies](#what-every-api-check-verifies)
- [Test design rules](#test-design-rules)
- [Test data](#test-data)
- [Entry criteria](#entry-criteria)
- [Exit criteria](#exit-criteria)
- [Definition of Done for a new test](#definition-of-done-for-a-new-test)
- [Reporting and failure analysis](#reporting-and-failure-analysis)
- [Coverage metrics](#coverage-metrics)
- [Risks and limitations](#risks-and-limitations)
- [Roadmap](#roadmap)

## Goal

Show that the public HTTP API of satellite-manager:

1. responds on every documented endpoint with the expected status code;
2. returns data that matches the request (names, ids, changed fields);
3. rejects invalid requests with the correct error code instead of a 500;
4. delivers changes to other services (server -> Kafka -> telemetry-service);

and that this can be checked automatically, repeatably and without manual cleanup.

## Scope

| In scope | Out of scope |
|----------|--------------|
| HTTP API of server, mission-service, telemetry-service | UI and console menu |
| Positive and negative functional checks | Load and performance (covered by k6 in satellite-manager) |
| Error codes 400, 404, 409 | Security testing (auth, injection, rate limits) |
| Asynchronous delivery to telemetry-service, observed through its API | Reading PostgreSQL, Redis or Kafka directly |
| Cleanup of all data a test creates | gRPC telemetry stream |

The approach is **black-box**: tests know only the API contract, not the implementation.

## Test types

| Type | Purpose | Example | Status |
|------|---------|---------|--------|
| Positive functional | The endpoint does what it should for valid input | `POST /api/crud/satellites` returns 201 and the satellite name | Done (25) |
| Negative functional | Invalid input or a missing resource gives the right error | Battery level 1.5 returns 400 | Done (8) |
| Integration (async) | A change reaches another service | A new satellite appears in `known-satellites` | Done (1) |
| Smoke | Fast "is the environment alive" check before the full run | `/actuator/health` on all three services | Planned |
| Contract (schema) | Response structure matches the agreed schema | JSON Schema validation of `Satellite` | Planned |

## What every API check verifies

Each test checks the target call against these criteria. The "Now" column shows what the current suite checks.

| # | Criterion | How it is checked | Now |
|---|-----------|-------------------|-----|
| 1 | **Status code** | `statusCode(200 / 201 / 204 / 400 / 404 / 409)` | Yes, every test |
| 2 | **Key response fields** | Hamcrest matchers on JSON paths: `name`, `id`, `constellationName`, `batteryLevel`, `active` | Yes, where the response has a body |
| 3 | **Data matches the request** | The value sent equals the value returned (name, battery level, state) | Yes |
| 4 | **Response message** | Text responses contain the expected message, e.g. `Photo taken by satellite <name>` | Yes, for space operations |
| 5 | **Error handling** | Wrong input gives 4xx, not 500; the error text names the problem where the API provides it | Yes, 8 negative tests |
| 6 | **Side effects across services** | The change is visible through another service's API within a time limit | Yes, telemetry |
| 7 | **Content type** | `Content-Type: application/json` on JSON endpoints | Planned |
| 8 | **Response schema** | JSON Schema for each DTO | Planned |
| 9 | **Response time** | Upper limit per request, e.g. 2 s, to catch hangs (not load testing) | Planned |

## Test design rules

| Rule | Why | How it is done |
|------|-----|----------------|
| One endpoint per test | A failure points to one endpoint | One target call; setup calls go through `TestData` |
| Independent tests | Any test can run alone, in any order | Each test creates its own data |
| Shared data is read-only | Repeated runs behave the same | State-changing tests never use the `RU Basic` seed |
| Unique names | No collisions between runs or parallel tests | `<Prefix>-<8 hex chars>` from a UUID |
| Guaranteed cleanup | No leftovers in the environment | Delete in `finally` |
| Cleanup never hides the failure | The report shows the real cause | Cleanup does not assert the status |
| No fixed sleeps | Fast when the system is fast, stable when it is slow | Awaitility polling with a timeout |
| Readable names | The report reads like an API checklist | `@DisplayName` = method + path (+ case for negatives) |
| Grouping by area | It is clear which API block failed | `@Epic` = service, `@Feature` = API area |

## Test data

| Data | Source | Allowed use |
|------|--------|-------------|
| `RU Basic` seed (`Imager-1`, `Comm-1`, ...) | Created by the server on first start | Read-only checks and negative checks that fail before any change |
| Temporary constellations and satellites | Created by the test through the CRUD API | Anything; deleted in `finally` |
| Missing resources | Random unique name or `Long.MAX_VALUE` id | 404 checks |

## Entry criteria

A test run starts only when:

- [ ] satellite-manager is running (`docker compose up`)
- [ ] all three services answer `UP` on `/actuator/health`
- [ ] the `RU Basic` seed exists
- [ ] service URLs point to the right environment (see [Configuration](../README.md#configuration))

## Exit criteria

A run is **passed** when:

- [ ] all tests are green
- [ ] no temporary data is left (no constellations with test prefixes)
- [ ] the Allure report is generated

A run is **failed** when any test fails. Every failure must be classified before the run is closed:

| Class | Meaning | Action |
|-------|---------|--------|
| Product bug | The API behaves differently from its contract | Report a bug in satellite-manager |
| Test bug | The test or its data is wrong | Fix the test |
| Environment | Service down, Kafka not ready, timeout | Fix the environment and rerun |

## Definition of Done for a new test

- [ ] Checks one target endpoint and the criteria from [What every API check verifies](#what-every-api-check-verifies) that apply
- [ ] Has `@DisplayName` with method and path, and `@Epic` / `@Feature` on the class
- [ ] Creates its own data with unique names; touches the seed only for reading
- [ ] Deletes everything it created in `finally`
- [ ] Uses `ApiPaths`, `JsonBodies` and `TestData` instead of inline paths and JSON
- [ ] Passes alone and in the full run, twice in a row
- [ ] README coverage tables updated

## Reporting and failure analysis

Allure is the single report. For every failed test it shows the assertion message, the stack trace, and the request and response of every call. The goal is to classify a failure from the report alone, without rerunning it under a debugger.

## Coverage metrics

| Metric | Value |
|--------|-------|
| Endpoints covered | 25 of 25 (100%) |
| Positive tests | 25 |
| Negative tests | 8 |
| Endpoints with at least one negative test | 7 of 25 |
| Async integration checks | 1 |

## Risks and limitations

| Risk | Impact | Mitigation |
|------|--------|------------|
| No CI pipeline | Tests run only by hand; regressions can slip in | Planned: GitHub Actions with docker compose |
| Shared environment | Other users can change the seed | Seed is read-only in tests; state changes use temporary data |
| Async timing | `known-satellites` may time out on a slow machine | 30 s timeout; timeout is a single constant |
| No schema checks | A new or renamed field may go unnoticed | Planned: JSON Schema validation |
| Seed dependency | Read-only tests fail if the seed is missing | Entry criteria check the seed |
| Error texts in assertions | A reworded message breaks a test | Messages are checked only where they are part of the API response |

## Roadmap

| Step | What it adds |
|------|--------------|
| Smoke tag and health checks | Fast fail when the environment is down |
| JSON Schema validation | Contract checks for every DTO |
| Content type and response time checks | Criteria 7 and 9 |
| Boundary tests | Battery level 0.0 / 1.0 / -0.1, empty and very long names |
| More negative tests | At least one per endpoint |
| CI pipeline | Run on every pull request against docker compose |
| Allure 3 | See the [migration guide](allure-3-migration.md) |
