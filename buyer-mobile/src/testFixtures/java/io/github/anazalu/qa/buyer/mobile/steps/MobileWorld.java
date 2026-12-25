package io.github.anazalu.qa.buyer.mobile.steps;

import io.appium.java_client.AppiumDriver;
import io.cucumber.guice.ScenarioScoped;
import io.github.anazalu.qa.buyer.mobile.driver.AppiumDriverFactory;
import io.github.anazalu.qa.buyer.mobile.driver.MobilePlatform;
import io.github.anazalu.qa.core.config.Config;

/**
 * Holds the Appium session and the test user of the current scenario. Guice creates a new one per scenario.
 * The platform comes from config (platform=android|ios).
 */
@ScenarioScoped
public class MobileWorld {

    /** A user registered through the site's form in this scenario. */
    public record SiteUser(String username, String email, String password) {
    }

    private AppiumDriver driver;
    private SiteUser user;

    public AppiumDriver start() {
        if (driver != null) {
            throw new IllegalStateException("A device session is already running in this scenario");
        }
        driver = AppiumDriverFactory.create(MobilePlatform.fromName(Config.get(Config.PLATFORM, "android")));
        return driver;
    }

    public boolean isStarted() {
        return driver != null;
    }

    public AppiumDriver driver() {
        if (driver == null) {
            throw new IllegalStateException("No device session started in this scenario");
        }
        return driver;
    }

    public void rememberUser(SiteUser user) {
        this.user = user;
    }

    public SiteUser user() {
        if (user == null) {
            throw new IllegalStateException("No user registered in this scenario");
        }
        return user;
    }
}
