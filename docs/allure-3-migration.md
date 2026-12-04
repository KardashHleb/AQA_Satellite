# Migrating from Allure 2 to Allure 3

This guide describes how to move this project's report from Allure Report 2 to Allure Report 3 if it is ever needed. It is a plan, not a change that has been made: the project still runs on Allure 2.

Back to the [README](../README.md).

## Contents

- [What changes and what does not](#what-changes-and-what-does-not)
- [Current setup](#current-setup)
- [Option A: Gradle plugin (recommended)](#option-a-gradle-plugin-recommended)
- [Option B: standalone Allure 3 CLI](#option-b-standalone-allure-3-cli)
- [Report configuration (allurerc)](#report-configuration-allurerc)
- [Differences to expect in the report](#differences-to-expect-in-the-report)
- [Optional: Allure Java 3 adapters](#optional-allure-java-3-adapters)
- [Rollback](#rollback)
- [Checklist](#checklist)
- [Sources](#sources)

## What changes and what does not

Allure 3 replaces only the **report generator** (the CLI that turns raw results into HTML). The test-side adapters write the same result files for Allure 2 and Allure 3.

| Part | Changes? |
|------|----------|
| Test code (`@Epic`, `@Feature`, `@DisplayName`, REST Assured calls) | No |
| Java adapters `allure-junit5`, `allure-rest-assured` 2.x | No |
| Raw results in `build/allure-results` | No |
| Gradle plugin version and Allure version in `build.gradle` | Yes |
| Report generator (Java CLI -> Node.js CLI) | Yes |
| Report UI, history, categories, report output folder | Yes |

## Current setup

```groovy
plugins {
    id 'java'
    id 'io.qameta.allure' version '2.12.0'
}

allure {
    version = '2.42.0'
    adapter {
        autoconfigure.set(true)
        aspectjVersion.set('1.9.22')
    }
}
```

Adapters: `allure-junit5` and `allure-rest-assured` 2.34.0. Tasks: `allureServe`, `allureReport`. The project has no `categories.json`, no history setup and no `allurerc` file.

## Option A: Gradle plugin (recommended)

The Allure Gradle plugin 4.x supports both Allure 2 and Allure 3 and picks one by the version string. No Node.js installation is needed: the plugin downloads a private Node.js runtime on first use and caches it in Gradle.

**Requirements:** Gradle 8.11+ and Java 17+. This project uses Gradle 8.14 and Java 21, so both are met.

### Step 1. Upgrade the plugin

```groovy
plugins {
    id 'java'
    id 'io.qameta.allure' version '4.3.0'
}
```

Check the latest version on the [Gradle Plugin Portal](https://plugins.gradle.org/plugin/io.qameta.allure) before pinning it. Plugin 2.x to 4.x is a major upgrade, so run the build once **with the Allure 2 version still set** (`version = '2.42.0'`) and make sure the report still works before switching to Allure 3.

### Step 2. Switch the report to Allure 3

The rule from the plugin docs: a version whose major number is 3 or higher selects Allure 3, and 2 or lower selects Allure 2. Without a version, the plugin uses its default Allure 3 version (3.16.1 at the time of writing).

```groovy
allure {
    version = '3.16.1'
    adapter {
        autoconfigure.set(true)
        aspectjVersion.set('1.9.22')
    }
}
```

The adapter dependencies stay as they are:

```groovy
testImplementation 'io.qameta.allure:allure-junit5:2.34.0'
testImplementation 'io.qameta.allure:allure-rest-assured:2.34.0'
```

`autoconfigure` detects JUnit 5 by itself. REST Assured is not in the plugin's list of auto-detected frameworks, so keep its dependency explicit.

### Step 3. Run it

The task names do not change:

```powershell
.\gradlew.bat clean test allureServe --continue
```

```powershell
.\gradlew.bat allureReport
```

Useful task options from the plugin docs:

| Option | Meaning |
|--------|---------|
| `--depends-on-tests` | Run the tests before building the report |
| `--config-file=allurerc.json` | Use an Allure 3 config file (Allure 3 only) |
| `--single-file=true` | Build the report as one HTML file |
| `--report-dir=build/my-report` | Write the report to another folder |
| `--clean` | Clean the report folder first |
| `--port=8080` | Port for `allureServe` (`--host` is not supported for Allure 3) |

### Step 4. Update the paths

With plugin 4.x the report is written to a subfolder named after the task:

| | Allure 2 (plugin 2.12.0) | Allure 3 (plugin 4.x) |
|---|---|---|
| Raw results | `build/allure-results` | `build/allure-results` |
| HTML report | `build/reports/allure-report/index.html` | `build/reports/allure-report/allureReport/index.html` |

Update the README and any CI step that publishes the report folder. `scripts/run-tests-and-allure.ps1` calls only `test` and `allureServe`, so it needs no changes.

## Option B: standalone Allure 3 CLI

Use this to try Allure 3 on existing results without touching `build.gradle`, or in CI where Node.js is already available.

**Requirements:** Node.js installed. The Allure 3 CLI is the npm package `allure`.

```powershell
npm install -g allure
allure --version
```

Generate and open a report from the results Gradle already produced:

```powershell
.\gradlew.bat clean test --continue
allure generate build/allure-results
allure open
```

Or let Allure 3 run the tests and build the report in one step:

```powershell
allure run -- .\gradlew.bat clean test
```

`allure run --rerun 3 -- <command>` reruns failed tests up to 3 times.

**Conflict with Allure 2.** If Allure 2 is also installed globally, both commands are called `allure`. Use a shell alias for one of them, or use `npx allure` from a local install (`npm install -D allure`).

**Global vs local install.** A global install can read only static configs (`allurerc.json`, `allurerc.yaml`). JavaScript configs (`allurerc.mjs` with `defineConfig`) need Allure 3 installed locally in the project.

## Report configuration (allurerc)

Allure 2 needs no config file. Allure 3 reads one from the working directory, in this order: `allurerc.js`, `.mjs`, `.cjs`, `.ts`, `.mts`, `.cts`, `.json`, `.yaml`, `.yml`. A static JSON file is the safest choice for this project, because it works with both the Gradle plugin and a global CLI.

Example `allurerc.json` for this project:

```json
{
  "name": "AQA Satellite",
  "output": "./build/reports/allure-report",
  "historyPath": "./build/allure-history/history.jsonl",
  "plugins": {
    "awesome": {
      "options": {
        "reportName": "AQA Satellite",
        "reportLanguage": "en",
        "singleFile": false
      }
    }
  }
}
```

Pass it to the Gradle plugin with `--config-file=allurerc.json`, or set it permanently:

```groovy
allure {
    report {
        configFile.set(layout.projectDirectory.file('allurerc.json'))
    }
}
```

With `configFile` set, the plugin passes its own `--output`, which overrides `output` in the config.

**History.** Allure 2 kept history in a folder that had to be copied into the results before each run. Allure 3 keeps it in one JSONL file set by `historyPath`. The file must survive between runs, so put it outside `build/` (which `clean` deletes) or cache it in CI. An old Allure 2 history folder is not carried over.

**Categories.** This project has none. If they are added later, they go into the config, not into `categories.json`, which Allure 3 ignores. Field mapping:

| Allure 2 `categories.json` | Allure 3 `categories.rules[]` |
|----------------------------|-------------------------------|
| `name` | `name` |
| `matchedStatuses` | `matchers.statuses` |
| `messageRegex` | `matchers.message` |
| `traceRegex` | `matchers.trace` |
| `flaky` | `matchers.flaky` |

Allure 3 has two built-in categories: "Product errors" (failed tests) and "Test errors" (broken tests).

## Differences to expect in the report

| Topic | Allure 2 | Allure 3 |
|-------|----------|----------|
| UI | Classic report | "Awesome" report by default (other plugins: `classic`, `allure2`, `dashboard`, `csv`, `log`) |
| Test tree | Behaviors, Suites, Packages and Categories tabs | One default hierarchy; other groupings come from the config |
| Timeline and charts | Separate tabs | Click "Report" in the top-left corner |
| History | Folder copied into results | JSONL file (`historyPath`) |
| New features | - | Environments, quality gate, performance metrics, rerun of failed tests |

**Behaviors (Epic -> Feature).** The README relies on the Behaviors tab to show which part of the API failed. In Allure 3 this grouping is not shown by default. After migrating, check how the Awesome plugin groups tests and configure grouping by `epic` and `feature` if needed (see the Awesome plugin options in the [configuration docs](https://allurereport.org/docs/v3/configure/)).

Request and response attachments from `allure-rest-assured`, `@DisplayName` names and stack traces are part of the raw results, so they appear in Allure 3 as well.

## Optional: Allure Java 3 adapters

Allure Java 3 is a separate, later step and is **not needed** for Allure Report 3: the 2.x adapters work with it. If you decide to move later, the Gradle plugin can switch the adapter version:

```groovy
allure {
    adapter {
        allureJavaVersion.set('3.0.0')
    }
}
```

Allure Java 3 needs Java 17+. Its module names may differ from 2.x, so check the [Allure Java 3 migration guide](https://allurereport.org/docs/guides/allure-java-3-migration/) for the JUnit 5 and REST Assured modules before changing the explicit dependencies.

## Rollback

With plugin 4.x, set the Allure 2 version back and remove the config file reference:

```groovy
allure {
    version = '2.42.0'
}
```

Notes for Allure 2 under plugin 4.x: `configFile` is not supported (Allure 2 uses `categoriesFile`, auto-detected from `src/test/resources`), and the report still goes to the task subfolder. To return fully to the current state, also set the plugin back to `2.12.0`.

## Checklist

- [ ] Plugin upgraded to 4.x; report still builds with `version = '2.42.0'`
- [ ] `version` set to 3.x (or removed to use the plugin default)
- [ ] `.\gradlew.bat clean test allureServe --continue` opens an Allure 3 report
- [ ] All tests appear with their `@DisplayName` and request/response attachments
- [ ] Grouping by Epic and Feature checked and configured if needed
- [ ] `allurerc.json` added if history, categories or a custom report name are needed
- [ ] History file kept outside `build/` or cached in CI
- [ ] README paths updated (`build/reports/allure-report/allureReport/index.html`)
- [ ] README screenshot replaced with an Allure 3 report

## Sources

- [Allure 3: migrate from Allure 2](https://allurereport.org/docs/v3/migrate/)
- [Allure 3: install](https://allurereport.org/docs/v3/install/)
- [Allure 3: configure](https://allurereport.org/docs/v3/configure/)
- [Allure Gradle plugin](https://allurereport.org/docs/integrations-gradle/)
- [Allure Java 3 migration guide](https://allurereport.org/docs/guides/allure-java-3-migration/)

Versions in this guide (plugin 4.3.0, Allure 3.16.1) are taken from the documentation as of December 2026; check for newer releases before migrating.
