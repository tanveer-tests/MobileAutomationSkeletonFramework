package com.framework.runners;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;

@CucumberOptions(
        features = "src/test/resources/features",
        glue = "com.framework",
        plugin = {"pretty", "io.qameta.allure.cucumber8jvm.AllureCucumber8Jvm"}
)
public class TestRunner extends AbstractTestNGCucumberTests {
}
