package com.smartbiz.dto.auth;

public record AuthResponse(
    String accessToken,
    String tokenType,
    UserProfileResponse user
) {}
