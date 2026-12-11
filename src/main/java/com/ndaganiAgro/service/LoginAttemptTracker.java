package com.ndaganiAgro.service;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

/**
 * Keeps track of failed login attempts per username and locks the account
 * for 30 seconds after 3 failed tries.
 */
public class LoginAttemptTracker {
    private static final int MAX = 3;
    private static final long LOCK_SECONDS = 30;

    private static class State { int fails; Instant lockUntil; }
    private final Map<String, State> map = new HashMap<>();

    /**
     * Checks if a username is currently locked out.
     * Clears the lock automatically if the 30 seconds have passed.
     *
     * @param u the username to check
     * @return true if the user is still locked out, false otherwise
     */
    public boolean isLocked(String u) {
        State s = map.get(u);
        if (s == null || s.lockUntil == null) return false;
        if (Instant.now().isAfter(s.lockUntil)) { map.remove(u); return false; }
        return true;
    }

    /**
     * Gets how many seconds are left before a locked user can try again.
     *
     * @param u the username to check
     * @return the remaining seconds, or 0 if not locked
     */
    public long remainingSeconds(String u) {
        State s = map.get(u);
        if (s == null || s.lockUntil == null) return 0;
        long left = java.time.Duration.between(Instant.now(), s.lockUntil).getSeconds();
        return Math.max(1, left);
    }

    /**
     * Records a failed login attempt and locks the user if they hit 3 failures.
     *
     * @param u the username that failed to log in
     */
    public void fail(String u) {
        State s = map.computeIfAbsent(u, k -> new State());
        s.fails++;
        if (s.fails >= MAX) s.lockUntil = Instant.now().plusSeconds(LOCK_SECONDS);
    }

    /**
     * Returns how many login attempts the user has left before getting locked out.
     *
     * @param u the username to check
     * @return the number of tries left
     */
    public int attemptsLeft(String u) {
        State s = map.get(u); return s == null ? MAX : Math.max(0, MAX - s.fails);
    }

    /**
     * Clears the failed login count for a user after a successful login.
     *
     * @param u the username to reset
     */
    public void reset(String u) { map.remove(u); }
}
