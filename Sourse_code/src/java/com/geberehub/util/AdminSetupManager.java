package com.geberehub.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;

/**
 * Manages the one-time setup token for creating the initial Administrator account.
 * Uses GEBEREHUB_ADMIN_SETUP_KEY if configured, otherwise generates a random token
 * logged to the server console on first access (never hardcoded in source code).
 */
public final class AdminSetupManager {

    private static final String CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static volatile String generatedToken;

    private AdminSetupManager() {
    }

    public static synchronized String ensureSetupToken() {
        String envKey = System.getenv("GEBEREHUB_ADMIN_SETUP_KEY");
        if (envKey != null && !envKey.trim().isEmpty()) {
            return envKey.trim();
        }
        if (generatedToken == null) {
            SecureRandom random = new SecureRandom();
            StringBuilder sb = new StringBuilder(20);
            for (int i = 0; i < 20; i++) {
                if (i > 0 && i % 5 == 0) {
                    sb.append('-');
                }
                sb.append(CHARS.charAt(random.nextInt(CHARS.length())));
            }
            generatedToken = sb.toString();
            System.out.println("====================================================================");
            System.out.println("[GEBEREHUB SECURITY] One-time Admin Setup Token: " + generatedToken);
            System.out.println("[GEBEREHUB SECURITY] Open /admin-setup to create the initial Admin.");
            System.out.println("====================================================================");
        }
        return generatedToken;
    }

    public static boolean isEnvConfigured() {
        String envKey = System.getenv("GEBEREHUB_ADMIN_SETUP_KEY");
        return envKey != null && !envKey.trim().isEmpty();
    }

    public static boolean verifySetupToken(String provided) {
        if (provided == null || provided.trim().isEmpty()) {
            return false;
        }
        String expected = ensureSetupToken();
        return MessageDigest.isEqual(
                expected.getBytes(StandardCharsets.UTF_8),
                provided.trim().getBytes(StandardCharsets.UTF_8));
    }

    public static synchronized void clearGeneratedToken() {
        generatedToken = null;
    }
}
