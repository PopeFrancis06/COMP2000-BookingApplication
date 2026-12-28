package com.example.bookingapplication.utils;

import android.content.Context;
import android.content.SharedPreferences;

public class UserSession {
    private static final String PREF_NAME = "BookingUserSession";
    private static final String KEY_USERNAME = "username";
    private static final String KEY_USERTYPE = "usertype";

    private final SharedPreferences prefs;

    public UserSession(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public void saveUserSession(String username, String userType) {
        prefs.edit()
                .putString(KEY_USERNAME, username)
                .putString(KEY_USERTYPE, userType)
                .apply();
    }

    public String getUsername() {
        return prefs.getString(KEY_USERNAME, "GuestUser");
    }

    public String getUserType() {
        return prefs.getString(KEY_USERTYPE, "employee");
    }

    public void clearSession() {
        prefs.edit().clear().apply();
    }
}
