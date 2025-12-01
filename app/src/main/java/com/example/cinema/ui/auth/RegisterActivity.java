package com.example.cinema.ui.auth;

import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.cinema.R;
import com.example.cinema.api.ApiServerClient;
import com.example.cinema.api.ApiService;
import com.example.cinema.model.AuthModels.AuthResponse;
import com.example.cinema.model.AuthModels.RegisterRequest;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RegisterActivity extends AppCompatActivity {

    private EditText edtName, edtEmail, edtPass, edtPassConfirm;
    private Button btnRegister;
    private ProgressBar progress;

    @Override protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        edtName = findViewById(R.id.edtName);
        edtEmail = findViewById(R.id.edtEmail);
        edtPass = findViewById(R.id.edtPass);
        edtPassConfirm = findViewById(R.id.edtPassConfirm);
        btnRegister = findViewById(R.id.btnRegister);
        progress = findViewById(R.id.progress);

        btnRegister.setOnClickListener(v -> doRegister());
    }

    private void doRegister(){
        String fullName = edtName.getText().toString().trim();
        String email    = edtEmail.getText().toString().trim();
        String pass     = edtPass.getText().toString().trim();
        String pass2    = edtPassConfirm.getText().toString().trim();

        if (fullName.isEmpty() || email.isEmpty() || pass.isEmpty() || pass2.isEmpty()) {
            Toast.makeText(this, "Nhập đầy đủ thông tin", Toast.LENGTH_SHORT).show();
            return;
        }
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()){
            Toast.makeText(this, "Email không hợp lệ", Toast.LENGTH_SHORT).show();
            return;
        }
        if (!pass.equals(pass2)) {
            Toast.makeText(this, "Mật khẩu nhập lại không khớp", Toast.LENGTH_SHORT).show();
            return;
        }

        progress.setVisibility(View.VISIBLE);
        ApiService api = ApiServerClient.get(this).create(ApiService.class);

        RegisterRequest req = new RegisterRequest();
        req.fullName = fullName;    // <-- đúng field
        req.email    = email;
        req.password = pass;

        api.register(req).enqueue(new Callback<AuthResponse>() {
            @Override public void onResponse(Call<AuthResponse> call, Response<AuthResponse> res) {
                progress.setVisibility(View.GONE);
                if (res.isSuccessful() && res.body()!=null) {
                    Toast.makeText(RegisterActivity.this, "Đăng ký thành công, hãy đăng nhập!", Toast.LENGTH_LONG).show();
                    finish();
                } else {
                    Toast.makeText(RegisterActivity.this, "Đăng ký thất bại ("+res.code()+")", Toast.LENGTH_LONG).show();
                }
            }
            @Override public void onFailure(Call<AuthResponse> call, Throwable t) {
                progress.setVisibility(View.GONE);
                Toast.makeText(RegisterActivity.this, t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }
}
