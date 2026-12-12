// AllureUtils.java -> src/test/java/utilities/AllureUtils.java
// Helpers to attach screenshots and full API exchanges to the Allure report.

package utilities;

import com.microsoft.playwright.APIResponse;
import com.microsoft.playwright.Page;
import io.qameta.allure.Allure;

import java.io.ByteArrayInputStream;

/** Allure attachment helpers. */
public final class AllureUtils {

    private AllureUtils() { }

    /** Attaches a full-page screenshot to the current Allure step. */
    public static void attachScreenshot(Page page, String name) {
        byte[] bytes = page.screenshot(
                new Page.ScreenshotOptions().setFullPage(true));
        Allure.addAttachment(name, "image/png",
                new ByteArrayInputStream(bytes), ".png");
    }

    /** Attaches the complete API exchange (status, headers, body) to Allure. */
    public static void attachApiExchange(APIResponse response, String name) {
        Allure.addAttachment(name + " - Response", "text/plain",
                formatResponse(response), ".txt");
    }

    private static String formatResponse(APIResponse response) {
        StringBuilder sb = new StringBuilder();
        sb.append("Status: ").append(response.status()).append('\n');
        sb.append("URL: ").append(response.url()).append('\n');
        sb.append("Headers:\n");
        response.headers().forEach((k, v) -> sb.append("  ").append(k)
                .append(": ").append(v).append('\n'));
        sb.append("Body:\n").append(response.text());
        return sb.toString();
    }
}
