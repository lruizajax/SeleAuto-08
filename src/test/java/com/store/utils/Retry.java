package com.store.utils;

import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;

/** Retry analyzer with a configurable number of extra attempts. */
public class Retry implements IRetryAnalyzer {

    private final int maxRetry = Config.RETRY_COUNT;
    private int count = 0;

    @Override
    public boolean retry(ITestResult result) {
        if (count < maxRetry) {
            count++;
            return true;
        }
        return false;
    }

    public boolean isLastAttempt() {
        return count >= maxRetry;
    }

    public int getCurrentAttempt() {
        return count + 1;
    }

    public int getMaxRetry() {
        return maxRetry;
    }
}
