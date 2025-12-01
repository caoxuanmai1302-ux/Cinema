package com.example.cinema;

import android.content.Intent;
import android.os.Bundle;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.cinema.ui.admin.AdminActivity;
import com.example.cinema.ui.auth.LoginActivity;
import com.example.cinema.util.Session;

public class LauncherActivity extends AppCompatActivity {
    @Override protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Session s = new Session(this);
        Intent it;
        if (!s.isLoggedIn()) {
            // Chưa login → vào Login
            it = new Intent(this, LoginActivity.class)
                    .putExtra("standalone", true) // để Login tự finish sau khi điều hướng
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        } else if ("ADMIN".equalsIgnoreCase(s.role())) {
            // ADMIN → vào Admin
            it = new Intent(this, AdminActivity.class)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        } else {
            // Khách → Main
            it = new Intent(this, MainActivity.class)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        }
        startActivity(it);
        finish();
    }
}
