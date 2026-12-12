package com.CS360Project2;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {

    public enum State { ACTIVE, EXPIRED, NONE }

    private static final String PREFS = "session";
    private static final String KEY_USER_ID = "userId";
    private static final String KEY_USERNAME = "username";
    private static final String KEY_LAST_ACTIVE = "lastActive";

    private final SharedPreferences prefs;

    public SessionManager(Context context) {
        prefs = context.getApplicationContext()
                .getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public void saveUser(long userId, String username) {
        prefs.edit()
                .putLong(KEY_USER_ID, userId)
                .putString(KEY_USERNAME, username)
                .putLong(KEY_LAST_ACTIVE, System.currentTimeMillis())
                .apply();
    }

    /** Checks the saved session. An expired session is cleared as a side effect. */
    public State getState() {
        if (prefs.getLong(KEY_USER_ID, -1) < 0) return State.NONE;

        long lastActive = prefs.getLong(KEY_LAST_ACTIVE, 0);
        if (SessionPolicy.isExpired(lastActive, System.currentTimeMillis(),
                SessionPolicy.TIMEOUT_MS)) {
            clear();
            return State.EXPIRED;
        }
        return State.ACTIVE;
    }

    public boolean isLoggedIn() {
        return getState() == State.ACTIVE;
    }

    /** Resets the inactivity timer. Call whenever the user is actively using the app. */
    public void touch() {
        if (prefs.getLong(KEY_USER_ID, -1) >= 0) {
            prefs.edit().putLong(KEY_LAST_ACTIVE, System.currentTimeMillis()).apply();
        }
    }

    public long getUserId() {
        return prefs.getLong(KEY_USER_ID, -1);
    }

    public String getUsername() {
        return prefs.getString(KEY_USERNAME, null);
    }

    public void clear() {
        prefs.edit().clear().apply();
    }
}