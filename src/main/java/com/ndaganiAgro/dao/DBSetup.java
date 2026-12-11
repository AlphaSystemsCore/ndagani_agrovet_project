package com.ndaganiAgro.dao;

import com.ndaganiAgro.model.Role;
import com.ndaganiAgro.model.User;
import com.ndaganiAgro.util.PasswordHandler;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.Statement;

/**
 * Utility class responsible for initializing the database schema and seeding default user accounts.
 * <p>
 * Executes DDL statements from {@code schema.sql} on the classpath and ensures default
 * system accounts ({@code cashier}, {@code supervisor}, and {@code admin}) exist with
 * properly hashed PBKDF2 passwords.
 * </p>
 */
public class DBSetup {

    /**
     * Entry point for running the database initialization and user seeding routine.
     * <p>
     * Reads {@code schema.sql}, splits statements on end-of-line semicolons to execute
     * them sequentially against the database, and updates or inserts default seed users
     * with hashed credentials.
     * </p>
     *
     * @param args command-line arguments (not used)
     * @throws Exception if {@code schema.sql} is missing from the classpath, a database
     *                   connection fails, or any SQL execution error occurs
     */
    public static void main(String[] args) throws Exception {
        // 1) Load schema.sql (splits on ';' at end-of-line)
        try (InputStream in = DBSetup.class.getClassLoader().getResourceAsStream("schema.sql")) {
            if (in == null) throw new IllegalStateException("schema.sql not found");
            String sql = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            try (Connection c = DatabaseConnection.get(); Statement st = c.createStatement()) {
                for (String stmt : sql.split(";\\s*\\n")) {
                    String s = stmt.trim();
                    if (!s.isEmpty()) st.execute(s);
                }
            }
        }
        System.out.println("Schema loaded.");

        UserDao dao = new UserDaoImpl();
        fixPassword(dao, "cashier",    "cashier123", Role.CASHIER);
        fixPassword(dao, "supervisor", "super123",   Role.SUPERVISOR);
        fixPassword(dao, "admin",      "admin123",   Role.ADMIN);
        System.out.println("Seed users rewritten with PBKDF2 hashes.");
    }

    private static void fixPassword(UserDao dao, String username, String plain, Role role) {
        User u = dao.findByUsername(username);
        if (u == null) {
            // insert if schema didn't create it
            dao.insert(new User(0, username, PasswordHandler.hash(plain), role));
        } else {
            dao.updatePasswordHash(u.getUserId(), PasswordHandler.hash(plain));
        }
    }
}
