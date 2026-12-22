package com.framework.hooks;

import com.framework.driver.DriverManager;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import org.openqa.selenium.OutputType;

public class Hooks {

    @Before
    public void startDriver() {
        DriverManager.start();
    }

    @After
    public void tearDown(Scenario scenario) {
        try {
            // Scenario.attach is picked up by the Allure Cucumber plugin as an attachment.
            if (scenario.isFailed() && DriverManager.isStarted()) {
                scenario.attach(DriverManager.get().getScreenshotAs(OutputType.BYTES), "image/png", "failure-screenshot");
            }
        } finally {
            DriverManager.quit();
        }
    }
}
