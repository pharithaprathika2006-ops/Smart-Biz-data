package com.smartbiz.dto.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateProfileRequest(
    @NotBlank(message = "Full name is required")
    @Size(max = 120)
    String fullName,

    @Size(max = 30)
    String phone
) {}
