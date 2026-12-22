package com.framework.steps;

import com.framework.pages.LoginPage;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;

public class LoginSteps {

    private LoginPage loginPage;

    @Given("the app is launched")
    public void theAppIsLaunched() {
        loginPage = new LoginPage();
    }

    @When("the user logs in as {string}")
    public void theUserLogsInAs(String user) {
        String password = System.getenv("APP_PASSWORD");
        if (password == null || password.isBlank()) throw new IllegalStateException("Set the APP_PASSWORD environment variable");
        loginPage.login(user, password);
    }

    @Then("the home screen is displayed")
    public void theHomeScreenIsDisplayed() {
        Assert.assertTrue(loginPage.isHomeVisible(), "Home screen header not visible after login");
    }
}
