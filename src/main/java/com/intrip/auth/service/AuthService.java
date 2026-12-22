package com.intrip.auth.service;

import com.intrip.auth.dto.AuthResponse;
import com.intrip.auth.dto.LoginRequest;

public interface AuthService {

    public AuthResponse login(LoginRequest loginRequest);
}
