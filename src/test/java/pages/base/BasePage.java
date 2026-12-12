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

    /** Matches {@code role[name="Login"]} — the name part may use single or double quotes. */
    private static final Pattern ROLE_PATTERN =
            Pattern.compile("^(\\w+)(?:\\[name=(['\"])(.+)\\2\\])?$");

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
        return m.group(3) == null
                ? page.getByRole(role)
                : page.getByRole(role, new Page.GetByRoleOptions().setName(m.group(3)));
    }
}
