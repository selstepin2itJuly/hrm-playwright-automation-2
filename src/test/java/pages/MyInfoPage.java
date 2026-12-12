package pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import pages.annotations.FindBy;
import pages.base.BasePage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Page object for the My Info page (PIM > My Details).
 * Displays the employee's personal information and side menu items.
 */
public class MyInfoPage extends BasePage {

    private static final Logger log = LoggerFactory.getLogger(MyInfoPage.class);

    @FindBy("role=heading[name=\"Personal Details\"]")
    private Locator personalDetailsHeading;

    @FindBy("role=link[name=\"Personal Details\"]")
    private Locator personalDetailsMenuItem;

    @FindBy("role=link[name=\"Contact Details\"]")
    private Locator contactDetailsMenuItem;

    @FindBy("role=link[name=\"Emergency Contacts\"]")
    private Locator emergencyContactsMenuItem;

    @FindBy("role=link[name=\"Dependents\"]")
    private Locator dependentsMenuItem;

    @FindBy("role=link[name=\"Immigration\"]")
    private Locator immigrationMenuItem;

    @FindBy("role=link[name=\"Job\"]")
    private Locator jobMenuItem;

    @FindBy("role=link[name=\"Salary\"]")
    private Locator salaryMenuItem;

    @FindBy("role=link[name=\"Tax Exemptions\"]")
    private Locator taxExemptionsMenuItem;

    @FindBy("role=link[name=\"Report-to\"]")
    private Locator reportToMenuItem;

    @FindBy("role=link[name=\"Qualifications\"]")
    private Locator qualificationsMenuItem;

    @FindBy("role=link[name=\"Memberships\"]")
    private Locator membershipsMenuItem;

    public MyInfoPage(Page page) {
        super(page);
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
        return new Locator[] {
            personalDetailsMenuItem,
            contactDetailsMenuItem,
            emergencyContactsMenuItem,
            dependentsMenuItem,
            immigrationMenuItem,
            jobMenuItem,
            salaryMenuItem,
            taxExemptionsMenuItem,
            reportToMenuItem,
            qualificationsMenuItem,
            membershipsMenuItem
        };
    }

    /** Returns the count of My Info menu items. */
    public int myInfoMenuItemCount() {
        return myInfoMenuItems().length;
    }

    /** Logs that we are on the My Info page. */
    public void confirmOnMyInfoPage() {
        log.info("On My Info page");
    }
}
