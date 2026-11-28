package com.store.tests;

import com.store.pages.RegistrationData;
import com.store.utils.BaseTest;
import com.store.utils.TestFlows;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.testng.Assert;
import org.testng.annotations.Test;

/** Tests for the checkout flow, including order placement. */
public class CheckoutTest extends BaseTest {

    @Test
    @Severity(SeverityLevel.BLOCKER)
    @Epic("Ecommerce App")
    @Feature("Checkout")
    @Story("Checkout flow is reachable for an authenticated user")
    @Description("Login, add a product and open the checkout page")
    public void verifyCheckoutFlow() {
        prepareCartWithUser();
        cartPage.checkout();
        Assert.assertTrue(checkoutPage.isDisplayed(), "The checkout page should be displayed");
    }

    @Test
    @Severity(SeverityLevel.NORMAL)
    @Epic("Ecommerce App")
    @Feature("Checkout")
    @Story("Checkout with missing authentication data")
    @Description("An unauthenticated checkout attempt should be redirected to login")
    public void verifyCheckoutWithMissingData() {
        checkoutPage.open();
        Assert.assertTrue(checkoutPage.isRedirectedToLogin(),
                "Checkout without authentication should redirect to the login page");
    }

    @Test
    @Severity(SeverityLevel.TRIVIAL)
    @Epic("Ecommerce App")
    @Feature("Checkout")
    @Story("Checkout page elements are displayed")
    @Description("Verify the checkout step titles are displayed")
    public void verifyCheckoutPageElements() {
        prepareCartWithUser();
        cartPage.checkout();
        Assert.assertFalse(checkoutPage.getStepTitles().isEmpty(),
                "At least one checkout step should be displayed");
    }

    @Test
    @Severity(SeverityLevel.MINOR)
    @Epic("Ecommerce App")
    @Feature("Checkout")
    @Story("Guest checkout availability")
    @Description("This demo store requires authentication, so guests are sent to the login page")
    public void verifyGuestCheckoutOption() {
        checkoutPage.open();
        Assert.assertTrue(checkoutPage.isRedirectedToLogin(),
                "Guest checkout is not offered: the user should be redirected to login");
    }

    @Test
    @Severity(SeverityLevel.BLOCKER)
    @Epic("Ecommerce App")
    @Feature("Checkout")
    @Story("An order can be placed successfully")
    @Description("Complete all checkout steps and place the order")
    public void verifyPlaceOrder() {
        prepareCartWithUser();
        cartPage.checkout();
        checkoutPage.completeSteps();
        checkoutPage.placeOrder();
        Assert.assertTrue(checkoutPage.isOrderPlaced(),
                "An order confirmation should be displayed after placing the order");
    }

    private void prepareCartWithUser() {
        RegistrationData user = TestFlows.registerNewUser(this);
        TestFlows.login(this, user.email(), user.password());
        TestFlows.addFirstFeaturedProductToCart(this);
        cartPage.open();
        Assert.assertTrue(cartPage.getItemCount() >= 1, "Precondition: the cart must contain a product");
    }
}
