package com.ndaganiAgro.service;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

// TASK 2(b): 3 failed attempts -> lock 30 seconds
public class LoginAttemptTracker {
    private static final int MAX = 3;
    private static final long LOCK_SECONDS = 30;

    private static class State { int fails; Instant lockUntil; }
    private final Map<String, State> map = new HashMap<>();

    public boolean isLocked(String u) {
        State s = map.get(u);
        if (s == null || s.lockUntil == null) return false;
        if (Instant.now().isAfter(s.lockUntil)) { map.remove(u); return false; }
        return true;
    }
    public long remainingSeconds(String u) {
        State s = map.get(u);
        if (s == null || s.lockUntil == null) return 0;
        long left = java.time.Duration.between(Instant.now(), s.lockUntil).getSeconds();
        return Math.max(1, left);
    }
    public void fail(String u) {
        State s = map.computeIfAbsent(u, k -> new State());
        s.fails++;
        if (s.fails >= MAX) s.lockUntil = Instant.now().plusSeconds(LOCK_SECONDS);
    }
    public int attemptsLeft(String u) {
        State s = map.get(u); return s == null ? MAX : Math.max(0, MAX - s.fails);
    }
    public void reset(String u) { map.remove(u); }
}