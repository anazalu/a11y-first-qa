package io.github.anazalu.qa.buyer.mobile.steps;

import com.google.inject.Inject;
import io.cucumber.java.After;
import io.cucumber.java.AfterAll;
import io.cucumber.java.BeforeAll;
import io.cucumber.java.Scenario;
import io.github.anazalu.qa.buyer.mobile.driver.AppiumServer;
import org.openqa.selenium.OutputType;

public class MobileHooks {

    private final MobileWorld mobile;

    @Inject
    public MobileHooks(MobileWorld mobile) {
        this.mobile = mobile;
    }

    /**
     * Once per test run, before the first scenario: starts Appium if appium.start=true.
     * Runs in every run that loads the mobile steps (the buyer-mobile and e2e runners), also when no scenario
     * needs a device.
     */
    @BeforeAll
    public static void startAppium() {
        AppiumServer.start();
    }

    /** Once per test run, after the last scenario: stops the Appium server the tests started. */
    @AfterAll
    public static void stopAppium() {
        AppiumServer.stop();
    }

    /** Attaches a device screenshot to the Cucumber report on failure, then frees the device. */
    @After(order = 100)
    public void quitDevice(Scenario scenario) {
        if (!mobile.isStarted()) {
            return;
        }
        try {
            if (scenario.isFailed()) {
                scenario.attach(mobile.driver().getScreenshotAs(OutputType.BYTES), "image/png", "device screenshot");
            }
        } finally {
            mobile.driver().quit();
        }
    }
}
