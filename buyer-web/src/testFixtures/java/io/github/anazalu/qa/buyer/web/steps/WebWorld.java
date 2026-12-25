package io.github.anazalu.qa.buyer.web.steps;

import io.cucumber.guice.ScenarioScoped;
import io.github.anazalu.qa.buyer.web.driver.DeviceProfile;
import io.github.anazalu.qa.buyer.web.driver.WebSession;

/** Holds the browser session of the current scenario. Guice creates a new one per scenario. */
@ScenarioScoped
public class WebWorld {

    private WebSession session;

    public WebSession start(DeviceProfile device) {
        if (session != null) {
            throw new IllegalStateException("A web session is already running in this scenario");
        }
        session = new WebSession(device);
        return session;
    }

    public boolean isStarted() {
        return session != null;
    }

    public WebSession session() {
        if (session == null) {
            throw new IllegalStateException("No web session started in this scenario");
        }
        return session;
    }
}
