package com.tradingsim.platform.auth.dto;

public record AuthResponse(
        String token,
        String email,
        Long userId
) {
}
