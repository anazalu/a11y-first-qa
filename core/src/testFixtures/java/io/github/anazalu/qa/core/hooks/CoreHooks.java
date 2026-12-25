package io.github.anazalu.qa.core.hooks;

import com.google.inject.Inject;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import io.github.anazalu.qa.core.config.Config;
import org.opentest4j.TestAbortedException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Generic hooks used by every module. Module-specific hooks (closing the browser, quitting
 * Appium, deleting test data) live in each module's steps package, because core must not
 * depend on the buyer or staff modules.
 *
 * Tag conventions: @api, @web, @e2e, @real-device, and @api-setup for UI scenarios that create
 * their data through the API. A scenario whose environment isn't
 * configured is skipped, not failed, so a fresh clone builds green.
 */
public class CoreHooks {

    private static final Logger LOG = LoggerFactory.getLogger(CoreHooks.class);

    private final CurrentScenario current;

    @Inject
    public CoreHooks(CurrentScenario current) {
        this.current = current;
    }

    @Before(order = 0)
    public void start(Scenario scenario) {
        current.set(scenario);
        LOG.info("Scenario started: {} {}", scenario.getName(), scenario.getSourceTagNames());
    }

    @Before(value = "@web or @e2e or @real-device", order = 1)
    public void requireWebSite(Scenario scenario) {
        require(Config.BASE_URL, scenario);
    }

    @Before(value = "@api or @api-setup or @e2e", order = 1)
    public void requireApi(Scenario scenario) {
        require(Config.API_BASE_URL, scenario);
    }

    /** A device needs an Appium server: one the tests start (appium.start=true) or one at appium.url. */
    @Before(value = "@real-device", order = 1)
    public void requireDeviceLab(Scenario scenario) {
        if (!Config.getBoolean(Config.APPIUM_START, false)) {
            require(Config.APPIUM_URL, scenario);
        }
    }

    /** Lowest order, so it runs after all other After hooks. */
    @After(order = 0)
    public void finish(Scenario scenario) {
        LOG.info("Scenario finished: {} -> {}", scenario.getName(), scenario.getStatus());
    }

    private static void require(String key, Scenario scenario) {
        if (!Config.isSet(key)) {
            throw new TestAbortedException(key + " is not set, skipping: " + scenario.getName());
        }
    }
}
