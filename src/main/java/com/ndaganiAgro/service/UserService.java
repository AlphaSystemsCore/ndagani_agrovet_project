package com.ndaganiAgro.service;

import com.ndaganiAgro.dao.UserDao;
import com.ndaganiAgro.dao.UserDaoImpl;
import com.ndaganiAgro.model.Role;
import com.ndaganiAgro.model.User;
import com.ndaganiAgro.util.PasswordHandler;

// Business rules: credentials check, 3-attempt lockout per username
public class UserService {
    private final UserDao userDao = new UserDaoImpl();
    private final LoginAttemptTracker tracker = new LoginAttemptTracker();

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