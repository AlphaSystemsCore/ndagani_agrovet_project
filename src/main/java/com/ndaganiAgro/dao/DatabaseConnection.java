package com.ndaganiAgro.dao;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.util.Properties;

/**
 * Utility class that manages JDBC database connections for the application.
 * <p>
 * Lazily loads database configuration properties ({@code db.driver}, {@code db.url},
 * {@code db.user}, and {@code db.password}) from {@code db.properties} on the classpath
 * and provides active connections via {@link DriverManager}.
 * </p>
 */
public final class DatabaseConnection {
    private static final Properties PROPS = new Properties();
    private static boolean loaded = false;

    private DatabaseConnection() {}

    private static void load() {
        if (loaded) return;
        try (InputStream in = DatabaseConnection.class.getClassLoader()
                .getResourceAsStream("db.properties")) {
            if (in == null) throw new IllegalStateException("db.properties not found on classpath");
            PROPS.load(in);
            Class.forName(PROPS.getProperty("db.driver"));
            loaded = true;
        } catch (Exception e) {
            throw new RuntimeException("Failed to load DB config", e);
        }
    }

    /**
     * Establishes and returns a new active JDBC connection to the configured database.
     * <p>
     * Automatically triggers configuration loading on the first call before
     * requesting a connection from {@link DriverManager}.
     * </p>
     *
     * @return a new {@link Connection} instance to the database
     * @throws Exception if {@code db.properties} is missing, the JDBC driver fails to load,
     *                   or a database connection error occurs
     */
    public static Connection get() throws Exception {
        load();
        return DriverManager.getConnection(
                PROPS.getProperty("db.url"),
                PROPS.getProperty("db.user"),
                PROPS.getProperty("db.password"));
    }
}
