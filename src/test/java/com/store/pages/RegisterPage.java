package com.store.pages;

import com.github.javafaker.Faker;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;

/** Page Object for the new user registration page. */
public class RegisterPage extends BasePage {

    public static final String ERROR_MESSAGE_INVALID_EMAIL = "Email is required.";
    public static final String ERROR_MESSAGE_MISMATCH_PASSWORD =
            "The password and confirmation password do not match.";

    private static final By INPUT_GENDER = By.cssSelector("input#gender-male");
    private static final By GENDER_FEMALE = By.cssSelector("input#gender-female");
    private static final By INPUT_FIRST_NAME = By.id("FirstName");
    private static final By INPUT_LAST_NAME = By.id("LastName");
    private static final By INPUT_EMAIL = By.id("Email");
    private static final By INPUT_PASSWORD = By.cssSelector("#Password");
    private static final By INPUT_CONFIRM_PASSWORD = By.id("ConfirmPassword");
    private static final By BUTTON_REGISTER = By.id("register-button");
    private static final By DIV_MESSAGE = By.className("result");
    private static final By LABEL_FIRST_NAME = By.cssSelector("label[for='FirstName']");
    private static final By VALIDATION_SUMMARY = By.cssSelector(".validation-summary-errors");
    private static final By MESSAGE_ERROR = By.className("message-error");

    private final Faker faker = new Faker();

    public RegisterPage(WebDriver driver) {
        super(driver);
    }

    @Step("Fill the registration form with generated data")
    public RegistrationData fillOutFormWithFakeData() {
        return fillOutForm(
                faker.name().firstName(),
                faker.name().lastName(),
                faker.internet().emailAddress(),
                faker.internet().password(10, 12, true, true, true),
                true);
    }

    @Step("Fill the registration form with an empty email")
    public RegistrationData fillOutFormWithInvalidEmail() {
        return fillOutForm(
                faker.name().firstName(),
                faker.name().lastName(),
                "",
                faker.internet().password(10, 12, true, true, true),
                true);
    }

    @Step("Fill the registration form with mismatching passwords")
    public RegistrationData fillOutFormMisMatchPassword() {
        String password = faker.internet().password(10, 12, true, true, true);
        return fillOutForm(
                faker.name().firstName(),
                faker.name().lastName(),
                faker.internet().emailAddress(),
                password,
                true,
                password + "x");
    }

    @Step("Fill the registration form leaving the first name empty")
    public RegistrationData fillOutFormWithMissingData() {
        return fillOutForm(
                "",
                faker.name().lastName(),
                faker.internet().emailAddress(),
                faker.internet().password(10, 12, true, true, true),
                true);
    }

    @Step("Fill the registration form with a weak password: {password}")
    public RegistrationData fillOutFormWithWeakPassword(String password) {
        return fillOutForm(
                faker.name().firstName(),
                faker.name().lastName(),
                faker.internet().emailAddress(),
                password,
                true);
    }

    @Step("Fill the registration form with a script payload")
    public RegistrationData fillOutFormWithScriptInjection(String payload) {
        return fillOutForm(
                payload,
                faker.name().lastName(),
                faker.internet().emailAddress(),
                faker.internet().password(10, 12, true, true, true),
                true);
    }

    @Step("Verify the gender radio buttons are displayed")
    public boolean verifyGenderRadioButtonsAreDisplayed() {
        return isDisplayedElement(INPUT_GENDER) && isDisplayedElement(GENDER_FEMALE);
    }

    @Step("Verify the first name label is displayed")
    public boolean verifyFirstNameLabelIsDisplayed() {
        return isDisplayedElement(LABEL_FIRST_NAME);
    }

    @Step("Click the Register button")
    public void clickRegister() {
        click(BUTTON_REGISTER);
    }

    @Step("Get the registration result message")
    public String verifyMessage() {
        return text(DIV_MESSAGE);
    }

    /** Returns the result message only when it is already rendered (never waits). */
    public String verifyMessageOrNull() {
        List<WebElement> messages = driver.findElements(DIV_MESSAGE);
        return messages.isEmpty() ? null : messages.get(0).getText();
    }

    @Step("Get the email validation error")
    public String verifyErrorEmail() {
        return text(errorLabelFor("Email"));
    }

    @Step("Get the password mismatch error")
    public String verifyErrorMismatchPassword() {
        return text(errorLabelFor("ConfirmPassword"));
    }

    @Step("Get the first name validation error")
    public String verifyErrorFirstName() {
        return text(errorLabelFor("FirstName"));
    }

    @Step("Get any visible registration error")
    public String getAnyErrorMessage() {
        for (By locator : new By[]{VALIDATION_SUMMARY, MESSAGE_ERROR,
                errorLabelFor("Password"), errorLabelFor("ConfirmPassword")}) {
            try {
                String message = text(locator).trim();
                if (!message.isEmpty()) {
                    return message;
                }
            } catch (TimeoutException ignored) {
                // try the next error container
            }
        }
        return "";
    }

    public String getFirstNameValue() {
        return attribute(INPUT_FIRST_NAME, "value");
    }

    public String getEmailValue() {
        return attribute(INPUT_EMAIL, "value");
    }

    private RegistrationData fillOutForm(String firstName, String lastName, String email,
                                         String password, boolean selectGender) {
        return fillOutForm(firstName, lastName, email, password, selectGender, password);
    }

    private RegistrationData fillOutForm(String firstName, String lastName, String email,
                                         String password, boolean selectGender, String confirmation) {
        if (selectGender) {
            click(INPUT_GENDER);
        }
        type(INPUT_FIRST_NAME, firstName);
        type(INPUT_LAST_NAME, lastName);
        type(INPUT_EMAIL, email);
        type(INPUT_PASSWORD, password);
        type(INPUT_CONFIRM_PASSWORD, confirmation);
        return new RegistrationData(firstName, lastName, email, password);
    }

    private static By errorLabelFor(String field) {
        return By.xpath("//span[@data-valmsg-for='" + field + "']/span");
    }
}
