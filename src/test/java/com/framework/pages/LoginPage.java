package com.framework.pages;

import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;

public class LoginPage extends BasePage {

    // Accessibility id works on Android (content-desc) and iOS (accessibilityIdentifier).
    private final By username = AppiumBy.accessibilityId("TODO_FILL_FROM_SOURCE_username");
    private final By password = AppiumBy.accessibilityId("TODO_FILL_FROM_SOURCE_password");
    private final By loginButton = AppiumBy.accessibilityId("TODO_FILL_FROM_SOURCE_login_button");
    private final By homeHeader = AppiumBy.accessibilityId("TODO_FILL_FROM_SOURCE_home_header");

    public void login(String user, String pass) {
        type(username, user);
        type(password, pass);
        click(loginButton);
    }

    public boolean isHomeVisible() {
        return isDisplayed(homeHeader);
    }
}
