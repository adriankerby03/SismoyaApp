package com.example.waterrefilldraftv1;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;

public interface ApiService {
    @POST("login")
    Call<AuthResponse> login(@Body LoginActivity.LoginRequest request);

    @POST("register")
    Call<AuthResponse> register(@Body RegisterActivity.RegisterRequest request);

    @POST("forgot-password")
    Call<AuthResponse> forgotPassword(@Body ForgotPasswordActivity.ForgotPasswordRequest request);

    @POST("verify-reset-code")
    Call<AuthResponse> verifyResetCode(@Body VerifyCodeActivity.VerifyCodeRequest request);

    @POST("forgot-password")
    Call<AuthResponse> forgotPassword(@Body VerifyCodeActivity.ResendCodeRequest request);


    @POST("reset-password")
    Call<AuthResponse> resetPassword(@Body ResetPasswordActivity.ResetPasswordRequest request);
}