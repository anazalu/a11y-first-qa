package io.github.anazalu.qa.e2e;

import static io.cucumber.junit.platform.engine.Constants.GLUE_PROPERTY_NAME;
import static io.cucumber.junit.platform.engine.Constants.JUNIT_PLATFORM_NAMING_STRATEGY_PROPERTY_NAME;
import static io.cucumber.junit.platform.engine.Constants.PLUGIN_PROPERTY_NAME;
import static io.cucumber.junit.platform.engine.Constants.PLUGIN_PUBLISH_QUIET_PROPERTY_NAME;

import io.github.anazalu.qa.core.cucumber.CucumberSettings;
import org.junit.platform.suite.api.ConfigurationParameter;
import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.SelectClasspathResource;
import org.junit.platform.suite.api.Suite;

/** Uses the core hooks, the steps of every module, plus the journey steps in io.github.anazalu.qa.e2e.steps. */
@Suite
@IncludeEngines("cucumber")
@SelectClasspathResource("features")
@ConfigurationParameter(key = GLUE_PROPERTY_NAME,
        value = CucumberSettings.CORE_GLUE + ","
                + CucumberSettings.BUYER_API_GLUE + ","
                + CucumberSettings.BUYER_WEB_GLUE + ","
                + CucumberSettings.BUYER_MOBILE_GLUE + ","
                + "io.github.anazalu.qa.e2e.steps")
@ConfigurationParameter(key = PLUGIN_PROPERTY_NAME, value = CucumberSettings.PLUGINS)
@ConfigurationParameter(key = PLUGIN_PUBLISH_QUIET_PROPERTY_NAME, value = "true")
@ConfigurationParameter(key = JUNIT_PLATFORM_NAMING_STRATEGY_PROPERTY_NAME, value = "long")
public class RunCucumberTest {
}
