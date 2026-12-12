package pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import pages.annotations.FindBy;
import pages.base.BasePage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Page object for the Admin page (Admin Module).
 * Lists users in a table where each row represents an employee/user record.
 */
public class AdminPage extends BasePage {

    private static final Logger log = LoggerFactory.getLogger(AdminPage.class);

    @FindBy("role=heading[name='System Users']")
    private Locator systemUsersHeading;

    @FindBy("role=table")
    private Locator userTable;

    public AdminPage(Page page) {
        super(page);
    }

    /** Returns the System Users heading locator for assertions. */
    public Locator systemUsersHeading() {
        return systemUsersHeading;
    }

    /** Returns the user table locator for assertions. */
    public Locator userTable() {
        return userTable;
    }

    /**
     * Checks whether the given user name appears in the Admin table.
     * Matches rows containing the user name text.
     */
    public boolean userExistsInTable(String userName) {
        log.info("Checking if user '{}' exists in Admin table", userName);
        userTable.locator(".oxd-table-card").first().waitFor();
        return userTable.locator(".oxd-table-card").locator("text=" + userName).count() > 0;
    }

    /** Returns the number of user rows in the Admin table. */
    public int userCountInTable() {
        return userTable.locator(".oxd-table-card>[role='row']").count();
    }

    /** Logs that we are on the Admin page. */
    public void confirmOnAdminPage() {
        log.info("On Admin page");
    }
}
