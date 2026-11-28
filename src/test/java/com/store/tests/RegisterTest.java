package com.store.tests;

import com.store.pages.RegisterPage;
import com.store.pages.RegistrationData;
import com.store.utils.BaseTest;
import com.store.utils.Config;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.testng.Assert;
import org.testng.annotations.Test;

/** Functional tests for the registration flow. */
public class RegisterTest extends BaseTest {

    @Test
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify that a new user can register successfully")
    @Epic("Ecommerce App")
    @Feature("Register")
    @Story("Successful registration")
    public void verifyUserCanRegisterSuccessfully() {
        homePage.clickRegister();
        RegistrationData data = registerPage.fillOutFormWithFakeData();
        registerPage.clickRegister();

        Assert.assertEquals(registerPage.verifyMessage(), "Your registration completed");
        if (Config.DB_VALIDATION) {
            Assert.assertEquals(dbValidation.getUserByEmail(data.email()), data.firstName(),
                    "The registered user should exist in the database");
        }
    }

    @Test
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify that registration is rejected when the email is empty")
    @Epic("Ecommerce App")
    @Feature("Register")
    @Story("Registration validation")
    public void verifyUserCannotRegisterWithInvalidEmail() {
        homePage.clickRegister();
        registerPage.fillOutFormWithInvalidEmail();
        registerPage.clickRegister();
        Assert.assertEquals(registerPage.verifyErrorEmail(), RegisterPage.ERROR_MESSAGE_INVALID_EMAIL);
    }

    @Test
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify that mismatching passwords are rejected")
    @Epic("Ecommerce App")
    @Feature("Register")
    @Story("Registration validation")
    public void verifyUserCannotRegisterWithMismatchPassword() {
        homePage.clickRegister();
        registerPage.fillOutFormMisMatchPassword();
        registerPage.clickRegister();
        Assert.assertEquals(registerPage.verifyErrorMismatchPassword(),
                RegisterPage.ERROR_MESSAGE_MISMATCH_PASSWORD);
    }

    @Test
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify that a missing first name is rejected")
    @Epic("Ecommerce App")
    @Feature("Register")
    @Story("Registration validation")
    public void verifyUserCannotRegisterWithMissingData() {
        homePage.clickRegister();
        registerPage.fillOutFormWithMissingData();
        registerPage.clickRegister();
        Assert.assertFalse(registerPage.verifyErrorFirstName().trim().isEmpty(),
                "The first name field should show a validation error");
    }

    @Test
    @Severity(SeverityLevel.TRIVIAL)
    @Description("Verify that the gender radio buttons are displayed")
    @Epic("Ecommerce App")
    @Feature("Register")
    @Story("Registration form elements")
    public void verifyGenderRadioButtons() {
        homePage.clickRegister();
        Assert.assertTrue(registerPage.verifyGenderRadioButtonsAreDisplayed());
    }

    @Test
    @Severity(SeverityLevel.TRIVIAL)
    @Description("Verify that the first name label is displayed")
    @Epic("Ecommerce App")
    @Feature("Register")
    @Story("Registration form elements")
    public void verifyRegistrationFormLabels() {
        homePage.clickRegister();
        Assert.assertTrue(registerPage.verifyFirstNameLabelIsDisplayed());
    }

    @Test
    @Severity(SeverityLevel.MINOR)
    @Description("Verify that the registration fields keep the entered values")
    @Epic("Ecommerce App")
    @Feature("Register")
    @Story("Registration form elements")
    public void verifyRegistrationFormAcceptsInput() {
        homePage.clickRegister();
        RegistrationData data = registerPage.fillOutFormWithFakeData();
        Assert.assertEquals(registerPage.getFirstNameValue(), data.firstName());
        Assert.assertEquals(registerPage.getEmailValue(), data.email());
    }
}
