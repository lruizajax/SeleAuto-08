package com.store.utils;

import com.store.pages.CartPage;
import com.store.pages.CheckoutPage;
import com.store.pages.HomePage;
import com.store.pages.LoginPage;
import com.store.pages.ProductPage;
import com.store.pages.RegisterPage;
import com.store.pages.SecurityPage;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Optional;
import org.testng.annotations.Parameters;

import java.util.Locale;

/**
 * Common fixture for all test classes: creates one local browser session per
 * test method and initializes the page objects used by the tests.
 */
public class BaseTest {

    protected WebDriver driver;

    protected HomePage homePage;
    protected LoginPage loginPage;
    protected RegisterPage registerPage;
    protected ProductPage productPage;
    protected CartPage cartPage;
    protected CheckoutPage checkoutPage;
    protected SecurityPage securityPage;
    protected DBValidation dbValidation;

    @BeforeMethod(alwaysRun = true)
    @Parameters("browser")
    public void setup(@Optional("") String browser) {
        String selected = browser == null || browser.isBlank() ? Config.BROWSER : browser;
        driver = createLocalDriver(selected);
        driver.manage().window().maximize();
        driver.get(Config.APP_URL);

        homePage = new HomePage(driver);
        loginPage = new LoginPage(driver);
        registerPage = new RegisterPage(driver);
        productPage = new ProductPage(driver);
        cartPage = new CartPage(driver);
        checkoutPage = new CheckoutPage(driver);
        securityPage = new SecurityPage(driver);
        dbValidation = new DBValidation();
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        if (driver != null) {
            driver.quit();
            driver = null;
        }
    }

    /** Exposed for the failure listener, which lives outside this package. */
    public WebDriver getDriver() {
        return driver;
    }

    private static WebDriver createLocalDriver(String browser) {
        return switch (browser.trim().toLowerCase(Locale.ROOT)) {
            case "chrome" -> new ChromeDriver(chromeOptions());
            case "edge" -> new EdgeDriver(edgeOptions());
            case "firefox" -> new FirefoxDriver(firefoxOptions());
            default -> throw new IllegalArgumentException(
                    "Unsupported browser: " + browser + ". Use chrome, edge or firefox.");
        };
    }

    private static ChromeOptions chromeOptions() {
        ChromeOptions options = new ChromeOptions();
        if (Config.HEADLESS) {
            options.addArguments("--headless=new", "--disable-gpu", "--no-sandbox");
        }
        return options;
    }

    private static EdgeOptions edgeOptions() {
        EdgeOptions options = new EdgeOptions();
        if (Config.HEADLESS) {
            options.addArguments("--headless=new", "--disable-gpu", "--no-sandbox");
        }
        return options;
    }

    private static FirefoxOptions firefoxOptions() {
        FirefoxOptions options = new FirefoxOptions();
        if (Config.HEADLESS) {
            options.addArguments("-headless");
        }
        return options;
    }
}
