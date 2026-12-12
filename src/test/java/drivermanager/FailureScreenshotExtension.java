package drivermanager;

import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.Page;
import io.qameta.allure.Allure;
import org.junit.jupiter.api.extension.AfterTestExecutionCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.ByteArrayInputStream;
import java.nio.file.Files;
import java.nio.file.Paths;

/**
 * On test failure, attaches a full-page screenshot and Playwright trace to the Allure report.
 * Also closes the Playwright session (JUnit runs this callback AFTER
 * {@code @AfterEach}, so the browser is still open for the screenshot).
 * Register via {@code @ExtendWith(FailureScreenshotExtension.class)} on BaseTest.
 */
public class FailureScreenshotExtension implements AfterTestExecutionCallback {

    private static final Logger log = LoggerFactory.getLogger(FailureScreenshotExtension.class);

    @Override
    public void afterTestExecution(ExtensionContext context) {
        SessionHolder.Session session = SessionHolder.CURRENT.get();
        try {
            if (context.getExecutionException().isPresent()) {
                log.warn("Test '{}' failed - capturing failure artifacts",
                        context.getDisplayName());
                Page page = session != null ? session.page() : null;
                if (page != null && !page.isClosed()) {
                    byte[] screenshot = page.screenshot(
                            new Page.ScreenshotOptions().setFullPage(true));
                    Allure.addAttachment("Failure screenshot", "image/png",
                            new ByteArrayInputStream(screenshot), ".png");

                    // Save Playwright trace for failed tests
                    try {
                        Files.createDirectories(Paths.get("target", "traces"));
                        String traceFile = Paths.get("target", "traces",
                                context.getDisplayName().replaceAll("[^a-zA-Z0-9]", "_") + ".zip")
                                .toString();
                        session.context().tracing().stop(new com.microsoft.playwright.Tracing.StopOptions()
                                .setPath(Paths.get(traceFile)));
                        Allure.addAttachment("Playwright trace", "application/zip",
                                Files.newInputStream(Paths.get(traceFile)), ".zip");
                        log.info("Saved trace to: {}", traceFile);
                    } catch (Exception e) {
                        log.warn("Failed to save Playwright trace", e);
                    }
                }
            } else {
                // Even on success, stop tracing (trace file discarded unless we want to keep it)
                if (session != null && session.context() != null) {
                    session.context().tracing().stop();
                }
            }
        } finally {
            closeSession(session);
        }
    }

    private void closeSession(SessionHolder.Session session) {
        if (session == null) {
            return;
        }
        if (session.context() != null) {
            session.context().close();
        }
        if (session.browser() != null) {
            session.browser().close();
        }
        if (session.playwright() != null) {
            session.playwright().close();
        }
        SessionHolder.CURRENT.remove();
        log.info("Playwright session closed");
    }
}
