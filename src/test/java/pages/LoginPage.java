package pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import pages.annotations.FindBy;
import pages.base.BasePage;

/**
 * 
 * Page object for the OrangeHRM login screen.
 * Usage:
 * <pre>
 *   LoginPage login = new LoginPage(page);
 *   DashboardPage dashboard = login.loginAs("Admin", "admin123");
 * </pre>
 */
public class LoginPage extends BasePage {

    @FindBy("placeholder=Username")
    private Locator usernameInput;

    @FindBy("placeholder=Password")
    private Locator passwordInput;

    @FindBy("role=button[name='Login']")
    private Locator loginButton;

    @FindBy("role=alert")
    private Locator errorAlert;

    public LoginPage(Page page) {
        super(page);
    }

    /** Enters the username (TC step: Enter username). */
    public LoginPage enterUsername(String username) {
        log.info("Entering username: {}", username);
        usernameInput.fill(username);
        return this;
    }

    /** Enters the password (TC step: Enter Password). */
    public LoginPage enterPassword(String password) {
        log.info("Entering password: [PROTECTED]");
        passwordInput.fill(password);
        return this;
    }

    /** Clicks the Login button (TC step: Click Login Button). */
    public LoginPage clickLogin() {
        log.info("Clicking the Login button");
        loginButton.click();
        return this;
    }

    /** Clicks Login and waits for navigation to the dashboard. */
    public DashboardPage loginAsAndWait(String username, String password) {
        enterUsername(username);
        enterPassword(password);
        loginButton.click();
        page.waitForURL("**/dashboard/index");
        return new DashboardPage(page);
    }

    /** Full login flow; returns the DashboardPage for fluent navigation. */
    public DashboardPage loginAs(String username, String password) {
        enterUsername(username);
        enterPassword(password);
        clickLogin();
        return new DashboardPage(page);
    }

    /** Returns the error alert locator so tests can assert on it. */
    public Locator errorAlert() {
        return errorAlert;
    }

    /** Clicks the "Forgot your password?" link and returns a ForgotPasswordPage. */
    public ForgotPasswordPage forgotPassword() {
        log.info("Clicking Forgot your password link");
        page.getByText("Forgot your password?").click();
        return new ForgotPasswordPage(page);
    }
}
