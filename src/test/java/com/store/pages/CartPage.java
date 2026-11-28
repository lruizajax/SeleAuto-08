package com.store.pages;

import com.store.utils.Config;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;

/** Page Object for the shopping cart. */
public class CartPage extends BasePage {

    private static final By CART_ITEMS = By.cssSelector("table.cart tbody tr");
    private static final By PRODUCT_NAMES = By.cssSelector("table.cart .product-name");
    private static final By QUANTITY = By.cssSelector("table.cart input.qty-input");
    private static final By REMOVE_CHECKBOX = By.cssSelector("input[name='removefromcart']");
    private static final By REMOVE_BUTTON = By.cssSelector("input[name='removecart']");
    private static final By TOTAL = By.cssSelector(".order-summary-content .total, .cart-footer .total");
    private static final By CHECKOUT_BUTTON =
            By.cssSelector("#checkout, input[value*='Checkout'], a.checkout-button");

    public CartPage(WebDriver driver) {
        super(driver);
    }

    @Step("Open the shopping cart page")
    public void open() {
        driver.get(Config.APP_URL + "/cart");
    }

    @Step("Verify the shopping cart page is displayed")
    public boolean isDisplayed() {
        return isDisplayedElement(By.cssSelector(".shopping-cart-page"))
                || driver.getPageSource().contains("Shopping Cart");
    }

    @Step("Count the items in the cart")
    public int getItemCount() {
        return driver.findElements(CART_ITEMS).size();
    }

    @Step("Read the names of the items in the cart")
    public List<String> getItemNames() {
        return driver.findElements(PRODUCT_NAMES).stream().map(WebElement::getText).toList();
    }

    @Step("Read the quantity of the first item")
    public String getFirstItemQuantity() {
        return attribute(QUANTITY, "value");
    }

    @Step("Read the cart total")
    public String getTotal() {
        return text(TOTAL);
    }

    @Step("Remove all items from the cart")
    public void removeAll() {
        List<WebElement> checkboxes = driver.findElements(REMOVE_CHECKBOX);
        if (checkboxes.isEmpty()) {
            return;
        }
        checkboxes.forEach(checkbox -> {
            if (!checkbox.isSelected()) {
                checkbox.click();
            }
        });
        click(REMOVE_BUTTON);
    }

    @Step("Verify the cart is empty")
    public boolean isEmpty() {
        return driver.findElements(CART_ITEMS).isEmpty()
                || driver.getPageSource().contains("Your Shopping Cart is empty!");
    }

    @Step("Click the checkout button")
    public void checkout() {
        click(CHECKOUT_BUTTON);
    }

    /** Strips currency symbols and separators so prices can be compared numerically. */
    public static double toAmount(String value) {
        String normalized = value.replaceAll("[^0-9.,]", "");
        int lastSeparator = Math.max(normalized.lastIndexOf('.'), normalized.lastIndexOf(','));
        if (lastSeparator >= 0 && normalized.length() - lastSeparator - 1 == 3) {
            normalized = normalized.substring(0, lastSeparator)
                    + normalized.substring(lastSeparator + 1);
        }
        normalized = normalized.replace(",", ".");
        try {
            return Double.parseDouble(normalized);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Not a numeric amount: " + value, e);
        }
    }
}
