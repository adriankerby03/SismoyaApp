package com.example.waterrefilldraftv1;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * LoginActivity - User login screen
 * Authenticates users against PHP backend and navigates to dashboard
 */
public class LoginActivity extends AppCompatActivity {

    private EditText etUsername, etPassword;
    private Button btnLogin;
    private TextView tvForgotPassword, tvRegister;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Hide action bar
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        initViews();
        setupClickListeners();
    }

    /**
     * Initialize UI components
     */
    private void initViews() {
        etUsername = findViewById(R.id.et_username);
        etPassword = findViewById(R.id.et_password);
        btnLogin = findViewById(R.id.btn_login);
        tvForgotPassword = findViewById(R.id.tv_forgot_password);
        tvRegister = findViewById(R.id.tv_register);
    }

    /**
     * Setup click listeners
     */
    private void setupClickListeners() {
        btnLogin.setOnClickListener(v -> handleLogin());

        tvForgotPassword.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, ForgotPasswordActivity.class);
            startActivity(intent);
        });

        tvRegister.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
            startActivity(intent);
        });
    }

    /**
     * Handle user login process via Retrofit API Call
     */
    private void handleLogin() {
        String usernameOrEmail = etUsername.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (!validateInput(usernameOrEmail, password)) {
            return;
        }

        // Disable button to prevent double-clicks during network call
        btnLogin.setEnabled(false);

        // Prepare request body
        LoginRequest request = new LoginRequest(usernameOrEmail, password);

        // Execute API call
        RetrofitClient.getApiService().login(request).enqueue(new Callback<AuthResponse>() {
            @Override
            public void onResponse(@NonNull Call<AuthResponse> call, @NonNull Response<AuthResponse> response) {
                btnLogin.setEnabled(true);

                if (response.isSuccessful() && response.body() != null) {
                    AuthResponse auth = response.body();

                    if (!auth.isError() && auth.getUser() != null) {
                        Toast.makeText(LoginActivity.this, "Welcome " + auth.getUser().getFirstName() + "!", Toast.LENGTH_SHORT).show();

                        // Navigate to Dashboard with API response data
                        Intent intent = new Intent(LoginActivity.this, DashboardActivity.class);
                        intent.putExtra("user_name", auth.getUser().getFirstName() + " " + auth.getUser().getLastName());
                        intent.putExtra("user_email", auth.getUser().getEmail());
                        intent.putExtra("jwt_token", auth.getToken());
                        startActivity(intent);
                        finish();
                    } else {
                        Toast.makeText(LoginActivity.this, auth.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                } else if (response.code() == 401) {
                    Toast.makeText(LoginActivity.this, "Invalid username/email or password!", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(LoginActivity.this, "Server error: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<AuthResponse> call, @NonNull Throwable t) {
                btnLogin.setEnabled(true);
                Toast.makeText(LoginActivity.this, "Connection failed: Check Wi-Fi or server IP", Toast.LENGTH_SHORT).show();
            }
        });
    }

    /**
     * Validate login input
     */
    private boolean validateInput(String usernameOrEmail, String password) {
        if (TextUtils.isEmpty(usernameOrEmail)) {
            etUsername.setError("Username or email is required");
            etUsername.requestFocus();
            return false;
        }

        if (TextUtils.isEmpty(password)) {
            etPassword.setError("Password is required");
            etPassword.requestFocus();
            return false;
        }

        return true;
    }

    /**
     * Inner Static Class: Request model serialized by Retrofit into JSON
     */
    public static class LoginRequest {
        private String identifier;
        private String password;

        public LoginRequest(String identifier, String password) {
            this.identifier = identifier;
            this.password = password;
        }

        public String getIdentifier() {
            return identifier;
        }

        public String getPassword() {
            return password;
        }
    }
}