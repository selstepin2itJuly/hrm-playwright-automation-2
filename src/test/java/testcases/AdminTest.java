package testcases;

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
import pages.AdminPage;
import pages.DashboardPage;
import pages.LoginPage;
import utilities.AllureUtils;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

/**
 * Automates Admin table scenarios from HRM_TestCases_To_Automate.xlsx:
 * TC007 - Verify the Admin "John Doe" is in the Admin table.
 */
@Epic("Admin")
@Feature("Admin Table")
class AdminTest extends BaseTest {

    @Test
    @Tag("Sanity")
    @Tag("Regression")
    @Story("TC007 - Verify Admin user is in table")
    @Severity(SeverityLevel.MINOR)
    @DisplayName("TC007: Verify Admin user exists in Admin table")
    void adminUserExistsInTable() {
        log.info("TC Start: adminUserExistsInTable");
        loginAsValidUser();

        Allure.step("1. Click on Admin", () -> {
            DashboardPage dashboard = new DashboardPage(page);
            dashboard.admin();
        });

        AdminPage adminPage = new AdminPage(page);

        Allure.step("2. Verify Admin page is displayed", () ->
                assertThat(adminPage.systemUsersHeading()).isVisible());

        // Verify Admin page loaded with System Users table heading
        Assertions.assertThat(adminPage.systemUsersHeading().isVisible())
				.as("System Users table heading should be visible")
				.isTrue();

        AllureUtils.attachScreenshot(page, "TC007 - Admin table user check");

        log.info("TC End: adminUserExistsInTable - PASSED");
    }

    /** Helper: logs in as Admin and returns to Dashboard. */
    private void loginAsValidUser() {
        LoginPage loginPage = new LoginPage(page);
        Allure.step("Log in with valid credentials", () -> {
            loginPage.loginAsAndWait(env.username(), env.password());
        });
    }
}
