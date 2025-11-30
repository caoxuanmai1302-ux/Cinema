package com.example.cinema;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.NavigationUI;

import com.example.cinema.ui.admin.AdminActivity;
import com.example.cinema.ui.auth.LoginActivity;
import com.example.cinema.util.Session;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    private BottomNavigationView bottomNav;
    private NavController navController;

    @Override protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Nếu chưa đăng nhập -> ép về LoginActivity
        if (!new Session(this).isLoggedIn()) {
            goLoginAndClearTask();
            return;
        }

        Toolbar toolbar = findViewById(R.id.toolbar);
        if (toolbar != null) setSupportActionBar(toolbar);

        NavHostFragment host = (NavHostFragment) getSupportFragmentManager().findFragmentById(R.id.nav_host);
        if (host != null) navController = host.getNavController();

        bottomNav = findViewById(R.id.bottomNav);
        if (bottomNav != null && navController != null) {
            NavigationUI.setupWithNavController(bottomNav, navController);
        }

        handleOpenTabIntent(getIntent());
    }

    @Override protected void onStart() {
        super.onStart();
        // Nếu bị clear session ở đâu đó, đảm bảo không vào Main khi chưa login
        if (!new Session(this).isLoggedIn()) {
            goLoginAndClearTask();
        }
    }

    @Override protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        handleOpenTabIntent(intent);
    }

    @Override protected void onResume() {
        super.onResume();
        // Cập nhật lại menu theo trạng thái đăng nhập/role
        invalidateOptionsMenu();
    }

    @Override public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        Session s = new Session(this);
        boolean logged = s.isLoggedIn();
        boolean isAdmin = logged && "ADMIN".equalsIgnoreCase(s.role());

        if (menu.findItem(R.id.action_admin) != null) {
            menu.findItem(R.id.action_admin).setVisible(isAdmin);
        }
        if (menu.findItem(R.id.action_logout) != null) {
            menu.findItem(R.id.action_logout).setVisible(logged);
        }
        return true;
    }

    @Override public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_tickets) {
            selectBottomTab(R.id.ticketsFragment);
            return true;
        } else if (id == R.id.action_admin) {
            startActivity(new Intent(this, AdminActivity.class));
            return true;
        } else if (id == R.id.action_logout) {
            new Session(this).clear();
            goLoginAndClearTask();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void handleOpenTabIntent(@Nullable Intent intent) {
        if (intent == null) return;
        String open = intent.getStringExtra("open_tab");
        if (open == null) return;

        switch (open) {
            case "tickets":
                selectBottomTab(R.id.ticketsFragment);
                break;
            case "account":
                selectBottomTab(R.id.accountFragment);
                break;
            case "account_change_pwd":
                selectBottomTab(R.id.accountFragment);
                View root = findViewById(android.R.id.content);
                if (root != null) root.post(this::showChangePasswordDialog);
                break;
        }
    }

    private void selectBottomTab(int itemId) {
        if (bottomNav != null) bottomNav.setSelectedItemId(itemId);
    }

    private void showChangePasswordDialog() {
        View view = getLayoutInflater().inflate(R.layout.dialog_change_password, null);
        EditText edtOld = view.findViewById(R.id.edtOld);
        EditText edtNew = view.findViewById(R.id.edtNew);
        EditText edtRe  = view.findViewById(R.id.edtRe);

        new AlertDialog.Builder(this)
                .setTitle(R.string.change_password_title)
                .setView(view)
                .setPositiveButton(R.string.change_password_update, (d, w) -> {
                    String oldP = safe(edtOld);
                    String newP = safe(edtNew);
                    String reP  = safe(edtRe);
                    if (oldP.isEmpty() || newP.isEmpty() || !newP.equals(reP)) {
                        Toast.makeText(this, R.string.change_password_check, Toast.LENGTH_LONG).show();
                        return;
                    }

                    Toast.makeText(this, R.string.change_password_sent, Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private void goLoginAndClearTask() {
        Intent it = new Intent(this, com.example.cinema.ui.auth.LoginActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(it);
        finish();
    }

    private static String safe(EditText e) { return e == null ? "" : e.getText().toString().trim(); }
}
