// PageFactoryTemplate.java — split into these files:
//   src/test/java/pages/annotations/FindBy.java
//   src/test/java/pages/base/BasePage.java          (package pages.base; BasePage)
//   src/test/java/pages/LoginPage.java              (example page object)
// Note: this project's package layout uses pages/ for page objects; adjust imports
// to match the exact package names you choose.

// ---------------------------------------------------------------------------
// FILE 1: src/test/java/pages/annotations/FindBy.java
// ---------------------------------------------------------------------------
package pages.annotations;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marks a {@code Locator} field for lazy initialization by {@code BasePage}.
 * Value syntax: {@code <strategy>=<expression>}
 * Supported strategies: css | xpath | text | placeholder | label | role
 * A value without '=' is treated as a CSS selector.
 *
 * Examples:
 *   @FindBy("role=button[name=\"Login\"]")
 *   @FindBy("placeholder=Username")
 *   @FindBy(".oxd-login-button")
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface FindBy {
    String value();
}

// ---------------------------------------------------------------------------
// FILE 2: src/test/java/pages/base/BasePage.java
// ---------------------------------------------------------------------------
package pages.base;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pages.annotations.FindBy;

import java.lang.reflect.Field;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Page Factory base: resolves all {@code @FindBy} fields of the concrete
 * page class to Playwright {@code Locator}s on construction.
 */
public abstract class BasePage {

    private static final Pattern ROLE_PATTERN =
            Pattern.compile("^(\\w+)(?:\\[name=\"(.+)\"])?$");

    protected final Page page;
    protected final Logger log = LoggerFactory.getLogger(getClass());

    protected BasePage(Page page) {
        this.page = page;
        initElements();
    }

    private void initElements() {
        for (Field field : getClass().getDeclaredFields()) {
            FindBy findBy = field.getAnnotation(FindBy.class);
            if (findBy == null || !Locator.class.isAssignableFrom(field.getType())) {
                continue;
            }
            field.setAccessible(true);
            try {
                field.set(this, resolveLocator(findBy.value()));
            } catch (IllegalAccessException e) {
                throw new IllegalStateException(
                        "Failed to init locator for field " + field.getName(), e);
            }
        }
    }

    private Locator resolveLocator(String spec) {
        int idx = spec.indexOf('=');
        if (idx < 0) {
            return page.locator(spec); // bare value -> CSS
        }
        String strategy = spec.substring(0, idx);
        String expr = spec.substring(idx + 1);
        return switch (strategy) {
            case "css" -> page.locator(expr);
            case "xpath" -> page.locator("xpath=" + expr);
            case "text" -> page.getByText(expr);
            case "placeholder" -> page.getByPlaceholder(expr);
            case "label" -> page.getByLabel(expr);
            case "role" -> resolveRole(expr);
            default -> throw new IllegalArgumentException("Unknown locator strategy: " + strategy);
        };
    }

    private Locator resolveRole(String expr) {
        Matcher m = ROLE_PATTERN.matcher(expr);
        if (!m.matches()) {
            throw new IllegalArgumentException("Bad role locator: " + expr);
        }
        AriaRole role = AriaRole.valueOf(m.group(1).toUpperCase());
        return m.group(2) == null
                ? page.getByRole(role)
                : page.getByRole(role, new Page.GetByRoleOptions().setName(m.group(2)));
    }
}

// ---------------------------------------------------------------------------
// FILE 3: src/test/java/pages/LoginPage.java  (example page object)
// ---------------------------------------------------------------------------
package pages;

import com.microsoft.playwright.Locator;
import pages.annotations.FindBy;
import pages.base.BasePage;

/**
 * Page object for the OrangeHRM login screen.
 * Example usage:
 * <pre>
 *   LoginPage login = new LoginPage(page);
 *   DashboardPage dashboard = login.loginAs("Admin", "admin123");
 * </pre>
 */
public class LoginPage extends BasePage {

    @FindBy("role=textbox[name=\"Username\"]")
    private Locator usernameInput;

    @FindBy("role=textbox[name=\"Password\"]")
    private Locator passwordInput;

    @FindBy("role=button[name=\"Login\"]")
    private Locator loginButton;

    @FindBy("text=Invalid credentials")
    private Locator errorMessage;

    public LoginPage(com.microsoft.playwright.Page page) {
        super(page);
    }

    /** Fills credentials and clicks Login; returns the DashboardPage. */
    public DashboardPage loginAs(String username, String password) {
        log.info("Logging in as user: {}", username);
        usernameInput.fill(username);
        passwordInput.fill(password);
        loginButton.click();
        return new DashboardPage(page);
    }

    /** Returns the error message locator; caller asserts on it. */
    public Locator errorMessage() {
        return errorMessage;
    }
}
