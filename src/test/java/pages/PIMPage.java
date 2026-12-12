package pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import pages.base.BasePage;

/**
 * Page object for the PIM page (PIM Module).
 * Used to search employees by employment status.
 */
public class PIMPage extends BasePage {

    private final Locator pimHeading;
    private final Locator searchButton;
    private final Locator employmentStatusDropdown;

    public PIMPage(Page page) {
        super(page);
        this.pimHeading = page.getByRole(AriaRole.HEADING, new Page.GetByRoleOptions().setName("PIM"));
        this.searchButton = page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Search"));
        this.employmentStatusDropdown = page.locator(".oxd-input-group")
                .filter(new Locator.FilterOptions().setHasText("Employment Status"))
                .locator(".oxd-select-text");
    }

    /** Returns the PIM heading locator for assertions. */
    public Locator pimHeading() {
        return pimHeading;
    }

    /** Clicks the Search button. */
    public void clickSearch() {
        log.info("Clicking Search button");
        searchButton.click();
    }

    /** Selects an employment status from the dropdown. */
    public void selectEmploymentStatus(String status) {
        log.info("Selecting employment status: {}", status);
        employmentStatusDropdown.click();
        page.getByRole(AriaRole.OPTION, new Page.GetByRoleOptions().setName(status).setExact(true)).click();
    }

    /** Logs that we are on the PIM page. */
    public void confirmOnPIMPage() {
        log.info("On PIM page");
    }
}
