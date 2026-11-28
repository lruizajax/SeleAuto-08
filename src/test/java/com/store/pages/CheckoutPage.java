package com.store.pages;

import com.store.utils.Config;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;

/** Page Object for the one-page checkout flow. */
public class CheckoutPage extends BasePage {

    private static final By CHECKOUT_BODY = By.cssSelector(".checkout-page, .order-summary-content");
    private static final By STEP_TITLES = By.cssSelector(".step-title");
    private static final By CONTINUE_BUTTON =
            By.cssSelector(".checkout-page input[type='button'][value='Continue']");
    private static final By PLACE_ORDER = By.cssSelector("#place-order");
    private static final By LOGIN_FORM = By.id("Email");
    private static final By ORDER_RESULT = By.cssSelector(".order-completed-page, .page-body");

    public CheckoutPage(WebDriver driver) {
        super(driver);
    }

    @Step("Open the checkout page directly")
    public void open() {
        driver.get(Config.APP_URL + "/checkout");
    }

    @Step("Verify checkout redirected to the login page")
    public boolean isRedirectedToLogin() {
        return driver.getCurrentUrl().contains("/login") && isDisplayedElement(LOGIN_FORM);
    }

    @Step("Verify the checkout page is displayed")
    public boolean isDisplayed() {
        return isDisplayedElement(CHECKOUT_BODY);
    }

    @Step("Read the visible checkout step titles")
    public List<String> getStepTitles() {
        return driver.findElements(STEP_TITLES).stream().map(WebElement::getText).toList();
    }

    @Step("Complete every checkout step until Place order is available")
    public void completeSteps() {
        for (int i = 0; i < 8; i++) {
            if (isPresent(PLACE_ORDER)) {
                return;
            }
            if (!isPresent(CONTINUE_BUTTON)) {
                return;
            }
            click(CONTINUE_BUTTON);
        }
    }

    @Step("Place the order")
    public void placeOrder() {
        click(PLACE_ORDER);
    }

    @Step("Verify the order confirmation is displayed")
    public boolean isOrderPlaced() {
        String body = text(ORDER_RESULT);
        return body.contains("successfully processed") || body.contains("Thank you");
    }

    private boolean isPresent(By locator) {
        List<WebElement> elements = driver.findElements(locator);
        return !elements.isEmpty() && elements.get(0).isDisplayed();
    }
}
