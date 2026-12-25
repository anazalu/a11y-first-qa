package io.github.anazalu.qa.buyer.web.steps;

import com.google.inject.Inject;
import io.cucumber.java.en.Then;
import io.github.anazalu.qa.buyer.web.accessibility.AccessibilityReport;
import io.github.anazalu.qa.buyer.web.accessibility.AccessibilityScanner;
import io.github.anazalu.qa.core.hooks.CurrentScenario;

/**
 * Reusable accessibility check for any web journey. The full list of violations
 * (including moderate and minor ones that don't fail the test) is attached to the report.
 */
public class AccessibilitySteps {

    private final WebWorld web;
    private final CurrentScenario scenario;

    @Inject
    public AccessibilitySteps(WebWorld web, CurrentScenario scenario) {
        this.web = web;
        this.scenario = scenario;
    }

    @Then("the page has no serious or critical accessibility violations")
    public void thePageHasNoSeriousOrCriticalAccessibilityViolations() {
        AccessibilityReport report = AccessibilityScanner.scan(web.session().page());
        scenario.attachText("accessibility", report.summary());
        report.assertNoBlockingViolations();
    }
}
