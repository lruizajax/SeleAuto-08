package com.store.utils;

import org.testng.annotations.DataProvider;

import java.io.IOException;

/** Data providers shared by the test classes. */
public class DataProviders {

    /**
     * Rows of {@code users.csv}: email, password and expected outcome ("success"/"failure").
     */
    @DataProvider(name = "dpFromCsv")
    public static Object[][] getUserCredentials() throws IOException {
        Object[][] rows = CsvData.getDataFromCsv(Config.USERS_FILE);
        Object[][] result = new Object[rows.length][3];
        for (int i = 0; i < rows.length; i++) {
            Object[] row = rows[i];
            result[i] = new Object[]{
                    row[0],
                    row[1],
                    row.length > 2 ? row[2] : "success"
            };
        }
        return result;
    }

    /** Payloads used by the security tests. */
    @DataProvider(name = "dpInjectionPayloads")
    public static Object[][] getInjectionPayloads() {
        return new Object[][]{
                {"' OR '1'='1"},
                {"admin'--"},
                {"\" OR 1=1 --"}
        };
    }
}
