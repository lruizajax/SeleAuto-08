package com.store.utils;

import java.util.Locale;

/**
 * Centralised configuration for the test suite.
 *
 * <p>Values are resolved in this order:</p>
 * <ol>
 *     <li>JVM system property (e.g. {@code -Dbrowser=firefox})</li>
 *     <li>Environment variable with the {@code AUTO_} prefix (e.g. {@code AUTO_BROWSER})</li>
 *     <li>Default value declared here</li>
 * </ol>
 */
public final class Config {

    private Config() {
    }

    public static final String APP_URL = get("app.url", "https://demowebshop.tricentis.com");
    public static final String GRID_URL = get("grid.url", "http://localhost:4444/wd/hub");
    public static final String BROWSER = get("browser", "chrome");
    public static final boolean HEADLESS = Boolean.parseBoolean(get("headless", "false"));
    public static final int TIME_OUT = getInt("timeout.seconds", 30);
    public static final int RETRY_COUNT = getInt("retry.count", 2);
    public static final String USERS_FILE = get("users.file", "users.csv");

    public static final String DB_URL = get("db.url", "jdbc:mysql://localhost:3306/selenium");
    public static final String DB_USER = get("db.user", "root");
    public static final String DB_PASSWORD = get("db.password", "");
    public static final boolean DB_VALIDATION = Boolean.parseBoolean(get("db.validation", "false"));

    public static final String LOGIN_EMAIL = get("login.email", "");
    public static final String LOGIN_PASSWORD = get("login.password", "");

    public static String get(String key, String defaultValue) {
        String value = System.getProperty(key);
        if (isBlank(value)) {
            String envName = "AUTO_" + key.toUpperCase(Locale.ROOT)
                    .replace('.', '_').replace('-', '_');
            value = System.getenv(envName);
        }
        return isBlank(value) ? defaultValue : value;
    }

    public static int getInt(String key, int defaultValue) {
        try {
            return Integer.parseInt(get(key, String.valueOf(defaultValue)));
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
