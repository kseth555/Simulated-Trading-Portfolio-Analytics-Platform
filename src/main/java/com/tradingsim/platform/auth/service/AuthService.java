package com.tradingsim.platform.auth.service;

import com.tradingsim.platform.auth.dto.AuthResponse;
import com.tradingsim.platform.auth.dto.LoginRequest;
import com.tradingsim.platform.auth.dto.SignupRequest;

public interface AuthService {
    AuthResponse signup(SignupRequest request);
    AuthResponse login(LoginRequest request);
}
