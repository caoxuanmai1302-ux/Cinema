package com.example.cinema.util;

import android.content.Context;
import android.content.SharedPreferences;

public final class Session {
    private final SharedPreferences sp;

    public Session(Context c) {
        sp = c.getApplicationContext()
                .getSharedPreferences("cinema_session", Context.MODE_PRIVATE);
    }

    // Lưu đầy đủ
    public void save(String token, String email, String name, String role) {
        sp.edit()
                .putString("token", token == null ? "" : token)
                .putString("email", email == null ? "" : email)
                .putString("name",  name  == null ? "" : name)
                .putString("role",  role  == null ? "" : role)
                .apply();
    }

    public String token() { return sp.getString("token", ""); }
    public String email() { return sp.getString("email", ""); }
    public String name()  { return sp.getString("name",  ""); }
    public String role()  { return sp.getString("role",  ""); }

    public boolean isLoggedIn() {
        String t = token();
        return t != null && !t.isEmpty();
    }

    public void clear() { sp.edit().clear().apply(); }
}
