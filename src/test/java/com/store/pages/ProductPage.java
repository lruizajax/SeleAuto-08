package com.store.pages;

import com.store.utils.MenuCategory;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** Page Object for product listings and product detail pages. */
public class ProductPage extends BasePage {

    private static final By PRODUCT_LINKS = By.cssSelector(".product-grid .product-title a");
    private static final By PRODUCT_TITLE = By.cssSelector(".product-essential h1, h1");
    private static final By PRODUCT_PRICE = By.cssSelector(".product-variant-line .price, .price");
    private static final By ADD_TO_CART =
            By.cssSelector("#add-to-cart-button, input[value*='Add to cart']");
    private static final By SUCCESS_NOTIFICATION = By.cssSelector(".bar-notification.success");

    public ProductPage(WebDriver driver) {
        super(driver);
    }

    @Step("Open the first featured product")
    public void openFirstFeaturedProduct() {
        click(PRODUCT_LINKS);
        visible(PRODUCT_TITLE);
    }

    @Step("Open the first product of {category}")
    public void openFirstProductOf(MenuCategory category) {
        click(By.xpath("//ul[@class='top-menu']//a[normalize-space(.)='"
                + category.getLabel() + "']"));
        visible(By.tagName("h1"));
        click(PRODUCT_LINKS);
        visible(PRODUCT_TITLE);
    }

    @Step("Read the product title")
    public String getProductTitle() {
        return text(PRODUCT_TITLE);
    }

    @Step("Read the product price")
    public String getProductPrice() {
        return text(PRODUCT_PRICE);
    }

    @Step("Verify the Add to cart button is displayed")
    public boolean isAddToCartButtonDisplayed() {
        return isDisplayedElement(ADD_TO_CART);
    }

    @Step("Add the product to the cart")
    public void addToCart() {
        click(ADD_TO_CART);
    }

    @Step("Verify the Add to cart confirmation is displayed")
    public boolean isAddedToCartNotificationDisplayed() {
        return isDisplayedElement(SUCCESS_NOTIFICATION);
    }
}
