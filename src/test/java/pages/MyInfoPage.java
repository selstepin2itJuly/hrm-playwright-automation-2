package pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import pages.base.BasePage;

import java.util.List;

/**
 * Page object for the My Info page (PIM > My Details).
 * Displays the employee's personal information and side menu items.
 */
public class MyInfoPage extends BasePage {

    /** My Info side-menu tabs, in display order. */
    private static final List<String> MENU_ITEM_NAMES = List.of(
            "Personal Details", "Contact Details", "Emergency Contacts", "Dependents",
            "Immigration", "Job", "Salary", "Tax Exemptions", "Report-to",
            "Qualifications", "Memberships");

    private final Locator personalDetailsHeading;
    private final Locator[] menuItems;

    public MyInfoPage(Page page) {
        super(page);
        this.personalDetailsHeading = page.getByRole(AriaRole.HEADING,
                new Page.GetByRoleOptions().setName("Personal Details"));
        this.menuItems = MENU_ITEM_NAMES.stream()
                .map(name -> page.getByRole(AriaRole.LINK,
                        new Page.GetByRoleOptions().setName(name).setExact(true)))
                .toArray(Locator[]::new);
    }

    /** Returns the Personal Details heading locator for assertions. */
    public Locator personalDetailsHeading() {
        return personalDetailsHeading;
    }

    /**
     * Returns all My Info side menu item locators in order:
     * Personal Details, Contact Details, Emergency Contacts, Dependents,
     * Immigration, Job, Salary, Tax Exemptions, Report-to, Qualifications, Memberships.
     */
    public Locator[] myInfoMenuItems() {
        return menuItems.clone();
    }

    /** Returns the count of My Info menu items. */
    public int myInfoMenuItemCount() {
        return menuItems.length;
    }

    /** Logs that we are on the My Info page. */
    public void confirmOnMyInfoPage() {
        log.info("On My Info page");
    }
}
