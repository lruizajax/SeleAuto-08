package com.store.pages;

import com.store.utils.Config;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** Page Object for the login page. */
public class LoginPage extends BasePage {

    private static final By INPUT_EMAIL = By.id("Email");
    private static final By INPUT_PASSWORD = By.id("Password");
    private static final By BUTTON_LOGIN = By.cssSelector(".login-button");
    private static final By DIV_MESSAGE = By.className("message-error");
    private static final By LINK_FORGOT_PASSWORD = By.linkText("Forgot password?");
    private static final By CHECK_REMEMBER_ME = By.id("RememberMe");
    private static final By LINK_LOGOUT = By.linkText("Log out");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    @Step("Fill the login form with the configured credentials")
    public void fillOutForm() {
        fillOutFormWithDataProvider(Config.LOGIN_EMAIL, Config.LOGIN_PASSWORD);
    }

    @Step("Fill the login form with email: {email}")
    public void fillOutFormWithDataProvider(String email, String password) {
        type(INPUT_EMAIL, email);
        type(INPUT_PASSWORD, password);
    }

    @Step("Fill the login form with a malformed email")
    public void fillOutFormWithInvalidEmail() {
        fillOutFormWithDataProvider("not-an-email", "wrongpass");
    }

    @Step("Verify the login button is displayed")
    public boolean verifyLoginButtonIsDisplayed() {
        return isDisplayedElement(BUTTON_LOGIN);
    }

    @Step("Verify the forgot password link is displayed")
    public boolean verifyForgotPasswordLinkIsDisplayed() {
        return isDisplayedElement(LINK_FORGOT_PASSWORD);
    }

    @Step("Verify the remember me checkbox is displayed")
    public boolean verifyRememberMeCheckboxIsDisplayed() {
        return isDisplayedElement(CHECK_REMEMBER_ME);
    }

    @Step("Click the login button")
    public void clickLogin() {
        click(BUTTON_LOGIN);
    }

    @Step("Get the login error message")
    public String getLoginErrorMessage() {
        return text(DIV_MESSAGE);
    }

    @Step("Verify the session is authenticated")
    public boolean isLoggedIn() {
        return isDisplayedElement(LINK_LOGOUT);
    }
}
