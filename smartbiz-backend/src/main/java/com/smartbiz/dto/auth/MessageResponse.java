package com.smartbiz.dto.auth;

public record MessageResponse(
    String message,
    String resetToken
) {
    public MessageResponse(String message) {
        this(message, null);
    }
}
