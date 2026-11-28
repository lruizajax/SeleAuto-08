package com.store.tests;

import com.store.utils.BaseTest;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Owner;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.testng.Assert;
import org.testng.annotations.Test;

/** Smoke tests for the home page. */
public class HomeTest extends BaseTest {

    @Test
    @Epic("Ecommerce App")
    @Feature("Home Page")
    @Story("The main logo is displayed on the home page")
    @Description("Verify that the main logo is displayed on the home page")
    @Severity(SeverityLevel.NORMAL)
    @Owner("John Doe")
    public void verifyMainLogo() {
        Assert.assertTrue(homePage.verifyLogoIsDisplayed(),
                "The main logo should be visible on the home page");
    }

    @Test
    @Epic("Ecommerce App")
    @Feature("Home Page")
    @Story("The search input is displayed on the home page")
    @Description("Verify that the search input is displayed and enabled")
    @Severity(SeverityLevel.BLOCKER)
    @Owner("Jennifer Smith")
    public void verifyInputSearch() {
        Assert.assertTrue(homePage.verifyInputSearchIsDisplayed(),
                "The search input should be visible and enabled");
    }

    @Test
    @Epic("Ecommerce App")
    @Feature("Home Page")
    @Story("The top header menu is displayed on the home page")
    @Description("Verify that all top menu categories are available")
    @Severity(SeverityLevel.CRITICAL)
    @Owner("Michael Johnson")
    public void verifyTopHeaderMenu() {
        Assert.assertTrue(homePage.verifyMenuOptions(),
                "At least one top menu category is missing");
    }

    @Test
    @Epic("Ecommerce App")
    @Feature("Home Page")
    @Story("The logo evidence is attached to the report")
    @Description("Verify the logo and capture a screenshot as evidence")
    @Severity(SeverityLevel.MINOR)
    @Owner("Sarah Davis")
    public void verifyLogoWithEvidence() {
        Assert.assertTrue(homePage.verifyLogoWithEvidence(),
                "The logo must be visible to capture meaningful evidence");
    }

    @Test
    @Epic("Ecommerce App")
    @Feature("Home Page")
    @Story("The footer copyright is displayed on the home page")
    @Description("Verify that the footer is displayed")
    @Severity(SeverityLevel.TRIVIAL)
    @Owner("Test Automation Team")
    public void verifyFooterCopyright() {
        Assert.assertTrue(homePage.verifyFooterIsDisplayed(), "The footer should be visible");
    }

    @Test
    @Epic("Ecommerce App")
    @Feature("Home Page")
    @Story("The home page title matches the expected value")
    @Description("Verify the browser title of the home page")
    @Severity(SeverityLevel.TRIVIAL)
    @Owner("Test Automation Team")
    public void verifyHomePageTitle() {
        Assert.assertEquals(homePage.getTitle(), "Demo Web Shop");
    }

    @Test
    @Epic("Ecommerce App")
    @Feature("Home Page")
    @Story("The featured products section is displayed")
    @Description("Verify that the featured products section is displayed")
    @Severity(SeverityLevel.MINOR)
    @Owner("Test Automation Team")
    public void verifyFeaturedProducts() {
        Assert.assertTrue(homePage.verifyFeaturedProductsAreDisplayed(),
                "The featured products grid should be visible");
    }
}
