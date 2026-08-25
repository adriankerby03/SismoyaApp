package com.example.waterrefilldraftv1;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.gson.annotations.SerializedName;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * ResetPasswordActivity - Password reset screen
 * Syncs directly with AuthController.php resetPassword($data)
 */
public class ResetPasswordActivity extends AppCompatActivity {

    private EditText etNewPassword;
    private Button btnResetPassword;
    private ImageView btnBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reset_password);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        initViews();
        setupClickListeners();
    }

    private void initViews() {
        etNewPassword = findViewById(R.id.et_new_password);
        btnResetPassword = findViewById(R.id.btn_reset_password);
        btnBack = findViewById(R.id.btnBack);
    }

    private void setupClickListeners() {
        btnResetPassword.setOnClickListener(v -> handleResetPassword());

        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }
    }

    private void handleResetPassword() {
        String newPassword = etNewPassword.getText().toString().trim();

        if (!validateInput(newPassword)) {
            return;
        }

        btnResetPassword.setEnabled(false);

        // Sends "password" and "confirm_password" to fulfill PHP validation
        ResetPasswordRequest request = new ResetPasswordRequest(newPassword, newPassword);

        RetrofitClient.getApiService().resetPassword(request).enqueue(new Callback<AuthResponse>() {
            @Override
            public void onResponse(@NonNull Call<AuthResponse> call, @NonNull Response<AuthResponse> response) {
                btnResetPassword.setEnabled(true);

                if (response.isSuccessful() && response.body() != null) {
                    AuthResponse auth = response.body();

                    if (!auth.isError()) {
                        Toast.makeText(ResetPasswordActivity.this, auth.getMessage(), Toast.LENGTH_SHORT).show();
                        showSuccessAndNavigate();
                    } else {
                        Toast.makeText(ResetPasswordActivity.this, auth.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                } else if (response.code() == 422) {
                    Toast.makeText(ResetPasswordActivity.this, "Validation Error (422): Passwords missing or mismatched", Toast.LENGTH_LONG).show();
                } else if (response.code() == 401) {
                    Toast.makeText(ResetPasswordActivity.this, "No verified reset request found or session expired", Toast.LENGTH_LONG).show();
                } else {
                    Toast.makeText(ResetPasswordActivity.this, "Server error: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<AuthResponse> call, @NonNull Throwable t) {
                btnResetPassword.setEnabled(true);
                Toast.makeText(ResetPasswordActivity.this, "Connection failed: Check Wi-Fi or server IP", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showSuccessAndNavigate() {
        Intent intent = new Intent(ResetPasswordActivity.this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);

        new Handler().postDelayed(() -> {
            startActivity(intent);
            finish();
        }, 1500);
    }

    private boolean validateInput(String newPassword) {
        if (TextUtils.isEmpty(newPassword)) {
            etNewPassword.setError("New password is required");
            etNewPassword.requestFocus();
            return false;
        }

        if (newPassword.length() < 6) {
            etNewPassword.setError("Password must be at least 6 characters");
            etNewPassword.requestFocus();
            return false;
        }

        return true;
    }

    /**
     * Inner Class: Maps directly to PHP $data['password'] and $data['confirm_password']
     */
    public static class ResetPasswordRequest {

        @SerializedName("password")
        private String password;

        @SerializedName("confirm_password")
        private String confirmPassword;

        public ResetPasswordRequest(String password, String confirmPassword) {
            this.password = password;
            this.confirmPassword = confirmPassword;
        }

        public String getPassword() {
            return password;
        }

        public String getConfirmPassword() {
            return confirmPassword;
        }
    }
}