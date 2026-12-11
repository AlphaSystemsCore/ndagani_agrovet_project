package com.ndaganiAgro.service;

import com.ndaganiAgro.dao.UserDao;
import com.ndaganiAgro.dao.UserDaoImpl;
import com.ndaganiAgro.model.Role;
import com.ndaganiAgro.model.User;
import com.ndaganiAgro.util.PasswordHandler;

/**
 * Authenticates a user based on their username, plaintext password, and assigned role.
 *
 * @param username      the unique username of the user attempting to log in
 * @param plainPassword the raw, unhashed password entered by the user
 * @param role          the expected {@link Role} associated with the user account
 * @return the authenticated {@link User} object if credentials and role are valid
 * @throws IllegalArgumentException if {@code username} or {@code plainPassword} is null/blank,
 *                                  or if authentication fails
 * @throws IllegalStateException    if the user account is currently locked out
 */



public class UserService {
    private final UserDao userDao = new UserDaoImpl();
    private final LoginAttemptTracker tracker = new LoginAttemptTracker();
   
    /**
     * Authenticates a user based on their username, plaintext password, and assigned role.
     * <p>
     * Validates input parameters, checks if the account is temporarily locked due to
     * repeated failed attempts, verifies the password hash, and updates the login
     * attempt tracker accordingly.
     * </p>
     *
     * @param username      the unique username of the user attempting to log in
     * @param plainPassword the raw, unhashed password entered by the user
     * @param role          the expected {@link Role} associated with the user account
     * @return the authenticated {@link User} object if credentials and role are valid
     * @throws IllegalArgumentException if {@code username} or {@code plainPassword} is null/blank,
     *                                  or if authentication fails (includes remaining attempts in message)
     * @throws IllegalStateException    if the user account is currently locked out (message formatted
     *                                  as {@code "LOCKED:<remainingSeconds>"})
     */

    public User login(String username, String plainPassword, Role role) {
        if (username == null || username.isBlank() || plainPassword == null || plainPassword.isBlank()) {
            throw new IllegalArgumentException("Enter username and password");
        }
        if (tracker.isLocked(username)) {
            throw new IllegalStateException("LOCKED:" + tracker.remainingSeconds(username));
        }
        User u = userDao.findByUsername(username);
        boolean ok = u != null
                && u.getRole() == role
                && PasswordHandler.verify(plainPassword, u.getPasswordHash());
        if (ok) { tracker.reset(username); return u; }

        tracker.fail(username);
        if (tracker.isLocked(username)) {
            throw new IllegalStateException("LOCKED:" + tracker.remainingSeconds(username));
        }
        throw new IllegalArgumentException("Invalid credentials. Attempts left: " + tracker.attemptsLeft(username));
    }
}