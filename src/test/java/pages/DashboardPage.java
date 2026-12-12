package pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import pages.annotations.FindBy;
import pages.AdminPage;
import pages.MyInfoPage;
import pages.base.BasePage;

/**
 * Page object for the OrangeHRM dashboard (landing page after login).
 * Hosts the logout flow used by the login scenarios.
 */
public class DashboardPage extends BasePage {

    @FindBy("role=heading[name=\"Dashboard\"]")
    private Locator dashboardHeading;

    @FindBy("css=.oxd-userdropdown-tab")
    private Locator userDropdown;

    @FindBy("role=menuitem[name=\"Logout\"]")
    private Locator logoutMenuItem;

    @FindBy("text=My Info")
    private Locator myInfoMenuItem;

    @FindBy("text=Admin")
    private Locator adminMenuItem;

    @FindBy("text=PIM")
    private Locator pimMenuItem;

    public DashboardPage(Page page) {
        super(page);
    }

    /** Returns the Dashboard heading locator so tests can assert visibility. */
    public Locator dashboardHeading() {
        return dashboardHeading;
    }

    /** Logs out and returns to the LoginPage (TC step: Logout of application). */
    public LoginPage logout() {
        log.info("Logging out of the application");
        userDropdown.click();
        logoutMenuItem.click();
        return new LoginPage(page);
    }

    /** Navigates to the My Info page (TC step: Click on My Info). */
    public MyInfoPage myInfo() {
        log.info("Clicking My Info menu item");
        myInfoMenuItem.click();
        return new MyInfoPage(page);
    }

    /** Navigates to the Admin page (TC step: Click on Admin). */
    public AdminPage admin() {
        log.info("Clicking Admin menu item");
        adminMenuItem.click();
        return new AdminPage(page);
    }

    /** Navigates to the PIM page (TC step: Click on PIM). */
    public PIMPage pim() {
        log.info("Clicking PIM menu item");
        pimMenuItem.click();
        return new PIMPage(page);
    }
}
