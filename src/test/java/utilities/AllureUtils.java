package utilities;

import com.microsoft.playwright.Page;
import io.qameta.allure.Allure;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.ByteArrayInputStream;

/** Allure attachment helpers. */
public final class AllureUtils {

    private static final Logger log = LoggerFactory.getLogger(AllureUtils.class);

    private AllureUtils() { }

    /** Attaches a full-page screenshot to the current Allure report. */
    public static void attachScreenshot(Page page, String name) {
        byte[] bytes = page.screenshot(new Page.ScreenshotOptions().setFullPage(true));
        Allure.addAttachment(name, "image/png", new ByteArrayInputStream(bytes), ".png");
        log.debug("Attached screenshot to Allure: {}", name);
    }
}
