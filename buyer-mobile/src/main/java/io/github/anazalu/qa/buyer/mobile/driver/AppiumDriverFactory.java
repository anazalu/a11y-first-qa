package io.github.anazalu.qa.buyer.mobile.driver;

import io.appium.java_client.AppiumDriver;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import io.appium.java_client.ios.IOSDriver;
import io.appium.java_client.ios.options.XCUITestOptions;
import java.net.URL;
import java.time.Duration;
import io.github.anazalu.qa.core.config.Config;

/**
 * Starts the real mobile browser on a real device through an Appium server (see AppiumServer).
 * Android: UiAutomator2 + Chrome. A server you start yourself needs
 *   appium --allow-insecure uiautomator2:chromedriver_autodownload
 * so it can fetch a Chromedriver that matches the phone's Chrome.
 * iOS: XCUITest + Safari. Needs a Mac with Xcode and a signed WebDriverAgent.
 */
public final class AppiumDriverFactory {

    /** W3C capability name for the browser to start on the device. */
    private static final String BROWSER_NAME = "browserName";

    private AppiumDriverFactory() {
    }

    public static AppiumDriver create(MobilePlatform platform) {
        URL server = AppiumServer.url();
        AppiumDriver driver = switch (platform) {
            case ANDROID -> new AndroidDriver(server, androidChrome());
            case IOS -> new IOSDriver(server, iosSafari());
        };
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(60));
        return driver;
    }

    private static UiAutomator2Options androidChrome() {
        UiAutomator2Options options = new UiAutomator2Options();
        options.setCapability(BROWSER_NAME, "Chrome");
        options.setNewCommandTimeout(Duration.ofSeconds(300));
        Config.find(Config.UDID).ifPresent(options::setUdid);
        return options;
    }

    private static XCUITestOptions iosSafari() {
        XCUITestOptions options = new XCUITestOptions();
        options.setCapability(BROWSER_NAME, "Safari");
        options.setNewCommandTimeout(Duration.ofSeconds(300));
        Config.find(Config.UDID).ifPresent(options::setUdid);
        return options;
    }
}
