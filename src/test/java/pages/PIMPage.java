package pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import pages.annotations.FindBy;
import pages.base.BasePage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Page object for the PIM page (PIM Module).
 * Used to search employees by employment status.
 */
public class PIMPage extends BasePage {

    private static final Logger log = LoggerFactory.getLogger(PIMPage.class);

    @FindBy("role=heading[name=\"PIM\"]")
    private Locator pimHeading;

    @FindBy("role=button[name=\"Search\"]")
    private Locator searchButton;

    @FindBy("text=['Employment Status']")
    private Locator employmentStatusDropdown;

    public PIMPage(Page page) {
        super(page);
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
        page.getByRole(AriaRole.LISTBOX, new Page.GetByRoleOptions().setName(status)).click();
    }

    /** Logs that we are on the PIM page. */
    public void confirmOnPIMPage() {
        log.info("On PIM page");
    }
}
