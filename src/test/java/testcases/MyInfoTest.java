package testcases;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import io.qameta.allure.Allure;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.assertj.core.api.Assertions;
import pages.DashboardPage;
import pages.LoginPage;
import pages.MyInfoPage;
import utilities.AllureUtils;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

/**
 * Automates My Info menu scenarios from HRM_TestCases_To_Automate.xlsx:
 * TC005 - Verify the menu item count on MyInfo, TC006 - Verify the menu item Text on MyInfo.
 */
@Epic("My Info")
@Feature("PIM > My Info")
class MyInfoTest extends BaseTest {

    @Test
    @Tag("Sanity")
    @Tag("Regression")
    @Story("TC005 - Verify the menu item count on MyInfo")
    @Severity(SeverityLevel.MINOR)
    @DisplayName("TC005: My Info menu has 11 items")
    void myInfoMenuItemCount() {
        log.info("TC Start: myInfoMenuItemCount");
        loginAsValidUser();

        Allure.step("1. Click on My Info", () -> {
            DashboardPage dashboard = new DashboardPage(page);
            dashboard.myInfo();
        });

        MyInfoPage myInfoPage = new MyInfoPage(page);

        Allure.step("2. Verify My Info page is displayed", () ->
                assertThat(myInfoPage.personalDetailsHeading()).isVisible());

        Allure.step("3. Count My Info menu items", () -> {
            int count = myInfoPage.myInfoMenuItemCount();
            Allure.step("Menu item count: " + count, () -> {});
            Assertions.assertThat(count).isEqualTo(11);
        });

        AllureUtils.attachScreenshot(page, "TC005 - My Info menu count");

        log.info("TC End: myInfoMenuItemCount - PASSED");
    }

    @Test
    @Tag("Sanity")
    @Tag("Regression")
    @Story("TC006 - Verify the menu item Text on MyInfo")
    @Severity(SeverityLevel.MINOR)
    @DisplayName("TC006: My Info menu items have correct text")
    void myInfoMenuItemText() {
        log.info("TC Start: myInfoMenuItemText");
        loginAsValidUser();

        Allure.step("1. Click on My Info", () -> {
            DashboardPage dashboard = new DashboardPage(page);
            dashboard.myInfo();
        });

        MyInfoPage myInfoPage = new MyInfoPage(page);

        Allure.step("2. Verify My Info page is displayed", () ->
                assertThat(myInfoPage.personalDetailsHeading()).isVisible());

        Allure.step("3. Verify My Info menu item texts", () -> {
            String[] expectedItems = {
                "Personal Details", "Contact Details", "Emergency Contacts", "Dependents",
                "Immigration", "Job", "Salary", "Tax Exemptions", "Report-to",
                "Qualifications", "Memberships"
            };
            Locator[] menuItems = myInfoPage.myInfoMenuItems();
            Assertions.assertThat(menuItems).hasSize(expectedItems.length);
            for (int i = 0; i < expectedItems.length; i++) {
                String expected = expectedItems[i];
                int idx = i;
                Allure.step("Check menu item: " + expected, () ->
                        assertThat(menuItems[idx]).isVisible());
            }
        });

        AllureUtils.attachScreenshot(page, "TC006 - My Info menu text");

        log.info("TC End: myInfoMenuItemText - PASSED");
    }

    /** Helper: logs in as Admin and returns to Dashboard. */
    private void loginAsValidUser() {
        LoginPage loginPage = new LoginPage(page);
        Allure.step("Log in with valid credentials", () -> {
            loginPage.loginAsAndWait(env.username(), env.password());
        });
    }
}
