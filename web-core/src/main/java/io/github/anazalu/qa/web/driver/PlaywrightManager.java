package io.github.anazalu.qa.buyer.web.driver;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Playwright;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import io.github.anazalu.qa.core.config.Config;

/**
 * One Playwright instance and one browser per thread (Playwright objects are not thread-safe),
 * and a fresh, isolated {@link BrowserContext} for every test or scenario.
 * Everything is closed when the JVM exits.
 */
public final class PlaywrightManager {

    private static final ThreadLocal<Playwright> PLAYWRIGHT = new ThreadLocal<>();
    private static final ThreadLocal<Browser> BROWSER = new ThreadLocal<>();
    private static final Queue<Playwright> ALL = new ConcurrentLinkedQueue<>();

    static {
        Runtime.getRuntime().addShutdownHook(new Thread(() -> ALL.forEach(PlaywrightManager::closeQuietly)));
    }

    private PlaywrightManager() {
    }

    public static Browser browser() {
        Browser browser = BROWSER.get();
        if (browser == null || !browser.isConnected()) {
            browser = launch(playwright());
            BROWSER.set(browser);
        }
        return browser;
    }

    public static BrowserContext newContext(DeviceProfile device) {
        Browser browser = browser();
        Browser.NewContextOptions options = device.contextOptions(browser.browserType().name())
                .setBaseURL(Config.get(Config.BASE_URL))
                .setLocale(Config.get(Config.LOCALE, "lv-LV"));
        BrowserContext context = browser.newContext(options);
        context.setDefaultTimeout(Config.getInt(Config.TIMEOUT_MS, 10_000));
        return context;
    }

    private static Playwright playwright() {
        Playwright playwright = PLAYWRIGHT.get();
        if (playwright == null) {
            playwright = Playwright.create();
            PLAYWRIGHT.set(playwright);
            ALL.add(playwright);
        }
        return playwright;
    }

    private static Browser launch(Playwright playwright) {
        String name = Config.get(Config.BROWSER, "chromium").toLowerCase();
        BrowserType.LaunchOptions options = new BrowserType.LaunchOptions()
                .setHeadless(Config.getBoolean(Config.HEADLESS, true));
        switch (name) {
            case "chromium":
                return playwright.chromium().launch(options);
            case "chrome":
                return playwright.chromium().launch(options.setChannel("chrome"));
            case "firefox":
                return playwright.firefox().launch(options);
            case "webkit":
                return playwright.webkit().launch(options);
            default:
                throw new IllegalArgumentException("Unknown browser '" + name + "'. Use chromium, chrome, firefox or webkit.");
        }
    }

    private static void closeQuietly(Playwright playwright) {
        try {
            playwright.close();
        } catch (RuntimeException ignored) {
            // The JVM is shutting down anyway.
        }
    }
}
