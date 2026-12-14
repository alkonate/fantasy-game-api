package com.example.fantasygame.api.module.lobby;

import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.SelectPackages;
import org.junit.platform.suite.api.Suite;

// Unit and web tests of the lobby module only (not Cucumber): mvn test -Dtest=LobbyUnitTestSuite
@Suite
@IncludeEngines("junit-jupiter")
@SelectPackages("com.example.fantasygame.api.module.lobby")
public class LobbyUnitTestSuite {
}
