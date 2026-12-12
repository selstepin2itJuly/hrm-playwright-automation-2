package pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import pages.base.BasePage;

/**
 * Page object for the Admin page (Admin Module).
 * Lists users in a table where each row represents an employee/user record.
 */
public class AdminPage extends BasePage {

    private final Locator systemUsersHeading;
    private final Locator userTable;
    private final Locator userRows;

    public AdminPage(Page page) {
        super(page);
        this.systemUsersHeading = page.getByRole(AriaRole.HEADING, new Page.GetByRoleOptions().setName("System Users"));
        this.userTable = page.getByRole(AriaRole.TABLE);
        this.userRows = userTable.locator(".oxd-table-card").getByRole(AriaRole.ROW);
    }

    /** Returns the System Users heading locator for assertions. */
    public Locator systemUsersHeading() {
        return systemUsersHeading;
    }

    /** Returns the user table locator for assertions. */
    public Locator userTable() {
        return userTable;
    }

    /** Checks whether the given user name appears in any row of the Admin table. */
    public boolean userExistsInTable(String userName) {
        log.info("Checking if user '{}' exists in Admin table", userName);
        userRows.first().waitFor();
        return userRows.filter(new Locator.FilterOptions().setHasText(userName)).count() > 0;
    }

    /** Returns the number of user rows in the Admin table. */
    public int userCountInTable() {
        return userRows.count();
    }

    /** Logs that we are on the Admin page. */
    public void confirmOnAdminPage() {
        log.info("On Admin page");
    }
}
