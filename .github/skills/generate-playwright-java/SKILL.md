---
name: generate-playwright-java
description: 'Generate Playwright Java automation code for this project following its conventions: Page Factory page objects, JUnit 5 tests, Allure reports with screenshots and API request/response attachments, SLF4J logging, Playwright assertions for elements and AssertJ for everything else. Use when creating page objects, writing UI or API test cases, adding driver manager or utility classes, or scaffolding new tests.'
argument-hint: 'Describe what to generate, e.g. "LoginPage with login tests" or "Employee search API test"'
---

# Generate Playwright Java Automation Code

Generates convention-compliant test-automation code for this repository (OrangeHRM demo app, Playwright + JUnit 5 + AssertJ + Allure + SLF4J).

Read [AGENTS.md](../../AGENTS.md) first for build commands and the package layout.

## When to Use

- "create a page object", "generate LoginPage", "page factory for ..."
- "write a test case for login", "add a UI test", "add an API test"
- "add Allure screenshot", "attach api request/response", "add SLF4J logging"

## Non-Negotiable Conventions

| Topic | Rule |
|-------|------|
| Element assertions | Playwright assertions only: `PlaywrightAssertions.assertThat(locator)` |
| Other assertions | AssertJ only (API status, response data, strings, collections) |
| Logging | SLF4J `LoggerFactory.getLogger(...)` in every class; log test start/end, page actions, API calls |
| Allure | `@Epic`/`@Feature`/`@Story`/`@Severity` + `Allure.step`; screenshot at key steps and on failure; API request/response attached |
| Page Factory | `@FindBy` annotation + reflection-based init in `BasePage` (Playwright has no built-in PageFactory) |
| Java level | 21 — use records, text blocks, switch expressions |
| Waits | Never `Thread.sleep`; rely on Playwright auto-waiting + retrying assertions |

## Procedure

### 1. Verify pom.xml dependencies

Generated code needs dependencies not yet declared in `pom.xml`. Add the snippets from [pom-snippets.xml](./assets/pom-snippets.xml):

- `allure-junit5` — Allure annotations, steps, and attachments (the pom only has the report plugin)
- `junit-jupiter-engine` — without it Surefire never discovers JUnit 5 tests (pom only declares the api)
- `logback-classic` — `slf4j-api` alone produces no log output
- `snakeyaml` — parsing `environments.yaml`

### 2. Generate page objects (Page Factory pattern)

Copy [PageFactoryTemplate.java](./assets/PageFactoryTemplate.java) and split the classes into files as noted in its header comment.

- One class per page, name suffix `Page`, in `pages/`
- Declare locators as `@FindBy("strategy=expression")` fields of type `Locator`
- Strategies: `css`, `xpath`, `text`, `placeholder`, `label`, `role` (syntax: `role=button[name="Login"]`); a bare value (no `=`) is treated as CSS
- Prefer `role`/`text`/`placeholder` over brittle CSS/XPath
- Page methods perform actions, log them with SLF4J, and return data, `Locator`s, or other page objects for fluent navigation

### 3. Generate the test infrastructure + test cases

Copy [TestCaseTemplate.java](./assets/TestCaseTemplate.java) and split per its header:

| Artifact | Destination |
|----------|-------------|
| `Environment` record + `EnvironmentLoader` | `utilities/` (reads `environments.yaml`, profile from `-Denv=dev|qa|sit`) |
| `BaseTest` | `testcases/` (Playwright lifecycle in `@BeforeEach`/`@AfterEach`, headless via `-Dheadless=true`) |
| `ScreenshotSource` + `FailureScreenshotExtension` | `drivermanager/` (attaches screenshot to Allure on test failure) |
| `XxxTest` | `testcases/` |

Test case rules:

- Annotate class with `@Epic`/`@Feature`, methods with `@Story`/`@Severity`
- Wrap logical blocks in `Allure.step(...)`; attach a screenshot after navigation and key transitions
- Element checks (visible, enabled, text content, count) → `PlaywrightAssertions.assertThat(locator)`
- Everything else → AssertJ
- Log TC start and end with the test method name

### 4. Add API calls (request/response capture)

- Use [ApiClient.java](./assets/ApiClient.java) — wraps `APIRequestContext`, logs every request/response via SLF4J, and attaches the full exchange to Allure
- Obtain a context with `page.request()` (shares browser cookies) or standalone: `playwright.request().newContext(new APIRequest.NewContextOptions().setBaseURL(env.url()))`
- JSON bodies as Java text blocks; assert status with AssertJ, element/payload with AssertJ

### 5. Verify

```bash
mvn test-compile
mvn test -Dtest=LoginTest -Dheadless=true -Denv=qa   # env propagates to the test JVM
mvn test -Dgroups=Sanity                              # only @Tag("Sanity") tests
mvn test -Dgroups="Sanity,Regression" -Dheadless=true # multiple tags (OR)
# The Allure HTML report is generated AUTOMATICALLY by the test phase
# (allure-maven report goal) at target/site/allure-report/index.html
```

Pitfalls hit in practice:

- `environments.yaml` must use spaces only (SnakeYAML rejects TAB indentation)
- JUnit 6 needs `junit-platform-launcher` pinned in `pom.xml` or Surefire finds no tests
- JUnit runs `AfterTestExecutionCallback` AFTER `@AfterEach` — keep the browser open until the failure-screenshot extension runs (the extension closes it)
- The allure-maven plugin defaults the report to `target/site/allure-maven-plugin`; this project overrides `<reportDirectory>` to `target/site/allure-report` and enables `<singleFile>true</singleFile>`
- The report is self-contained: open `target/site/allure-report/index.html` directly (file://) — no web server required. Allure 3 multi-file reports show an endless loading spinner over file://, hence the single-file mode
- Charts are in a separate section: click the "Report" dropdown in the header → "Graphs"/"Timeline" (`#charts`/`#timeline`). The main page only shows the success-rate donut + results

## Completion Checklist

- [ ] No `Thread.sleep` or hardcoded waits
- [ ] Element assertions via `PlaywrightAssertions`; data assertions via AssertJ
- [ ] Every class logs via SLF4J; tests log TC start/end
- [ ] Allure annotations on class and method; `Allure.step` around logical blocks
- [ ] Screenshot on failure + at key transitions
- [ ] API calls go through `ApiClient` so request/response are logged and attached
- [ ] Locators prefer `role`/`text`/`placeholder`
- [ ] Compiles with `mvn test-compile`

## Templates

- [PageFactoryTemplate.java](./assets/PageFactoryTemplate.java) — `@FindBy`, `BasePage`, example `LoginPage`
- [TestCaseTemplate.java](./assets/TestCaseTemplate.java) — environment loading, `BaseTest`, failure-screenshot extension, example `LoginTest`
- [AllureUtils.java](./assets/AllureUtils.java) — screenshot and API exchange attachments
- [ApiClient.java](./assets/ApiClient.java) — logging API wrapper
- [pom-snippets.xml](./assets/pom-snippets.xml) — dependencies to add to `pom.xml`
