package io.github.anazalu.qa.core.hooks;

import io.cucumber.guice.ScenarioScoped;
import io.cucumber.java.Scenario;

/**
 * Gives step definitions access to the running scenario, so they can add
 * text or screenshots to the Cucumber report.
 */
@ScenarioScoped
public class CurrentScenario {

    private Scenario scenario;

    void set(Scenario scenario) {
        this.scenario = scenario;
    }

    public Scenario get() {
        if (scenario == null) {
            throw new IllegalStateException("No scenario is running");
        }
        return scenario;
    }

    public void attachText(String name, String text) {
        get().attach(text, "text/plain", name);
    }

    public void attachPng(String name, byte[] png) {
        get().attach(png, "image/png", name);
    }
}
