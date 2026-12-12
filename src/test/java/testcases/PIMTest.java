package testcases;

import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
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
import pages.PIMPage;
import utilities.AllureUtils;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

/**
 * Automates PIM scenarios from HRM_TestCases_To_Automate.xlsx:
 * TC008 - Search employee with employment status.
 */
@Epic("PIM")
@Feature("PIM Search")
class PIMTest extends BaseTest {

    @Test
    @Tag("Sanity")
    @Tag("Regression")
    @Story("TC008 - Search employee with employment status")
    @Severity(SeverityLevel.MINOR)
    @DisplayName("TC008: Search employees by Full-time Contract status")
    void searchEmployeeByEmploymentStatus() {
        log.info("TC Start: searchEmployeeByEmploymentStatus");
        loginAsValidUser();

        Allure.step("1. Click on PIM", () -> {
            DashboardPage dashboard = new DashboardPage(page);
            dashboard.pim();
        });

        PIMPage pimPage = new PIMPage(page);

        Allure.step("2. Verify PIM page is displayed", () ->
                assertThat(pimPage.pimHeading()).isVisible());

        Allure.step("3. Select Full-time Permanent in Employment status dropdown", () ->
                pimPage.selectEmploymentStatus("Full-Time Permanent"));

        Allure.step("4. Click Search", () -> pimPage.clickSearch());

        // Verify results load: page should still be on PIM and show employee rows
        Allure.step("5. Verify employee list is displayed", () ->
                assertThat(page.getByRole(AriaRole.TABLE)).isVisible());

        AllureUtils.attachScreenshot(page, "TC008 - PIM search results");

        log.info("TC End: searchEmployeeByEmploymentStatus - PASSED");
    }

    /** Helper: logs in as Admin and returns to Dashboard. */
    private void loginAsValidUser() {
        LoginPage loginPage = new LoginPage(page);
        Allure.step("Log in with valid credentials", () -> {
            loginPage.loginAsAndWait(env.username(), env.password());
        });
    }
}
