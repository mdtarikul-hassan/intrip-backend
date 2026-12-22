package com.intrip.auth.service.impl;

import com.intrip.auth.dto.AuthResponse;
import com.intrip.auth.dto.LoginRequest;
import com.intrip.auth.security.JwtService;
import com.intrip.auth.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    @Override
    public AuthResponse login(LoginRequest loginRequest) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequest.email(),
                        loginRequest.password()));
        String token = jwtService.generateToken(authentication.getName());
        return new AuthResponse(
                token,
                "Bearer",
                jwtService.getExpirationSeconds());

    }
}
