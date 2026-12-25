package io.github.anazalu.qa.core.cucumber;

/**
 * Settings shared by every module's Cucumber runner. They are compile-time constants,
 * so runners can use them in @ConfigurationParameter annotations.
 *
 * Every module writes its reports to its own build/reports/cucumber folder:
 * HTML (for people), JSON (for other report tools), JUnit XML (for CI) and rerun.txt (failed scenarios).
 * "./gradlew cucumberReports" collects them into the root build/reports/cucumber.
 *
 * Parallel scenarios are configured in the root build.gradle, not here, so the thread count can be
 * changed on the command line (-Dthreads=N). Annotation values would override it.
 */
public final class CucumberSettings {

    /** Generic hooks shared by all modules. */
    public static final String CORE_GLUE = "io.github.anazalu.qa.core.hooks";
    public static final String BUYER_API_GLUE = "io.github.anazalu.qa.buyer.api.steps";
    public static final String BUYER_WEB_GLUE = "io.github.anazalu.qa.buyer.web.steps";
    public static final String BUYER_MOBILE_GLUE = "io.github.anazalu.qa.buyer.mobile.steps";

    public static final String PLUGINS = "pretty, "
            + "html:build/reports/cucumber/cucumber.html, "
            + "json:build/reports/cucumber/cucumber.json, "
            + "junit:build/reports/cucumber/cucumber.xml, "
            + "rerun:build/reports/cucumber/rerun.txt";

    private CucumberSettings() {
    }
}
