package com.example.cinema.core;

import android.content.Context;
import android.content.SharedPreferences;

public class Session {
    private static final String PREF_NAME = "CinemaPrefs";
    private static final String KEY_TOKEN = "token";
    private static final String KEY_ROLE = "role";
    private static final String KEY_NAME = "name";
    private static final String KEY_USER_ID = "userId";

    private SharedPreferences prefs;

    public Session(Context context) {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public void save(String token, String role, String name, long userId) {
        prefs.edit().putString(KEY_TOKEN, token).putString(KEY_ROLE, role).putString(KEY_NAME, name).putLong(KEY_USER_ID, userId).apply();
    }

    public String getToken() { return prefs.getString(KEY_TOKEN, null); }
    public String getRole() { return prefs.getString(KEY_ROLE, null); }
    public String getName() { return prefs.getString(KEY_NAME, null); }
    public long getUserId() { return prefs.getLong(KEY_USER_ID, -1); }

    public void clear() { prefs.edit().clear().apply(); }
}