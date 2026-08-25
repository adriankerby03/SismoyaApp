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

import com.google.gson.annotations.SerializedName;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * VerifyCodeActivity - Code verification screen
 * Verifies the reset code sent to user's email via PHP backend API
 * Proceeds to password reset on successful verification
 */
public class VerifyCodeActivity extends AppCompatActivity {

    private EditText etCode;
    private Button btnVerify;
    private TextView tvDidntReceiveCode;
    private String userEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_verify_code);

        // Hide action bar
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        // Get email from intent passed from ForgotPasswordActivity
        userEmail = getIntent().getStringExtra("email");

        initViews();
        setupClickListeners();
    }

    /**
     * Initialize UI components
     */
    private void initViews() {
        etCode = findViewById(R.id.et_code);
        btnVerify = findViewById(R.id.btn_verify);
        tvDidntReceiveCode = findViewById(R.id.tv_didnt_receive_code);
    }

    /**
     * Setup click listeners
     */
    private void setupClickListeners() {
        btnVerify.setOnClickListener(v -> handleVerifyCode());
        tvDidntReceiveCode.setOnClickListener(v -> handleResendCode());
    }

    /**
     * Handle verification code validation via Retrofit API Call
     */
    private void handleVerifyCode() {
        String code = etCode.getText().toString().trim();

        if (!validateInput(code)) {
            return;
        }

        btnVerify.setEnabled(false);

        VerifyCodeRequest request = new VerifyCodeRequest(code);

        RetrofitClient.getApiService().verifyResetCode(request).enqueue(new Callback<AuthResponse>() {
            @Override
            public void onResponse(@NonNull Call<AuthResponse> call, @NonNull Response<AuthResponse> response) {
                btnVerify.setEnabled(true);

                if (response.isSuccessful() && response.body() != null) {
                    AuthResponse auth = response.body();

                    if (!auth.isError()) {
                        Toast.makeText(VerifyCodeActivity.this, "Code verified successfully!", Toast.LENGTH_SHORT).show();

                        // Navigate to reset password screen with email and verified code
                        Intent intent = new Intent(VerifyCodeActivity.this, ResetPasswordActivity.class);
                        intent.putExtra("email", userEmail);
                        intent.putExtra("reset_token", code);
                        startActivity(intent);
                        finish();
                    } else {
                        Toast.makeText(VerifyCodeActivity.this, auth.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                } else if (response.code() == 400 || response.code() == 401) {
                    Toast.makeText(VerifyCodeActivity.this, "Invalid or expired code. Please try again.", Toast.LENGTH_SHORT).show();
                } else if (response.code() == 404) {
                    Toast.makeText(VerifyCodeActivity.this, "Endpoint not found (404). Check backend route name.", Toast.LENGTH_LONG).show();
                } else {
                    Toast.makeText(VerifyCodeActivity.this, "Server error: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<AuthResponse> call, @NonNull Throwable t) {
                btnVerify.setEnabled(true);
                Toast.makeText(VerifyCodeActivity.this, "Connection failed: Check Wi-Fi or server IP", Toast.LENGTH_SHORT).show();
            }
        });
    }

    /**
     * Handle resend code request using inner class ResendCodeRequest
     */
    private void handleResendCode() {
        if (TextUtils.isEmpty(userEmail)) {
            Toast.makeText(this, "Missing email address. Please start over.", Toast.LENGTH_SHORT).show();
            return;
        }

        tvDidntReceiveCode.setEnabled(false);

        // Uses self-contained inner class
        ResendCodeRequest request = new ResendCodeRequest(userEmail);

        RetrofitClient.getApiService().forgotPassword(request).enqueue(new Callback<AuthResponse>() {
            @Override
            public void onResponse(@NonNull Call<AuthResponse> call, @NonNull Response<AuthResponse> response) {
                tvDidntReceiveCode.setEnabled(true);

                if (response.isSuccessful() && response.body() != null) {
                    Toast.makeText(VerifyCodeActivity.this, "A new verification code has been sent to your email!", Toast.LENGTH_LONG).show();
                } else {
                    Toast.makeText(VerifyCodeActivity.this, "Failed to resend code. Code: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<AuthResponse> call, @NonNull Throwable t) {
                tvDidntReceiveCode.setEnabled(true);
                Toast.makeText(VerifyCodeActivity.this, "Connection failed: Check Wi-Fi or server IP", Toast.LENGTH_SHORT).show();
            }
        });
    }

    /**
     * Validate code input
     */
    private boolean validateInput(String code) {
        if (TextUtils.isEmpty(code)) {
            etCode.setError("Verification code is required");
            etCode.requestFocus();
            return false;
        }

        if (code.length() != 6) {
            etCode.setError("Code must be 6 digits");
            etCode.requestFocus();
            return false;
        }

        return true;
    }

    /**
     * Inner Class: Model class for verify endpoint ($data['code'])
     */
    public static class VerifyCodeRequest {

        @SerializedName("code")
        private String code;

        public VerifyCodeRequest(String code) {
            this.code = code;
        }

        public String getCode() {
            return code;
        }
    }

    /**
     * Inner Class: Model class for resend endpoint ($data['email'])
     */
    public static class ResendCodeRequest {

        @SerializedName("email")
        private String email;

        public ResendCodeRequest(String email) {
            this.email = email;
        }

        public String getEmail() {
            return email;
        }
    }
}