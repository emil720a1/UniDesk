package ua.edu.duit.passwordvault.password;

import android.os.SystemClock;

public final class VaultSession {
    private static final long SESSION_TIMEOUT_MS = 5 * 60 * 1000L;
    private static long expiresAt;

    private VaultSession() {
    }

    public static synchronized void unlock() {
        expiresAt = SystemClock.elapsedRealtime() + SESSION_TIMEOUT_MS;
    }

    public static synchronized boolean isUnlocked() {
        if (expiresAt == 0 || SystemClock.elapsedRealtime() >= expiresAt) {
            lock();
            return false;
        }
        return true;
    }

    public static synchronized void touch() {
        if (isUnlocked()) {
            expiresAt = SystemClock.elapsedRealtime() + SESSION_TIMEOUT_MS;
        }
    }

    public static synchronized void lock() {
        expiresAt = 0;
    }
}
