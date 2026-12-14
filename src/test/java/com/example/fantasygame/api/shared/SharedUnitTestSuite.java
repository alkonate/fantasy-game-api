package com.example.fantasygame.api.shared;

import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.SelectPackages;
import org.junit.platform.suite.api.Suite;

// Unit and web tests of the shared kernel only: mvn test -Dtest=SharedUnitTestSuite
@Suite
@IncludeEngines("junit-jupiter")
@SelectPackages("com.example.fantasygame.api.shared")
public class SharedUnitTestSuite {
}
