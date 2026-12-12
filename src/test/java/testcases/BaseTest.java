package testcases;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import drivermanager.FailureScreenshotExtension;
import drivermanager.SessionHolder;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import utilities.Environment;
import utilities.EnvironmentLoader;

import java.nio.file.Paths;

/**
 * Shared Playwright lifecycle for all test classes.
 * Headless mode is enabled with {@code -Dheadless=true}.
 * Browser resources are closed by {@code FailureScreenshotExtension} after
 * test execution, so a screenshot can still be taken on failure.
 * Playwright trace is captured for every test and saved to
 * {@code target/traces/<test-method>.zip}.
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
        log.info("Test setup for environment: {}", env.name());
        playwright = Playwright.create();
        browser = playwright.chromium().launch(
                new BrowserType.LaunchOptions().setHeadless(Boolean.getBoolean("headless")));
        context = browser.newContext();

        // Start Playwright trace capture (screenshots, snapshots, source, console)
        context.tracing().start(new com.microsoft.playwright.Tracing.StartOptions()
                .setScreenshots(true)
                .setSnapshots(true)
                .setSources(true));

        page = context.newPage();
        SessionHolder.CURRENT.set(new SessionHolder.Session(page, context, browser, playwright));
        page.navigate(env.url());
        log.info("Navigated to: {}", env.url());
    }

    @AfterEach
    void tearDown() {
        // Trace is saved by FailureScreenshotExtension after this method runs,
        // ensuring it captures any failure state.
        log.info("Test teardown complete");
    }
}
