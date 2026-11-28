package com.store.tests;

import com.store.utils.BaseTest;
import com.store.utils.DataProviders;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.testng.Assert;
import org.testng.annotations.Test;

/** Functional tests for the login flow. */
public class LoginTest extends BaseTest {

    @Test(dataProvider = "dpFromCsv", dataProviderClass = DataProviders.class)
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify the login result matches the expectation declared in users.csv")
    @Epic("Ecommerce App")
    @Feature("Login")
    @Story("Login with the credentials declared in the data file")
    public void doLoginTestWithDataProvider(String username, String password, String expected) {
        homePage.clickLogin();
        loginPage.fillOutFormWithDataProvider(username, password);
        loginPage.clickLogin();

        boolean loggedIn = loginPage.isLoggedIn();
        if ("success".equalsIgnoreCase(expected)) {
            Assert.assertTrue(loggedIn, "Login should succeed for " + username);
        } else {
            Assert.assertFalse(loggedIn, "Login should fail for " + username);
            Assert.assertFalse(loginPage.getLoginErrorMessage().trim().isEmpty(),
                    "A failed login should display an error message");
        }
    }

    @Test
    @Severity(SeverityLevel.TRIVIAL)
    @Description("Verify that the login button is displayed on the login page")
    @Epic("Ecommerce App")
    @Feature("Login")
    @Story("Login page elements")
    public void verifyLoginButtonIsDisplayed() {
        homePage.clickLogin();
        Assert.assertTrue(loginPage.verifyLoginButtonIsDisplayed());
    }

    @Test
    @Severity(SeverityLevel.TRIVIAL)
    @Description("Verify that the forgot password link is displayed")
    @Epic("Ecommerce App")
    @Feature("Login")
    @Story("Login page elements")
    public void verifyForgotPasswordLink() {
        homePage.clickLogin();
        Assert.assertTrue(loginPage.verifyForgotPasswordLinkIsDisplayed());
    }

    @Test
    @Severity(SeverityLevel.TRIVIAL)
    @Description("Verify that the remember me checkbox is displayed")
    @Epic("Ecommerce App")
    @Feature("Login")
    @Story("Login page elements")
    public void verifyRememberMeCheckbox() {
        homePage.clickLogin();
        Assert.assertTrue(loginPage.verifyRememberMeCheckboxIsDisplayed());
    }

    @Test
    @Severity(SeverityLevel.MINOR)
    @Description("Verify that login with invalid credentials shows an error message")
    @Epic("Ecommerce App")
    @Feature("Login")
    @Story("Invalid credentials are rejected")
    public void verifyLoginWithInvalidCredentials() {
        homePage.clickLogin();
        loginPage.fillOutFormWithInvalidEmail();
        loginPage.clickLogin();
        Assert.assertFalse(loginPage.isLoggedIn(), "Malformed credentials must not authenticate");
        Assert.assertFalse(loginPage.getLoginErrorMessage().trim().isEmpty(),
                "An error message should be displayed");
    }
}
