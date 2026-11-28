package com.store.tests;

import com.store.pages.RegistrationData;
import com.store.utils.BaseTest;
import com.store.utils.Config;
import com.store.utils.DataProviders;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.testng.Assert;
import org.testng.annotations.Test;

/** Security-oriented tests against the demo store. */
public class SecurityTest extends BaseTest {

    private static final String SCRIPT_PAYLOAD = "<script>alert('xss')</script>";

    @Test(dataProvider = "dpInjectionPayloads", dataProviderClass = DataProviders.class)
    @Severity(SeverityLevel.NORMAL)
    @Epic("Ecommerce App")
    @Feature("Security")
    @Story("SQL injection on login is rejected")
    @Description("Injection payloads must never authenticate a user")
    public void verifyLoginWithSQLInjection(String payload) {
        homePage.clickLogin();
        loginPage.fillOutFormWithDataProvider(payload, payload);
        loginPage.clickLogin();

        Assert.assertFalse(loginPage.isLoggedIn(), "Injection payload must not log the user in: " + payload);
        Assert.assertFalse(loginPage.getLoginErrorMessage().trim().isEmpty(),
                "A login error should be displayed for payload: " + payload);
    }

    @Test
    @Severity(SeverityLevel.NORMAL)
    @Epic("Ecommerce App")
    @Feature("Security")
    @Story("Script injection on registration is escaped")
    @Description("A script payload in the registration form must not be reflected as executable HTML")
    public void verifyRegisterWithScriptInjection() {
        homePage.clickRegister();
        registerPage.fillOutFormWithScriptInjection(SCRIPT_PAYLOAD);
        registerPage.clickRegister();

        Assert.assertEquals(registerPage.verifyMessage(), "Your registration completed");
        Assert.assertFalse(securityPage.isRawScriptReflected(SCRIPT_PAYLOAD),
                "The raw script payload should not appear in the resulting page source");
    }

    @Test
    @Severity(SeverityLevel.CRITICAL)
    @Epic("Ecommerce App")
    @Feature("Security")
    @Story("Password policy is enforced during registration")
    @Description("A weak password must be rejected by the registration form")
    public void verifyPasswordPolicyEnforced() {
        homePage.clickRegister();
        registerPage.fillOutFormWithWeakPassword("123");
        registerPage.clickRegister();

        Assert.assertFalse("Your registration completed".equals(registerPage.verifyMessageOrNull()),
                "A weak password should not allow registration");
        Assert.assertFalse(registerPage.getAnyErrorMessage().trim().isEmpty(),
                "A password validation error should be displayed");
    }

    @Test
    @Severity(SeverityLevel.CRITICAL)
    @Epic("Ecommerce App")
    @Feature("Security")
    @Story("Input sanitization prevents XSS on search")
    @Description("A script payload submitted to search must be escaped in the response")
    public void verifyInputSanitizationOnSearch() {
        securityPage.search(SCRIPT_PAYLOAD);
        Assert.assertFalse(securityPage.isRawScriptReflected(SCRIPT_PAYLOAD),
                "The search response should not contain the raw script payload");
    }

    @Test
    @Severity(SeverityLevel.BLOCKER)
    @Epic("Ecommerce App")
    @Feature("Security")
    @Story("Session is invalidated after cookies are removed")
    @Description("An authenticated session must not survive the removal of its cookies")
    public void verifySessionTimeout() {
        RegistrationData user = newUser();
        homePage.clickLogin();
        loginPage.fillOutFormWithDataProvider(user.email(), user.password());
        loginPage.clickLogin();
        Assert.assertTrue(loginPage.isLoggedIn(), "Precondition: login must succeed");

        securityPage.clearSessionAndOpenAccount();
        Assert.assertTrue(securityPage.isLoginPage(),
                "A request without session cookies should be redirected to login");
    }

    @Test
    @Severity(SeverityLevel.BLOCKER)
    @Epic("Ecommerce App")
    @Feature("Security")
    @Story("Connection uses HTTPS")
    @Description("Verify that the application is served over HTTPS")
    public void verifySecureConnection() {
        Assert.assertTrue(driver.getCurrentUrl().startsWith("https://"),
                "Expected an HTTPS URL but got " + driver.getCurrentUrl());
        Assert.assertTrue(Config.APP_URL.startsWith("https://"),
                "Configured application URL must use HTTPS");
    }

    private RegistrationData newUser() {
        homePage.clickRegister();
        RegistrationData data = registerPage.fillOutFormWithFakeData();
        registerPage.clickRegister();
        Assert.assertEquals(registerPage.verifyMessage(), "Your registration completed");
        driver.get(Config.APP_URL);
        return data;
    }
}
