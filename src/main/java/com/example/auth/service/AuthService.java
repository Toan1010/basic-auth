package com.example.auth.service;

import com.example.auth.dto.AuthTokensResponse;
import com.example.auth.dto.ChangePasswordRequest;
import com.example.auth.dto.LoginRequest;
import com.example.auth.dto.RegisterRequest;

public interface AuthService {

    AuthTokensResponse register(RegisterRequest request);

    AuthTokensResponse login(LoginRequest request);

    AuthTokensResponse refresh(String refreshToken);

    void logout();

    void changePassword(ChangePasswordRequest request);
}
