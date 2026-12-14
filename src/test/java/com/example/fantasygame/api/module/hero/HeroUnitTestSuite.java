package com.example.fantasygame.api.module.hero;

import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.SelectPackages;
import org.junit.platform.suite.api.Suite;

// Unit and web tests of the hero module only (not Cucumber): mvn test -Dtest=HeroUnitTestSuite
@Suite
@IncludeEngines("junit-jupiter")
@SelectPackages("com.example.fantasygame.api.module.hero")
public class HeroUnitTestSuite {
}
