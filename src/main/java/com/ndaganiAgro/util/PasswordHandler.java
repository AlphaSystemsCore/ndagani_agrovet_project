package com.ndaganiAgro.util;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.SecureRandom;
import java.util.Base64;

// TASK 2(a): PBKDF2 with per-user salt, stored as "iterations:salt:hash"
// NO plaintext password is ever stored or compared.
public final class PasswordHandler {
    private static final int ITERATIONS = 65_536;
    private static final int KEY_LENGTH = 256;   // bits
    private static final SecureRandom RNG = new SecureRandom();

    private PasswordHandler() {}

    public static String hash(String plain) {
        byte[] salt = new byte[16];
        RNG.nextBytes(salt);
        byte[] hash = pbkdf2(plain, salt, ITERATIONS);
        return ITERATIONS + ":" + b64(salt) + ":" + b64(hash);
    }

    public static boolean verify(String plain, String stored) {
        if (stored == null || plain == null) return false;
        String[] parts = stored.split(":");
        if (parts.length != 3) return false;
        int it = Integer.parseInt(parts[0]);
        byte[] salt = Base64.getDecoder().decode(parts[1]);
        byte[] want = Base64.getDecoder().decode(parts[2]);
        byte[] got  = pbkdf2(plain, salt, it);
        // constant-time compare
        if (got.length != want.length) return false;
        int diff = 0;
        for (int i = 0; i < got.length; i++) diff |= got[i] ^ want[i];
        return diff == 0;
    }

    private static byte[] pbkdf2(String pw, byte[] salt, int iterations) {
        try {
            PBEKeySpec spec = new PBEKeySpec(pw.toCharArray(), salt, iterations, KEY_LENGTH);
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (Exception e) { throw new RuntimeException(e); }
    }
    private static String b64(byte[] b) { return Base64.getEncoder().encodeToString(b); }
}