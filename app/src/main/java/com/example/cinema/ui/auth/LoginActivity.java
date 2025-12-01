package com.example.cinema.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.cinema.MainActivity;
import com.example.cinema.R;
import com.example.cinema.api.ApiServerClient;
import com.example.cinema.api.ApiService;
import com.example.cinema.model.AuthModels.AuthResponse;
import com.example.cinema.model.AuthModels.LoginRequest;
import com.example.cinema.ui.admin.AdminActivity;
import com.example.cinema.util.Session;

import java.io.IOException;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {

    private EditText edtEmail, edtPassword;
    private Button btnLogin, btnGotoRegister;
    private ProgressBar progress;

    @Override protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);

        edtEmail = findViewById(R.id.edtEmail);
        edtPassword  = findViewById(R.id.edtPassword);
        btnLogin = findViewById(R.id.btnLogin);
        btnGotoRegister = findViewById(R.id.btnGotoRegister);
        progress = findViewById(R.id.progress);

        btnLogin.setOnClickListener(v -> doLogin());
        btnGotoRegister.setOnClickListener(v ->
                startActivity(new Intent(this, RegisterActivity.class)));
    }

    private void doLogin(){
        String login = edtEmail.getText().toString().trim(); // email/username/phone tuỳ backend
        String pass  = edtPassword.getText().toString().trim();
        if (login.isEmpty() || pass.isEmpty()){
            Toast.makeText(this, "Nhập email/username và mật khẩu", Toast.LENGTH_SHORT).show();
            return;
        }
        progress.setVisibility(View.VISIBLE);

        ApiService api = ApiServerClient.get(this).create(ApiService.class);
        LoginRequest body = new LoginRequest(login, pass);

        api.login(body).enqueue(new Callback<AuthResponse>() {
            @Override public void onResponse(Call<AuthResponse> call, Response<AuthResponse> res) {
                progress.setVisibility(View.GONE);
                if (res.isSuccessful() && res.body()!=null) {
                    onLoginOK(res.body());
                } else {
                    showHttpError("Đăng nhập thất bại", res);
                }
            }
            @Override public void onFailure(Call<AuthResponse> call, Throwable t) {
                progress.setVisibility(View.GONE);
                Toast.makeText(LoginActivity.this, t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void onLoginOK(AuthResponse a){
        // Mặc định role CUSTOMER nếu server không trả
        String role = (a.role == null || a.role.isEmpty()) ? "CUSTOMER" : a.role;
        // Tên hiển thị ưu tiên fullName, rỗng thì lấy email
        String displayName = (a.fullName != null && !a.fullName.isEmpty()) ? a.fullName : a.email;

        new Session(this).save(a.token, a.email, displayName, role);

        // Điều hướng theo vai trò và xóa back stack
        Class<?> dest = "ADMIN".equalsIgnoreCase(role) ? AdminActivity.class : MainActivity.class;
        Intent it = new Intent(this, dest)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(it);
        finish();
    }

    private void showHttpError(String prefix, Response<?> res) {
        String msg = prefix + " (" + res.code() + ")";
        ResponseBody eb = res.errorBody();
        if (eb != null) {
            try { msg += ": " + eb.string(); } catch (IOException ignored) {}
        }
        Toast.makeText(LoginActivity.this, msg, Toast.LENGTH_LONG).show();
    }
}
