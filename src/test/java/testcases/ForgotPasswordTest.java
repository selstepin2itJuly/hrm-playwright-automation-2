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
import pages.ForgotPasswordPage;
import pages.LoginPage;
import utilities.AllureUtils;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

/**
 * Automates Forgot Password scenarios from HRM_TestCases_To_Automate.xlsx:
 * TC004 - Forgot Password Cancel.
 */
@Epic("Forgot Password Reset")
@Feature("Forgot Password")
class ForgotPasswordTest extends BaseTest {

    @Test
    @Tag("Sanity")
    @Tag("Regression")
    @Story("TC004 - Forgot Password Cancel")
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("TC004: Cancel button on Forgot Password page")
    void forgotPasswordCancel() {
        log.info("TC Start: forgotPasswordCancel");
        LoginPage loginPage = new LoginPage(page);

        // Navigate to Forgot Password page
        Allure.step("1. Click Forgot your password link", () -> loginPage.forgotPassword());

        ForgotPasswordPage forgotPasswordPage = new ForgotPasswordPage(page);

        // Verify we are on the Forgot Password page
        Allure.step("2. Verify Forgot Password page is displayed", () ->
                assertThat(forgotPasswordPage.usernameInput()).isVisible());

        // Click Cancel
        Allure.step("3. Click Cancel link", () -> forgotPasswordPage.clickCancel());

        // Should return to Login page
        Allure.step("4. Verify returned to Login page", () ->
                assertThat(page.getByRole(AriaRole.HEADING,
                        new Page.GetByRoleOptions().setName("Login"))).isVisible());

        AllureUtils.attachScreenshot(page, "TC004 - Forgot Password Cancel");

        log.info("TC End: forgotPasswordCancel - PASSED");
    }
}
