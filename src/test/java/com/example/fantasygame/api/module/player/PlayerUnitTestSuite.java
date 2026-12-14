package com.example.fantasygame.api.module.player;

import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.SelectPackages;
import org.junit.platform.suite.api.Suite;

// Unit and web tests of the player module only (not Cucumber): mvn test -Dtest=PlayerUnitTestSuite
@Suite
@IncludeEngines("junit-jupiter")
@SelectPackages("com.example.fantasygame.api.module.player")
public class PlayerUnitTestSuite {
}
