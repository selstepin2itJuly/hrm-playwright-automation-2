package pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import pages.base.BasePage;

/**
 * Page object for the OrangeHRM login screen.
 * Usage:
 * <pre>
 *   LoginPage login = new LoginPage(page);
 *   DashboardPage dashboard = login.loginAs("Admin", "admin123");
 * </pre>
 */
public class LoginPage extends BasePage {

    private final Locator usernameInput;
    private final Locator passwordInput;
    private final Locator loginButton;
    private final Locator errorAlert;
    private final Locator forgotPasswordLink;

    public LoginPage(Page page) {
        super(page);
        this.usernameInput = page.getByPlaceholder("Username");
        this.passwordInput = page.getByPlaceholder("Password");
        this.loginButton = page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Login"));
        this.errorAlert = page.getByRole(AriaRole.ALERT);
        this.forgotPasswordLink = page.getByText("Forgot your password?");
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
        clickLogin();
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
        forgotPasswordLink.click();
        return new ForgotPasswordPage(page);
    }
    
    public void loginWithCredentials(String username, String password) {
    	page.navigate("https://opensource-demo.orangehrmlive.com/web/index.php/auth/login");
        
        
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Username")).fill(username);
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Password")).fill(password);
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Login")).click();
        
	}
}
