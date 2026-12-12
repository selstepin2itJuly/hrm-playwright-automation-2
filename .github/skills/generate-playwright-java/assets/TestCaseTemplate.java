// TestCaseTemplate.java — split into these files:
//   src/test/java/utilities/Environment.java          (record)
//   src/test/java/utilities/EnvironmentLoader.java
//   src/test/java/drivermanager/ScreenshotSource.java
//   src/test/java/drivermanager/FailureScreenshotExtension.java
//   src/test/java/testcases/BaseTest.java
//   src/test/java/testcases/LoginTest.java            (example test)

// ---------------------------------------------------------------------------
// FILE 1: src/test/java/utilities/Environment.java
// ---------------------------------------------------------------------------
package utilities;

/** Immutable view of one profile in {@code src/test/resources/environments.yaml}. */
public record Environment(String name, String url, String username, String password) { }

// ---------------------------------------------------------------------------
// FILE 2: src/test/java/utilities/EnvironmentLoader.java
// ---------------------------------------------------------------------------
package utilities;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.yaml.snakeyaml.Yaml;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

/** Loads the active environment profile (dev/qa/sit) from environments.yaml. */
public final class EnvironmentLoader {

    private static final Logger log = LoggerFactory.getLogger(EnvironmentLoader.class);
    private static final Path CONFIG_PATH = Path.of("src", "test", "resources", "environments.yaml");

    private EnvironmentLoader() { }

    /** Profile comes from the {@code -Denv=qa} system property; defaults to dev. */
    public static Environment load() {
        String profile = System.getProperty("env", "dev");
        log.info("Loading environment profile: {}", profile);
        try (InputStream in = Files.newInputStream(CONFIG_PATH)) {
            @SuppressWarnings("unchecked")
            Map<String, Map<String, String>> profiles = new Yaml().load(in);
            Map<String, String> values = profiles.get(profile);
            if (values == null) {
                throw new IllegalArgumentException("Unknown environment profile: " + profile);
            }
            return new Environment(profile, values.get("url"),
                    values.get("username"), values.get("password"));
        } catch (Exception e) {
            throw new IllegalStateException("Failed to load " + CONFIG_PATH, e);
        }
    }
}

// ---------------------------------------------------------------------------
// FILE 3: src/test/java/drivermanager/ScreenshotSource.java
// ---------------------------------------------------------------------------
package drivermanager;

import com.microsoft.playwright.Page;
import com.microsoft.playwright.Page.ScreenshotOptions;

import java.nio.file.Paths;
import java.util.function.Supplier;

/** Provides fresh screenshot bytes for a page; used by the failure extension. */
public final class ScreenshotSource {

    private ScreenshotSource() { }

    public static Supplier<byte[]> fullPage(Page page) {
        return () -> page.screenshot(new ScreenshotOptions().setFullPage(true));
    }

    public static void saveTo(Page page, String fileName) {
        Paths.get("target", "screenshots").toFile().mkdirs();
        page.screenshot(new ScreenshotOptions()
                .setPath(Paths.get("target", "screenshots", fileName))
                .setFullPage(true));
    }
}

// ---------------------------------------------------------------------------
// FILE 4: src/test/java/drivermanager/FailureScreenshotExtension.java
// ---------------------------------------------------------------------------
package drivermanager;

import io.qameta.allure.Allure;
import org.junit.jupiter.api.extension.AfterTestExecutionCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.ByteArrayInputStream;
import java.util.Optional;

/**
 * Attaches a full-page screenshot to the Allure report when a test fails.
 * Register in {@code BaseTest} via {@code @ExtendWith(FailureScreenshotExtension.class)}.
 */
public class FailureScreenshotExtension implements AfterTestExecutionCallback {

    private static final Logger log = LoggerFactory.getLogger(FailureScreenshotExtension.class);

    @Override
    public void afterTestExecution(ExtensionContext context) {
        boolean failed = context.getExecutionException().isPresent();
        if (!failed) {
            return;
        }
        getPage(context).ifPresent(page -> {
            log.warn("Test {} failed - capturing screenshot", context.getDisplayName());
            byte[] screenshot = page.screenshot(new com.microsoft.playwright.Page.ScreenshotOptions()
                    .setFullPage(true));
            Allure.addAttachment("Failure screenshot", "image/png",
                    new ByteArrayInputStream(screenshot), ".png");
        });
    }

    private Optional<com.microsoft.playwright.Page> getPage(ExtensionContext context) {
        return context.getTestInstances().stream()
                .map(Object::getInstance)
                .filter(BaseTest.class::isInstance)
                .map(BaseTest.class::cast)
                .map(BaseTest::page)
                .findFirst();
    }
}

// ---------------------------------------------------------------------------
// FILE 5: src/test/java/testcases/BaseTest.java
// ---------------------------------------------------------------------------
package testcases;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import drivermanager.FailureScreenshotExtension;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import utilities.Environment;
import utilities.EnvironmentLoader;

/**
 * Shared Playwright lifecycle for all test classes.
 * Headless mode is enabled with {@code -Dheadless=true}.
 */
@ExtendWith(FailureScreenshotExtension.class)
public abstract class BaseTest {

    protected final Logger log = LoggerFactory.getLogger(getClass());
    protected Environment env;
    protected Playwright playwright;
    protected Browser browser;
    protected BrowserContext context;
    protected Page page;

    @BeforeEach
    void setUp() {
        env = EnvironmentLoader.load();
        log.info("Starting test setup for environment: {}", env.name());
        playwright = Playwright.create();
        browser = playwright.chromium().launch(
                new com.microsoft.playwright.BrowserType.LaunchOptions()
                        .setHeadless(Boolean.getBoolean("headless")));
        context = browser.newContext();
        page = context.newPage();
        page.navigate(env.url());
    }

    @AfterEach
    void tearDown() {
        log.info("Tearing down browser resources");
        if (context != null) context.close();
        if (browser != null) browser.close();
        if (playwright != null) playwright.close();
    }

    public Page page() {
        return page;
    }
}

// ---------------------------------------------------------------------------
// FILE 6: src/test/java/testcases/LoginTest.java  (example test)
// ---------------------------------------------------------------------------
package testcases;

import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import io.qameta.allure.Allure;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pages.LoginPage;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.assertj.core.api.Assertions.assertThat;

@Epic("Authentication")
@Feature("Login")
class LoginTest extends BaseTest {

    @Test
    @Story("Valid login")
    @Severity(SeverityLevel.BLOCKER)
    @DisplayName("User can log in with valid credentials")
    void validLogin() {
        log.info("TC Start: validLogin");

        Allure.step("Log in with valid credentials", () -> {
            LoginPage login = new LoginPage(page);
            login.loginAs(env.username(), env.password());
        });

        assertThat(page.getByRole(
                com.microsoft.playwright.options.AriaRole.HEADING,
                new Page.GetByRoleOptions().setName("Dashboard")))
                .isVisible();

        // AssertJ for non-element checks
        assertThat(page.url()).contains("/dashboard/index");

        log.info("TC End: validLogin - PASSED");
    }

    @Test
    @Story("Invalid login")
    @Severity(SeverityLevel.CRITICAL)
    @DisplayName("Error message shown for invalid credentials")
    void invalidLoginShowsError() {
        log.info("TC Start: invalidLoginShowsError");

        LoginPage login = new LoginPage(page);
        login.loginAs("wrong", "wrong");

        // Element assertions via Playwright
        assertThat(login.errorMessage()).isVisible();
        assertThat(login.errorMessage()).containsText("Invalid credentials");

        log.info("TC End: invalidLoginShowsError - PASSED");
    }
}
