package com.onlineshop.e2e;

import org.junit.platform.suite.api.ConfigurationParameter;
import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.SelectPackages;
import org.junit.platform.suite.api.Suite;

import static io.cucumber.junit.platform.engine.Constants.GLUE_PROPERTY_NAME;

/**
 * Entry point for the BDD scenarios. Maven Surefire only discovers classes, so this suite
 * hands the {@code .feature} files over to the Cucumber engine.
 */
@Suite
@IncludeEngines("cucumber")
@SelectPackages("com.onlineshop.e2e.bdd")
@ConfigurationParameter(key = GLUE_PROPERTY_NAME, value = "com.onlineshop.e2e.bdd")
class CucumberE2ETest {
}
