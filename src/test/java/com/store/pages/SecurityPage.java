package com.store.pages;

import com.store.utils.Config;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** Helpers for the security test scenarios. */
public class SecurityPage extends BasePage {

    private static final By SEARCH_INPUT = By.id("small-searchterms");
    private static final By SEARCH_BUTTON = By.cssSelector("input[value='Search']");
    private static final By EMAIL_FIELD = By.id("Email");

    public SecurityPage(WebDriver driver) {
        super(driver);
    }

    @Step("Submit a payload through the search box")
    public void search(String payload) {
        type(SEARCH_INPUT, payload);
        click(SEARCH_BUTTON);
    }

    @Step("Get the current page source")
    public String getPageSource() {
        return driver.getPageSource();
    }

    @Step("Verify the raw script payload is not reflected in the page")
    public boolean isRawScriptReflected(String payload) {
        return getPageSource().contains("<script>" + payload + "</script>")
                || getPageSource().contains(payload);
    }

    @Step("Verify the browser is on the login page")
    public boolean isLoginPage() {
        return driver.getCurrentUrl().contains("/login") && isDisplayedElement(EMAIL_FIELD);
    }

    @Step("Clear session cookies and request the account page")
    public void clearSessionAndOpenAccount() {
        driver.manage().deleteAllCookies();
        driver.get(Config.APP_URL + "/customer/info");
    }
}
