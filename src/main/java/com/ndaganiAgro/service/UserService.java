package com.ndaganiAgro.service;

import com.ndaganiAgro.dao.UserDao;
import com.ndaganiAgro.dao.UserDaoImpl;
import com.ndaganiAgro.model.Role;
import com.ndaganiAgro.model.User;
import com.ndaganiAgro.util.PasswordHandler;

/**
 * Handles user login authentication, role verification, and failed login lockouts.
 */
public class UserService {
    private final UserDao userDao = new UserDaoImpl();
    private final LoginAttemptTracker tracker = new LoginAttemptTracker();

    /**
     * Checks the user's username, password, and role to log them in.
     * Tracks failed attempts and locks the account temporarily after too many wrong tries.
     *
     * @param username      the username entered by the user
     * @param plainPassword the plain-text password entered by the user
     * @param role          the role selected on the login screen
     * @return the matching {@link User} if login succeeds
     * @throws IllegalArgumentException if fields are blank or credentials are wrong
     * @throws IllegalStateException    if the account is locked due to failed attempts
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
