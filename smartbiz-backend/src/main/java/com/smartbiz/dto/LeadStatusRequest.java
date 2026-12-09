package com.smartbiz.dto;

import com.smartbiz.entity.enums.LeadStatus;
import jakarta.validation.constraints.NotNull;

public record LeadStatusRequest(
    @NotNull(message = "Lead status is required")
    LeadStatus status
) {}
