package com.example.waterrefilldraftv1;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * ForgotPasswordActivity - Password recovery screen
 * Requests password reset OTP code from the PHP backend API
 */
public class ForgotPasswordActivity extends AppCompatActivity {

    private EditText etEmail;
    private Button btnSendCode;
    private TextView btnBackToLogin;
    private ImageView btnBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);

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
        etEmail = findViewById(R.id.et_email);
        btnSendCode = findViewById(R.id.btn_send_code);
        btnBackToLogin = findViewById(R.id.btn_back_to_login);
        btnBack = findViewById(R.id.btnBack);
    }

    /**
     * Setup click listeners
     */
    private void setupClickListeners() {
        btnSendCode.setOnClickListener(v -> handleSendCode());

        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        btnBackToLogin.setOnClickListener(v -> finish());
    }

    /**
     * Handle send verification code process via Retrofit API Call
     */
    private void handleSendCode() {
        String email = etEmail.getText().toString().trim();

        if (!validateInput(email)) {
            return;
        }

        btnSendCode.setEnabled(false);

        ForgotPasswordRequest request = new ForgotPasswordRequest(email);

        RetrofitClient.getApiService().forgotPassword(request).enqueue(new Callback<AuthResponse>() {
            @Override
            public void onResponse(@NonNull Call<AuthResponse> call, @NonNull Response<AuthResponse> response) {
                btnSendCode.setEnabled(true);

                if (response.isSuccessful() && response.body() != null) {
                    AuthResponse auth = response.body();

                    if (!auth.isError()) {
                        Toast.makeText(ForgotPasswordActivity.this, auth.getMessage(), Toast.LENGTH_SHORT).show();

                        // Navigate to verify code screen with user's email
                        Intent intent = new Intent(ForgotPasswordActivity.this, VerifyCodeActivity.class);
                        intent.putExtra("email", email);
                        startActivity(intent);
                    } else {
                        Toast.makeText(ForgotPasswordActivity.this, auth.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                } else if (response.code() == 404) {
                    Toast.makeText(ForgotPasswordActivity.this, "Email not found! Please check your email address.", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(ForgotPasswordActivity.this, "Server error: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<AuthResponse> call, @NonNull Throwable t) {
                btnSendCode.setEnabled(true);
                Toast.makeText(ForgotPasswordActivity.this, "Connection failed: Check Wi-Fi or server IP", Toast.LENGTH_SHORT).show();
            }
        });
    }

    /**
     * Validate email input
     */
    private boolean validateInput(String email) {
        if (TextUtils.isEmpty(email)) {
            etEmail.setError("Email is required");
            etEmail.requestFocus();
            return false;
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Please enter a valid email address");
            etEmail.requestFocus();
            return false;
        }

        return true;
    }

    /**
     * Inner Static Class: Request model serialized by Retrofit into JSON
     */
    public static class ForgotPasswordRequest {
        private String email;

        public ForgotPasswordRequest(String email) {
            this.email = email;
        }

        public String getEmail() {
            return email;
        }
    }
}