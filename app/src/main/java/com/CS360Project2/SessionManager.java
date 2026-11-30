package com.CS360Project2;

import android.content.Context;
import android.content.SharedPreferences;
/*
Helps get current for audits
 */
public class SessionManager {

    private static final String PREFS = "session";
    private static final String KEY_USER_ID = "userId";
    private static final String KEY_USERNAME = "username";

    private final SharedPreferences prefs;

    public SessionManager(Context context) {
        prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public void saveUser(long userId, String username) {
        prefs.edit().putLong(KEY_USER_ID, userId).putString(KEY_USERNAME, username).apply();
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