# AGENTS.md

Guidance for AI coding agents working in this repository. Read this first to be productive without re-discovering the setup.

## What this project is

A **Playwright (Java) test-automation project** targeting the OrangeHRM demo app. It is currently a skeleton: the `src/test/java` packages exist but are empty, ready for page objects, drivers, tests, and utilities to be added.

- Language/level: **Java 21** (set in `pom.xml` via `maven-compiler-plugin`).
- Build tool: **Maven** (`pom.xml` at repo root).
- Test stack: **JUnit 5** (Jupiter), **AssertJ** assertions, **Playwright** for browser automation.
- Reporting: **Allure** (`allure-maven` bound to the `verify` phase).
- App under test: `https://opensource-demo.orangehrmlive.com/` (see `src/test/resources/environments.yaml`).

## Build & test commands

Run from the repo root:

- Compile: `mvn compile`
- Run all tests: `mvn test`
- Run tests + Allure report: `mvn test` (the `allure-maven` `report` goal is bound to the `test` phase, so the report is generated automatically at `target/site/allure-report/index.html`)
- **View the Allure report**: the report is generated in single-file mode (`singleFile=true`), so all assets are inlined into `index.html`. Open `target/site/allure-report/index.html` directly in a browser — no web server needed.
- **Finding graphs/charts**: Allure 3 splits the report into sections. The charts (status dynamics, severity, durations, distributions) are NOT on the main report page — click the **"Report" dropdown in the header** and select **"Graphs"** or **"Timeline"** (URL hash `#charts` / `#timeline`).
- Run a single test class: `mvn test -Dtest=ClassName`
- Run a single test method: `mvn test -Dtest=ClassName#methodName`
- Run tests by JUnit 5 tag: `mvn test -Dgroups=Sanity` or `mvn test -Dgroups="Sanity,Regression"` (tags come from `@Tag` on the test methods; Surefire `<groups>${groups}</groups>` passes the filter to the JUnit Platform). Combine with a class: `mvn test -Dtest=LoginTest -Dgroups=Sanity`
- Select an environment profile: `mvn test -Denv=qa` (options: `dev`, `qa`, `sit`; default `dev` — the property propagates to the test JVM via `EnvironmentLoader`)
- Run headless (no browser window): add `-Dheadless=true`
- Parallel execution: enabled via `src/test/resources/junit-platform.properties`. Test classes run concurrently using JUnit Jupiter dynamic parallel execution (factor=2). Resources are locked per-thread to keep Playwright sessions isolated.
- Playwright Trace: captured on every test via `context.tracing().start(...)`. On failure, the trace is saved to `target/traces/<test-name>.zip` and attached to the Allure report as "Playwright trace".

Playwright needs its browsers installed before first run: `mvn exec:java -e -D exec.mainClass=com.microsoft.playwright.CLI -D exec.args="install"` (or `playwright install`).

## Architecture & package layout

All code lives under `src/test/java` (there is no `src/main` code yet). The package structure encodes the standard layered test-automation pattern — keep new code in the matching layer:

- `common/` — shared constants, config loading, cross-cutting helpers.
- `drivermanager/` — Playwright browser/page lifecycle setup and teardown.
- `pages/` — Page Object classes (one per app page/screen).
- `testcases/` — JUnit 5 test classes that exercise the app.
- `utilities/` — reusable helpers (config readers, wait helpers, data, etc.).

Respect these boundaries: tests call page objects; page objects use utilities/driver; avoid browser logic leaking into `testcases`.

## Environment configuration

`src/test/resources/environments.yaml` defines `dev`, `qa`, and `sit` profiles, each with `url`, `username`, `password`. When adding config-driven behavior, read from this file rather than hardcoding URLs/credentials. Note: it is YAML but no YAML parser is declared in `pom.xml` yet — add a dependency (e.g. SnakeYAML) if you introduce YAML loading.

## Conventions & pitfalls

- Tests use **JUnit 5** (Jupiter API) with **AssertJ** for assertions — do not mix in JUnit 4 (`junit:junit` is present but the Jupiter API is the intended runner).
- All test-stack dependencies are scoped `test`; keep production code out of `src/main` unless the project's purpose changes.
- Credentials in `environments.yaml` are for a public demo site — do not treat them as secrets, but do not commit real credentials.
- When generating Allure results, run `mvn verify` (not just `mvn test`) so the report phase executes.