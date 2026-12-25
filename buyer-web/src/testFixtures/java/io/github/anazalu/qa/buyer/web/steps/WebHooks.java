package io.github.anazalu.qa.buyer.web.steps;

import com.google.inject.Inject;
import io.cucumber.java.After;
import io.cucumber.java.Scenario;

public class WebHooks {

    private final WebWorld web;

    @Inject
    public WebHooks(WebWorld web) {
        this.web = web;
    }

    /**
     * Runs first among the After hooks (higher order runs earlier). On failure, attaches a
     * full-page screenshot to the Cucumber report and keeps the Playwright trace in build/traces.
     */
    @After(order = 100)
    public void closeBrowser(Scenario scenario) {
        if (!web.isStarted()) {
            return;
        }
        try {
            if (scenario.isFailed()) {
                scenario.attach(web.session().screenshot(), "image/png", "screenshot");
            }
        } finally {
            web.session().finish(scenario.getName(), scenario.isFailed());
        }
    }
}
