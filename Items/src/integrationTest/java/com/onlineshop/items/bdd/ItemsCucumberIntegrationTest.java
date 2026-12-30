package com.onlineshop.items.bdd;

import org.junit.platform.suite.api.ConfigurationParameter;
import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.SelectPackages;
import org.junit.platform.suite.api.Suite;

import static io.cucumber.junit.platform.engine.Constants.GLUE_PROPERTY_NAME;
import static io.cucumber.junit.platform.engine.Constants.JUNIT_PLATFORM_NAMING_STRATEGY_PROPERTY_NAME;
import static io.cucumber.junit.platform.engine.Constants.PLUGIN_PROPERTY_NAME;

/**
 * Entry point of the BDD component tests. The {@code IntegrationTest} suffix makes
 * Failsafe run it during {@code verify}.
 */
@Suite
@IncludeEngines("cucumber")
@SelectPackages("com.onlineshop.items.bdd")
@ConfigurationParameter(key = GLUE_PROPERTY_NAME, value = "com.onlineshop.items.bdd")
@ConfigurationParameter(key = PLUGIN_PROPERTY_NAME, value = "pretty, html:target/cucumber-reports/items.html")
// "long" puts the feature name in front of the scenario name in Maven test reports
@ConfigurationParameter(key = JUNIT_PLATFORM_NAMING_STRATEGY_PROPERTY_NAME, value = "long")
class ItemsCucumberIntegrationTest {
}

