package pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import pages.annotations.FindBy;
import pages.base.BasePage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Page object for the Forgot Password screen.
 * Accessed by clicking "Forgot your password?" link on the Login page.
 */
public class ForgotPasswordPage extends BasePage {

    private static final Logger log = LoggerFactory.getLogger(ForgotPasswordPage.class);

    @FindBy("role=button[name=\"Reset\"]")
    private Locator resetButton;

    @FindBy("text=Cancel")
    private Locator cancelLink;

    @FindBy("placeholder=Username")
    private Locator usernameInput;

    public ForgotPasswordPage(Page page) {
        super(page);
    }

    /** Clicks the Reset button. */
    public void clickReset() {
        log.info("Clicking Reset button");
        resetButton.click();
    }

    /** Clicks the Cancel link. */
    public void clickCancel() {
        log.info("Clicking Cancel link");
        cancelLink.click();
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

    /** Returns the Cancel link locator for assertions. */
    public Locator cancelLink() {
        return cancelLink;
    }

    /** Returns the username input locator for assertions. */
    public Locator usernameInput() {
        return usernameInput;
    }
}
