package io.github.anazalu.qa.buyer.web.driver;

import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Tracing;
import io.github.anazalu.qa.core.data.TestData;
import java.nio.file.Paths;

/**
 * One isolated browser session (own cookies, storage and login) for one test or scenario.
 * Records a Playwright trace and keeps it only when the test fails:
 * open it with "npx playwright show-trace build/traces/<name>.zip" or at trace.playwright.dev.
 */
public final class WebSession {

    private static final double SCREENSHOT_TIMEOUT_MS = 30_000;

    private final BrowserContext context;
    private final Page page;
    private boolean finished;

    public WebSession(DeviceProfile device) {
        this.context = PlaywrightManager.newContext(device);
        this.context.tracing().start(new Tracing.StartOptions()
                .setScreenshots(true)
                .setSnapshots(true));
        this.page = context.newPage();
    }

    public Page page() {
        return page;
    }

    /**
     * Full-page screenshot with its own timeout, not timeout.ms: it is taken after a failure, and that
     * failure is often a timeout.
     */
    public byte[] screenshot() {
        return page.screenshot(new Page.ScreenshotOptions().setFullPage(true).setTimeout(SCREENSHOT_TIMEOUT_MS));
    }

    public void finish(String testName, boolean failed) {
        if (finished) {
            return;
        }
        finished = true;
        try {
            Tracing.StopOptions stop = new Tracing.StopOptions();
            if (failed) {
                stop.setPath(Paths.get("build", "traces", fileName(testName) + ".zip"));
            }
            context.tracing().stop(stop);
        } finally {
            context.close();
        }
    }

    /** Unique per run, because examples of one Scenario Outline share a name and can fail in parallel. */
    private static String fileName(String testName) {
        return testName.replaceAll("[^A-Za-z0-9._-]+", "_") + "_" + TestData.uniqueId();
    }
}
