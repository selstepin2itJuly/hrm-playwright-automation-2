package pages.base;

import com.microsoft.playwright.Page;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Base class for all page objects. Holds the Playwright {@link Page} and a shared logger.
 * Subclasses declare their locators as {@code private final Locator} fields and build
 * them in the constructor with Playwright's native locator API
 * ({@code getByRole}, {@code getByPlaceholder}, {@code getByText}, {@code getByLabel}, {@code locator}).
 */
public abstract class BasePage {

    protected final Page page;
    protected final Logger log = LoggerFactory.getLogger(getClass());

    protected BasePage(Page page) {
        this.page = page;
    }
}
