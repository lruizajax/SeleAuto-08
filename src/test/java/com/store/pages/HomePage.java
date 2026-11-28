package com.store.pages;

import com.store.utils.AllureUtils;
import com.store.utils.MenuCategory;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** Page Object for the Demo Web Shop home page. */
public class HomePage extends BasePage {

    private static final By IMG_LOGO = By.className("header-logo");
    private static final By INPUT_SEARCH = By.id("small-searchterms");
    private static final By LINK_REGISTER = By.linkText("Register");
    private static final By LINK_LOGIN = By.linkText("Log in");
    private static final By LINK_LOGOUT = By.linkText("Log out");
    private static final By FOOTER = By.className("footer");
    private static final By PRODUCT_GRID = By.cssSelector(".product-grid");

    public HomePage(WebDriver driver) {
        super(driver);
    }

    @Step("Verify the main logo is displayed")
    public boolean verifyLogoIsDisplayed() {
        return isDisplayedElement(IMG_LOGO);
    }

    @Step("Verify the logo and attach a screenshot")
    public boolean verifyLogoWithEvidence() {
        boolean displayed = verifyLogoIsDisplayed();
        AllureUtils.captureScreenshot(driver, displayed
                ? "Home page - logo visible" : "Home page - logo missing");
        return displayed;
    }

    @Step("Verify the search input is displayed and enabled")
    public boolean verifyInputSearchIsDisplayed() {
        return isDisplayedElement(INPUT_SEARCH) && find(INPUT_SEARCH).isEnabled();
    }

    @Step("Search for: {query}")
    public void search(String query) {
        type(INPUT_SEARCH, query);
        submit(INPUT_SEARCH);
    }

    @Step("Click the Register link")
    public void clickRegister() {
        click(LINK_REGISTER);
    }

    @Step("Click the Log in link")
    public void clickLogin() {
        click(LINK_LOGIN);
    }

    @Step("Verify the footer is displayed")
    public boolean verifyFooterIsDisplayed() {
        return isDisplayedElement(FOOTER);
    }

    @Step("Verify the featured products section is displayed")
    public boolean verifyFeaturedProductsAreDisplayed() {
        return isDisplayedElement(PRODUCT_GRID);
    }

    @Step("Verify all top menu categories are displayed")
    public boolean verifyMenuOptions() {
        boolean allDisplayed = true;
        for (MenuCategory category : MenuCategory.values()) {
            allDisplayed &= isDisplayedElement(menuLocator(category));
        }
        return allDisplayed;
    }

    @Step("Open the category: {category}")
    public void openCategory(MenuCategory category) {
        click(menuLocator(category));
        visible(By.tagName("h1"));
    }

    @Step("Verify the user is logged in")
    public boolean isUserLoggedIn() {
        return isDisplayedElement(LINK_LOGOUT);
    }

    public String getTitle() {
        return driver.getTitle();
    }

    private static By menuLocator(MenuCategory category) {
        return By.xpath("//ul[@class='top-menu']//a[normalize-space(.)='"
                + category.getLabel() + "']");
    }
}
