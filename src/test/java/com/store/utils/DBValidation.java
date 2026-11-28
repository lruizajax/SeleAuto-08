package com.store.utils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/** Optional database validations; connection details come from {@link Config}. */
public class DBValidation {

    private static final Logger LOGGER = LogManager.getLogger(DBValidation.class);
    private static final String FIND_CUSTOMER =
            "SELECT firstname FROM customers WHERE email = ?";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(Config.DB_URL, Config.DB_USER, Config.DB_PASSWORD);
    }

    /**
     * Returns the first name of the customer with the given email, or an empty
     * string when there is no such row. SQL failures are propagated instead of
     * being disguised as test data.
     */
    public String getUserByEmail(String email) {
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(FIND_CUSTOMER)) {
            statement.setString(1, email);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? resultSet.getString("firstname") : "";
            }
        } catch (SQLException e) {
            LOGGER.error("Error querying customer with email {}: {}", email, e.getMessage());
            throw new IllegalStateException("Database query failed: " + e.getMessage(), e);
        }
    }
}
