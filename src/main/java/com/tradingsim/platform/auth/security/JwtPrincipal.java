package com.tradingsim.platform.auth.security;

public record JwtPrincipal(Long userId, String email) {
}
