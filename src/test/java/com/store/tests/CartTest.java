package com.store.tests;

import com.store.pages.CartPage;
import com.store.utils.BaseTest;
import com.store.utils.TestFlows;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Owner;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.testng.Assert;
import org.testng.annotations.Test;

/** Tests for adding, inspecting and removing cart items. */
public class CartTest extends BaseTest {

    @Test
    @Severity(SeverityLevel.BLOCKER)
    @Epic("Ecommerce App")
    @Feature("Cart")
    @Story("Adding items to the cart works correctly")
    @Owner("Pedro Rojas")
    public void verifyAddToCart() {
        TestFlows.addFirstFeaturedProductToCart(this);
        cartPage.open();
        Assert.assertTrue(cartPage.getItemCount() >= 1, "The cart should contain at least one item");
        Assert.assertFalse(cartPage.getItemNames().isEmpty(), "Cart items should have a name");
    }

    @Test
    @Severity(SeverityLevel.MINOR)
    @Epic("Ecommerce App")
    @Feature("Cart")
    @Story("Removing items from the cart works correctly")
    @Owner("Diana Rojas")
    public void verifyRemoveFromCart() {
        TestFlows.addFirstFeaturedProductToCart(this);
        cartPage.open();
        Assert.assertTrue(cartPage.getItemCount() >= 1, "Precondition: the cart must not be empty");

        cartPage.removeAll();
        Assert.assertTrue(cartPage.isEmpty(), "The cart should be empty after removing all items");
    }

    @Test
    @Severity(SeverityLevel.TRIVIAL)
    @Epic("Ecommerce App")
    @Feature("Cart")
    @Story("Cart total calculation is correct")
    @Owner("Carlos Alvarez")
    public void verifyCartTotalCalculation() {
        String productPrice = TestFlows.addFirstFeaturedProductToCart(this);
        cartPage.open();

        double price = CartPage.toAmount(productPrice);
        double total = CartPage.toAmount(cartPage.getTotal());
        Assert.assertTrue(total >= price,
                "Cart total (" + total + ") should not be lower than the product price (" + price + ")");
    }

    @Test
    @Severity(SeverityLevel.BLOCKER)
    @Epic("Ecommerce App")
    @Feature("Cart")
    @Story("Cart page loads and displays correctly")
    @Owner("Juana Cabrera")
    public void verifyCartPageLoads() {
        cartPage.open();
        Assert.assertTrue(cartPage.isDisplayed(), "The shopping cart page should be displayed");
    }

    @Test
    @Severity(SeverityLevel.CRITICAL)
    @Epic("Ecommerce App")
    @Feature("Cart")
    @Story("Cart item quantity counter displays correctly")
    @Owner("Nuria Guerra")
    public void verifyCartItemCounter() {
        TestFlows.addFirstFeaturedProductToCart(this);
        cartPage.open();

        String quantity = cartPage.getFirstItemQuantity();
        Assert.assertNotNull(quantity, "The quantity input should exist");
        Assert.assertTrue(Integer.parseInt(quantity) >= 1,
                "The quantity counter should be at least 1, but was " + quantity);
    }
}
