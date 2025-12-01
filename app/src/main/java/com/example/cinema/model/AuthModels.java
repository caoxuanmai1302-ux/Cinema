package com.example.cinema.model;

/** Gom các model Auth. Dùng static để có thể new trực tiếp: new AuthModels.LoginRequest() */
public final class AuthModels {

        // Đăng ký
        public static class RegisterRequest {
                public String fullName;  // tùy backend, nếu không cần có thể bỏ
                public String phone;     // tùy backend, nếu không cần có thể bỏ
                public String email;
                public String password;
        }

        // Đăng nhập: backend dùng "login" (email/phone) + "password"
        public static class LoginRequest {
                public String login;
                public String password;
                public LoginRequest() {}
                public LoginRequest(String login, String password) {
                        this.login = login;
                        this.password = password;
                }
        }

        // Phản hồi Auth
        public static class AuthResponse {
                public String token;  // <— FIX: phải là "token"
                public String email;
                public String fullName;
                public String role;   // "ADMIN" | "CUSTOMER"
        }
}
