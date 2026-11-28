package com.store.utils;

import com.store.pages.RegistrationData;
import org.testng.Assert;

/** Reusable end-to-end building blocks shared by the feature test classes. */
public final class TestFlows {

    private TestFlows() {
    }

    public static RegistrationData registerNewUser(BaseTest test) {
        test.homePage.clickRegister();
        RegistrationData data = test.registerPage.fillOutFormWithFakeData();
        test.registerPage.clickRegister();
        Assert.assertEquals(test.registerPage.verifyMessage(), "Your registration completed",
                "Precondition: the new user must be registered");
        test.driver.get(Config.APP_URL);
        return data;
    }

    public static void login(BaseTest test, String email, String password) {
        test.homePage.clickLogin();
        test.loginPage.fillOutFormWithDataProvider(email, password);
        test.loginPage.clickLogin();
        Assert.assertTrue(test.loginPage.isLoggedIn(), "Precondition: login failed for " + email);
    }

    /** Adds the first featured product and returns its displayed price. */
    public static String addFirstFeaturedProductToCart(BaseTest test) {
        test.productPage.openFirstFeaturedProduct();
        String price = test.productPage.getProductPrice();
        Assert.assertTrue(test.productPage.isAddToCartButtonDisplayed(),
                "Precondition: the Add to cart button should be available");
        test.productPage.addToCart();
        return price;
    }
}
