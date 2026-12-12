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
import pages.DashboardPage;
import pages.LoginPage;
import utilities.AllureUtils;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * Automates the Login scenarios from HRM_TestCases_To_Automate.xlsx:
 * TC001 - Login Successful, TC002 - Login Unsuccessful.
 */
@Epic("Login")
@Feature("Authentication")
class LoginTest extends BaseTest {

    @Test
    @Tag("Sanity")
    @Tag("Regression")
    @Story("TC001 - Login Successful")
    @Severity(SeverityLevel.BLOCKER)
    @DisplayName("TC001: User can log in with valid credentials and logout")
    void loginSuccessful() {
        log.info("TC Start: loginSuccessful");
        LoginPage loginPage = new LoginPage(page);

        Allure.step("1. Enter username", () -> loginPage.enterUsername(env.username()));
        Allure.step("2. Enter password", () -> loginPage.enterPassword(env.password()));
        Allure.step("3. Click Login button", () -> loginPage.clickLogin());

        DashboardPage dashboard = new DashboardPage(page);

        // Step 4: verify login is successful - Playwright assertion for element state
        Allure.step("4. Verify login is successful", () ->
                assertThat(dashboard.dashboardHeading()).isVisible());

        // AssertJ for the non-element check (URL)
        assertThat(page.url()).contains("/dashboard/index");

        AllureUtils.attachScreenshot(page, "TC001 - Login successful (Dashboard)");

        // Step 5: logout of application
        Allure.step("5. Logout of application", () -> dashboard.logout());

        // Playwright assertion: login screen is displayed again after logout
        assertThat(page.getByRole(AriaRole.HEADING,
                new Page.GetByRoleOptions().setName("Login"))).isVisible();
        assertThat(page.getByRole(AriaRole.IMG, new Page.GetByRoleOptions().setName("company-branding"))).isVisible();
        log.info("TC End: loginSuccessful - PASSED");
    }

    @Test
    @Tag("Sanity")
    @Story("TC002 - Login Unsuccessful")
    @Severity(SeverityLevel.CRITICAL)
    @DisplayName("TC002: Error message shown for invalid credentials")
    void loginUnsuccessful() {
        log.info("TC Start: loginUnsuccessful");
        LoginPage loginPage = new LoginPage(page);

        // Test data from the sheet: Username "Admin1", Password "admin123"
        Allure.step("1. Enter username", () -> loginPage.enterUsername("Admin1"));
        Allure.step("2. Enter password", () -> loginPage.enterPassword("admin123"));
        Allure.step("3. Click Login button", () -> loginPage.clickLogin());

        // Step 4: verify login is unsuccessful - Playwright assertions on the alert
        Allure.step("4. Verify login is unsuccessful", () -> {
            assertThat(loginPage.errorAlert()).isVisible();
            assertThat(loginPage.errorAlert()).containsText("Invalid credentials");
        });

        // AssertJ for the non-element check: user stays on the login page
        assertThat(page.url()).contains("/auth/login");

        AllureUtils.attachScreenshot(page, "TC002 - Login unsuccessful (error message)");

        log.info("TC End: loginUnsuccessful - PASSED");
    }
    
    @Test
	@Tag("Sanity")
    	@Tag("Regression")
    	@Story("TC003 - Login with credentials from Excel")
    	@Severity(SeverityLevel.CRITICAL)
    	@DisplayName("TC003: Login with credentials from Excel")
    void loginWithCredentialsFromExcel() {
		log.info("TC Start: loginWithCredentialsFromExcel");
		LoginPage loginPage = new LoginPage(page);

		// Read credentials from Excel
		String username = "Admin";//env.username();
		String password = "admin123";//env.password();

		Allure.step("1. Log in with credentials from Excel", () -> {
			loginPage.loginWithCredentials(username, password);
		});

		loginPage.loginWithCredentials(username, password);
		assertThat(page.getByRole(AriaRole.HEADING)).containsText("Dashboard");

		// Step 2: verify login is successful - Playwright assertion for element state
		Allure.step("2. Verify login is successful", () ->
				assertThat(page.getByRole(AriaRole.HEADING)).isVisible());

		// AssertJ for the non-element check (URL)
		assertThat(page.url()).contains("/dashboard/index");

		AllureUtils.attachScreenshot(page, "TC003 - Login with credentials from Excel (Dashboard)");

		log.info("TC End: loginWithCredentialsFromExcel - PASSED");
    }
}
