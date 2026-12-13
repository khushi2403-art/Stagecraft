package com.stagecraft.storage;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Manages MySQL JDBC driver loading and database connections via DriverManager.
 * Supports environment variable overrides (STAGECRAFT_DB_URL, STAGECRAFT_DB_USER,
 * STAGECRAFT_DB_PASSWORD) with sensible local MySQL defaults.
 */
public class DatabaseConnection {
    private static final String DRIVER_CLASS = "com.mysql.cj.jdbc.Driver";

    private static final String DEFAULT_URL =
            "jdbc:mysql://localhost:3306/stagecraft_db?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String DEFAULT_USER = "root";
    private static final String DEFAULT_PASSWORD = "root";

    private static boolean driverLoaded = false;

    static {
        try {
            Class.forName(DRIVER_CLASS);
            driverLoaded = true;
        } catch (ClassNotFoundException e) {
            System.err.println(">> [DatabaseConnection] MySQL JDBC driver not found on classpath: " + e.getMessage());
        }
    }

    private DatabaseConnection() {
    }

    /**
     * Returns whether the MySQL Type-4 JDBC driver was successfully loaded.
     *
     * @return true if driver class is available, false otherwise
     */
    public static boolean isDriverLoaded() {
        return driverLoaded;
    }

    /**
     * Opens and returns a new JDBC Connection to the StageCraft MySQL database.
     *
     * @return active JDBC Connection
     * @throws SQLException if the driver is missing or connection fails
     */
    public static Connection getConnection() throws SQLException {
        if (!driverLoaded) {
            throw new SQLException("MySQL JDBC driver (" + DRIVER_CLASS + ") is not loaded. Add mysql-connector-j.jar to lib/.");
        }
        String url = getConfig("STAGECRAFT_DB_URL", DEFAULT_URL);
        String user = getConfig("STAGECRAFT_DB_USER", DEFAULT_USER);
        String password = getConfig("STAGECRAFT_DB_PASSWORD", DEFAULT_PASSWORD);
        return DriverManager.getConnection(url, user, password);
    }

    private static String getConfig(String envKey, String defaultValue) {
        String value = System.getenv(envKey);
        return (value != null && !value.trim().isEmpty()) ? value.trim() : defaultValue;
    }
}
