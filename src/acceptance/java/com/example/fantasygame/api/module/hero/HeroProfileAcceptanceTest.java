package com.example.fantasygame.api.module.hero;

import org.junit.platform.suite.api.ConfigurationParameter;
import org.junit.platform.suite.api.ConfigurationParameters;
import org.junit.platform.suite.api.SelectClasspathResource;
import org.junit.platform.suite.api.Suite;

import static io.cucumber.junit.platform.engine.Constants.*;

@Suite
@SelectClasspathResource("hero")
@ConfigurationParameter(key = PLUGIN_PROPERTY_NAME, value = "pretty")
@ConfigurationParameter(key = GLUE_PROPERTY_NAME, value = "com.example.fantasygame.api.module.hero")
// Scenarios tagged @todo are written but not implemented yet
@ConfigurationParameter(key = FILTER_TAGS_PROPERTY_NAME, value = "not @todo")
public class HeroProfileAcceptanceTest {
    // Cette classe reste vide. Elle sert uniquement de point d'entrée pour JUnit.
}
