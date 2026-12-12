---
description: "Use when creating or modifying page object classes under src/test/java/pages. Enforces the project's Playwright Page Factory conventions: @FindBy locators, BasePage inheritance, SLF4J logging, Playwright auto-waiting, and Java 21 style."
name: "Page Factory Conventions"
applyTo: "src/test/java/pages/**"
---

# Page Factory Conventions for `pages/**`

Rules for page object classes in this package. Full templates: [PageFactoryTemplate.java](../skills/generate-playwright-java/assets/PageFactoryTemplate.java) and the [generate-playwright-java](../skills/generate-playwright-java/SKILL.md) skill.

## Structure

- One class per app page, name suffix `Page` (e.g. `LoginPage`)
- Every class extends `BasePage` (which initializes `@FindBy` fields via reflection)
- Declare a SLF4J logger once per class: `protected final Logger log = LoggerFactory.getLogger(getClass());` (already in `BasePage` — reuse it, do not redeclare)

## Locators

- Declare all locators as `private Locator` fields annotated with `@FindBy("strategy=expression")`
- Supported strategies: `css`, `xpath`, `text`, `placeholder`, `label`, `role` (syntax: `role=button[name="Login"]`); a bare value without `=` is treated as CSS
- Prefer `role`, `text`, and `placeholder` over brittle CSS/XPath selectors

```java
@FindBy("role=button[name=\"Login\"]")
private Locator loginButton;

@FindBy("placeholder=Username")
private Locator usernameInput;
```

## Method conventions

- Public methods perform one action or answer one question; log every action via SLF4J
- Action methods return data, a `Locator` (for assertions), or another page object for fluent navigation
- Never return raw `Page` from page objects; never expose `page` outside the class

```java
public DashboardPage loginAs(String username, String password) {
    log.info("Logging in as user: {}", username);
    usernameInput.fill(username);
    passwordInput.fill(password);
    loginButton.click();
    return new DashboardPage(page);
}
```

## Waits

- Never use `Thread.sleep` or custom polling
- Rely on Playwright auto-waiting: `fill`, `click`, and locator assertions already retry until the element is actionable/stable

## Java style

- Java 21: use text blocks for multi-line strings, switch expressions, `var` where it improves readability
- Keep locator fields private; expose them through accessor methods when tests need to assert on them
