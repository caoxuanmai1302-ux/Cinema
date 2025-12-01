package com.example.cinema.ui.account;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import com.example.cinema.R;
import com.example.cinema.ui.auth.LoginActivity;
import com.example.cinema.ui.auth.RegisterActivity;
import com.example.cinema.util.Session;
import com.google.android.material.button.MaterialButton;

public class AccountFragment extends Fragment {

    private TextView tvName, tvEmail, tvRole;
    private MaterialButton btnLogin, btnRegister, btnChangePwd, btnLogout;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inf, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View v = inf.inflate(R.layout.fragment_account, container, false);

        tvName = v.findViewById(R.id.tvName);
        tvEmail = v.findViewById(R.id.tvEmail);
        tvRole = v.findViewById(R.id.tvRole);

        btnLogin = v.findViewById(R.id.btnLogin);
        btnRegister = v.findViewById(R.id.btnRegister);
        btnChangePwd = v.findViewById(R.id.btnChangePwd);
        btnLogout = v.findViewById(R.id.btnLogout);

        btnLogin.setOnClickListener(x ->
                startActivity(new Intent(requireContext(), LoginActivity.class))
        );
        btnRegister.setOnClickListener(x ->
                startActivity(new Intent(requireContext(), RegisterActivity.class))
        );
        btnChangePwd.setOnClickListener(x -> showChangePasswordDialog());
        btnLogout.setOnClickListener(x -> {
            new Session(requireContext()).clear();
            Toast.makeText(requireContext(), R.string.change_password_sent, Toast.LENGTH_SHORT).show();
            bindUserInfo(); // refresh UI
        });

        bindUserInfo();
        return v;
    }

    @Override
    public void onResume() {
        super.onResume();
        // Khi từ màn Login/Register quay lại, cập nhật UI
        bindUserInfo();
    }

    private void bindUserInfo() {
        Session s = new Session(requireContext());
        boolean logged = s.isLoggedIn();

        if (logged) {
            tvName.setText(s.name());
            tvEmail.setText(s.email());
            tvRole.setText(s.role());

            btnLogin.setVisibility(View.GONE);
            btnRegister.setVisibility(View.GONE);
            btnChangePwd.setVisibility(View.VISIBLE);
            btnLogout.setVisibility(View.VISIBLE);
        } else {
            tvName.setText("Khách");
            tvEmail.setText("");
            tvRole.setText("GUEST");

            btnLogin.setVisibility(View.VISIBLE);
            btnRegister.setVisibility(View.VISIBLE);
            btnChangePwd.setVisibility(View.GONE);
            btnLogout.setVisibility(View.GONE);
        }
    }

    private void showChangePasswordDialog() {
        View view = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_change_password, null);
        EditText edtOld = view.findViewById(R.id.edtOld);
        EditText edtNew = view.findViewById(R.id.edtNew);
        EditText edtRe  = view.findViewById(R.id.edtRe);

        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.change_password_title)
                .setView(view)
                .setPositiveButton(R.string.change_password_update, (d, w) -> {
                    String oldP = safe(edtOld);
                    String newP = safe(edtNew);
                    String reP  = safe(edtRe);
                    if (oldP.isEmpty() || newP.isEmpty() || !newP.equals(reP)) {
                        Toast.makeText(requireContext(), R.string.change_password_check, Toast.LENGTH_LONG).show();
                        return;
                    }
                    // TODO: gọi API đổi mật khẩu nếu backend có
                    Toast.makeText(requireContext(), R.string.change_password_sent, Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private static String safe(EditText e){ return e==null ? "" : e.getText().toString().trim(); }
}
