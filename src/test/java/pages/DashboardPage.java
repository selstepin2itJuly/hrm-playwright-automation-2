package pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import pages.base.BasePage;

/**
 * Page object for the OrangeHRM dashboard (landing page after login).
 * Hosts the logout flow and the main side-menu navigation.
 */
public class DashboardPage extends BasePage {

    private final Locator dashboardHeading;
    private final Locator userDropdown;
    private final Locator logoutMenuItem;
    private final Locator myInfoMenuItem;
    private final Locator adminMenuItem;
    private final Locator pimMenuItem;

    public DashboardPage(Page page) {
        super(page);
        this.dashboardHeading = page.getByRole(AriaRole.HEADING, new Page.GetByRoleOptions().setName("Dashboard"));
        this.userDropdown = page.locator(".oxd-userdropdown-tab");
        this.logoutMenuItem = page.getByRole(AriaRole.MENUITEM, new Page.GetByRoleOptions().setName("Logout"));
        this.myInfoMenuItem = sideMenuLink("My Info");
        this.adminMenuItem = sideMenuLink("Admin");
        this.pimMenuItem = sideMenuLink("PIM");
    }

    private Locator sideMenuLink(String name) {
        return page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName(name).setExact(true));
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
