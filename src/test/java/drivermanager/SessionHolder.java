package drivermanager;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;

/**
 * Holds the Playwright session for the currently running test thread.
 * The failure-screenshot extension reads and closes it after test execution
 * (JUnit runs after-test callbacks AFTER {@code @AfterEach}, so resources
 * must stay open until then).
 */
public final class SessionHolder {

    /** All resources created for one test method. */
    public record Session(Page page, BrowserContext context, Browser browser, Playwright playwright) { }

    public static final ThreadLocal<Session> CURRENT = new ThreadLocal<>();

    private SessionHolder() { }
}
