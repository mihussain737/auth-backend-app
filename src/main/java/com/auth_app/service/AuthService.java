package com.auth_app.service;

import com.auth_app.dto.LoginRequest;
import com.auth_app.dto.LoginResponse;
import com.auth_app.dto.RegisterRequest;
import com.auth_app.dto.UserResponse;
import com.auth_app.entity.User;

public interface AuthService {
    public LoginResponse login(LoginRequest request);
    public UserResponse register(RegisterRequest request);
}
