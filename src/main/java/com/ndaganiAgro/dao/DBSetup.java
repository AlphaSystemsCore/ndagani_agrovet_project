package com.ndaganiAgro.dao;

import com.ndaganiAgro.model.Role;
import com.ndaganiAgro.model.User;
import com.ndaganiAgro.util.PasswordHandler;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.Statement;

// Run once from the IDE. Loads schema.sql then seeds correct PBKDF2 hashes.
public class DBSetup {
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

        // 2) Fix the seed users' hashes with real PBKDF2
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