package pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import pages.base.BasePage;

/**
 * Page object for the Forgot Password screen.
 * Accessed by clicking "Forgot your password?" link on the Login page.
 */
public class ForgotPasswordPage extends BasePage {

    private final Locator resetButton;
    private final Locator cancelButton;
    private final Locator usernameInput;

    public ForgotPasswordPage(Page page) {
        super(page);
        this.resetButton = page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Reset Password"));
        this.cancelButton = page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Cancel"));
        this.usernameInput = page.getByPlaceholder("Username");
    }

    /** Clicks the Reset button. */
    public void clickReset() {
        log.info("Clicking Reset button");
        resetButton.click();
    }

    /** Clicks the Cancel button. */
    public void clickCancel() {
        log.info("Clicking Cancel button");
        cancelButton.click();
    }

    /** Enters a username into the input field. */
    public void enterUsername(String username) {
        log.info("Entering username: {}", username);
        usernameInput.fill(username);
    }

    /** Returns the Reset button locator for assertions. */
    public Locator resetButton() {
        return resetButton;
    }

    /** Returns the Cancel button locator for assertions. */
    public Locator cancelLink() {
        return cancelButton;
    }

    /** Returns the username input locator for assertions. */
    public Locator usernameInput() {
        return usernameInput;
    }
}
