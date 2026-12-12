package com.CS360Project2;

public final class SessionPolicy {

    public static final long TIMEOUT_MS = 15 * 60 * 1000L;   // 15 minutes of inactivity

    private SessionPolicy() {}

    public static boolean isExpired(long lastActiveMs, long nowMs, long timeoutMs) {
        // A clock that moved backwards is treated as expired rather than trusted
        if (nowMs < lastActiveMs) return true;
        return nowMs - lastActiveMs > timeoutMs;
    }
}