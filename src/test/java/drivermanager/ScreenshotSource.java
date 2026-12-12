package drivermanager;

import com.microsoft.playwright.Page;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Paths;

/** Saves named screenshots to {@code target/screenshots} for debugging. */
public final class ScreenshotSource {

    private static final Logger log = LoggerFactory.getLogger(ScreenshotSource.class);

    private ScreenshotSource() { }

    public static void saveTo(Page page, String fileName) {
        Paths.get("target", "screenshots").toFile().mkdirs();
        page.screenshot(new Page.ScreenshotOptions()
                .setPath(Paths.get("target", "screenshots", fileName))
                .setFullPage(true));
        log.debug("Saved screenshot to target/screenshots/{}", fileName);
    }
}
