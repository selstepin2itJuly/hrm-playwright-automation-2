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
