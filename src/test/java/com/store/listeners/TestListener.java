package com.store.listeners;

import com.store.utils.AllureUtils;
import com.store.utils.BaseTest;
import com.store.utils.Retry;
import org.openqa.selenium.WebDriver;
import org.testng.IAnnotationTransformer;
import org.testng.ITestListener;
import org.testng.ITestResult;
import org.testng.annotations.ITestAnnotation;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

/** Applies retries globally and attaches evidence when a test fails. */
public class TestListener implements ITestListener, IAnnotationTransformer {

    @Override
    @SuppressWarnings("rawtypes")
    public void transform(ITestAnnotation annotation, Class testClass,
                          Constructor testConstructor, Method testMethod) {
        annotation.setRetryAnalyzer(Retry.class);
    }

    @Override
    public void onTestFailure(ITestResult result) {
        Retry retry = (Retry) result.getMethod().getRetryAnalyzer(result);
        int attempt = retry != null ? retry.getCurrentAttempt() : 1;
        int maxRetry = retry != null ? retry.getMaxRetry() : 0;

        AllureUtils.attachText("Retry info", "Attempt " + attempt + " of " + (maxRetry + 1));

        WebDriver driver = getDriver(result);
        if (driver == null) {
            return;
        }

        try {
            AllureUtils.captureScreenshot(driver, "Failure - attempt " + attempt);
            if (retry == null || retry.isLastAttempt()) {
                AllureUtils.captureScreenshot(driver,
                        "Final failure - " + result.getMethod().getMethodName());
                AllureUtils.attachPageSource(driver);
            }
        } catch (RuntimeException e) {
            // A dead browser session must not mask the original test failure.
            AllureUtils.attachText("Evidence error", e.getMessage());
        }
    }

    private static WebDriver getDriver(ITestResult result) {
        Object instance = result.getInstance();
        if (!(instance instanceof BaseTest)) {
            return null;
        }
        try {
            return ((BaseTest) instance).getDriver();
        } catch (RuntimeException e) {
            return null;
        }
    }
}
