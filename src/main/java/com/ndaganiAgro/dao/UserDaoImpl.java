package com.ndaganiAgro.dao;

import com.ndaganiAgro.model.Role;
import com.ndaganiAgro.model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

/**
 * JDBC implementation of {@link UserDao} for managing user accounts in the database.
 * <p>
 * Handles user retrieval by username, account creation, and password hash updates
 * against the {@code users} table using {@link DatabaseConnection}.
 * </p>
 */
public class UserDaoImpl implements UserDao {

    /**
     * Retrieves a user account from the database matching the given username.
     *
     * @param username the unique username to look up
     * @return the matching {@link User} object with its {@link Role} and password hash,
     *         or {@code null} if no matching user exists
     * @throws RuntimeException if a database access error occurs or the stored role name is invalid
     */
    @Override
    public User findByUsername(String username) {
        String sql = "SELECT user_id, username, password_hash, role FROM users WHERE username = ?";
        try (Connection c = DatabaseConnection.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new User(
                        rs.getInt("user_id"),
                        rs.getString("username"),
                        rs.getString("password_hash"),
                        Role.valueOf(rs.getString("role"))
                    );
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("findByUsername failed: " + e.getMessage(), e);
        }
        return null;
    }

    /**
     * Inserts a new user account record into the {@code users} table.
     *
     * @param u the {@link User} entity containing the username, hashed password, and assigned {@link Role}
     * @return {@code true} if the user record was inserted successfully; {@code false} otherwise
     * @throws RuntimeException if a database access error occurs (such as a duplicate username constraint)
     */
    @Override
    public boolean insert(User u) {
        String sql = "INSERT INTO users (username, password_hash, role) VALUES (?,?,?)";
        try (Connection c = DatabaseConnection.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, u.getUsername());
            ps.setString(2, u.getPasswordHash());
            ps.setString(3, u.getRole().name());
            return ps.executeUpdate() == 1;
        } catch (Exception e) {
            throw new RuntimeException("insert user failed: " + e.getMessage(), e);
        }
    }

    /**
     * Updates the stored password hash for an existing user identified by their database ID.
     *
     * @param userId  the primary key {@code user_id} of the user account to update
     * @param newHash the new cryptographic password hash to store
     * @return {@code true} if the password hash was updated; {@code false} if no user matched the ID
     * @throws RuntimeException if a database access error occurs
     */
    @Override
    public boolean updatePasswordHash(int userId, String newHash) {
        String sql = "UPDATE users SET password_hash = ? WHERE user_id = ?";
        try (Connection c = DatabaseConnection.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, newHash);
            ps.setInt(2, userId);
            return ps.executeUpdate() == 1;
        } catch (Exception e) {
            throw new RuntimeException("updatePasswordHash failed: " + e.getMessage(), e);
        }
    }
}
