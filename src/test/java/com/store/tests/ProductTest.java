package com.store.tests;

import com.store.pages.CartPage;
import com.store.utils.BaseTest;
import com.store.utils.MenuCategory;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.testng.Assert;
import org.testng.annotations.Test;

/** Tests for product listings and product detail pages. */
public class ProductTest extends BaseTest {

    @Test(groups = "smoke")
    @Severity(SeverityLevel.NORMAL)
    @Epic("Ecommerce App")
    @Feature("Product Page")
    @Story("Product details are displayed")
    @Description("Verify that title, price and Add to cart button are shown for a product")
    public void verifyProductDetails() {
        productPage.openFirstProductOf(MenuCategory.BOOKS);

        Assert.assertFalse(productPage.getProductTitle().trim().isEmpty(),
                "The product title should not be empty");
        Assert.assertFalse(productPage.getProductPrice().trim().isEmpty(),
                "The product price should not be empty");
        Assert.assertTrue(productPage.isAddToCartButtonDisplayed(),
                "The Add to cart button should be displayed");
    }

    @Test
    @Severity(SeverityLevel.MINOR)
    @Epic("Ecommerce App")
    @Feature("Product Page")
    @Story("Product price has a valid format")
    @Description("Verify that the displayed product price can be parsed as an amount")
    public void verifyProductPriceFormat() {
        productPage.openFirstFeaturedProduct();
        double price = CartPage.toAmount(productPage.getProductPrice());
        Assert.assertTrue(price > 0, "The product price should be greater than zero");
    }

    @Test
    @Severity(SeverityLevel.CRITICAL)
    @Epic("Ecommerce App")
    @Feature("Product Page")
    @Story("A product can be added to the cart")
    @Description("Verify the confirmation shown after adding a product to the cart")
    public void verifyAddToCartFromProductPage() {
        productPage.openFirstFeaturedProduct();
        productPage.addToCart();
        Assert.assertTrue(productPage.isAddedToCartNotificationDisplayed(),
                "A success notification should be displayed after adding to the cart");
    }
}
