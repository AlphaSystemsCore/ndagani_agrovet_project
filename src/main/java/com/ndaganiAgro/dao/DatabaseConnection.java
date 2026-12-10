package com.ndaganiAgro.dao;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.util.Properties;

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

    public static Connection get() throws Exception {
        load();
        return DriverManager.getConnection(
                PROPS.getProperty("db.url"),
                PROPS.getProperty("db.user"),
                PROPS.getProperty("db.password"));
    }
}