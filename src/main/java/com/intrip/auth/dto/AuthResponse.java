package com.intrip.auth.dto;

public record AuthResponse(
        String accessToken,
        String tokenType,
        Long expiresIn
) {
}
