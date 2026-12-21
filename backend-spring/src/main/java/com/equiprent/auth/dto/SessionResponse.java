package com.equiprent.auth.dto;

import com.equiprent.user.UserRole;

public record SessionResponse(String accessToken, String refreshToken, String tokenType,
                              long expiresIn, Long userId, UserRole role) {
    @Override public String toString() { return "SessionResponse[REDACTED]"; }
}
