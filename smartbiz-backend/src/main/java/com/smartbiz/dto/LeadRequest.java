package com.smartbiz.dto;

import com.smartbiz.entity.enums.LeadStatus;
import com.smartbiz.entity.enums.Priority;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

public record LeadRequest(
    @NotBlank(message = "Lead name is required")
    @Size(max = 120)
    String leadName,

    @NotBlank(message = "Email is required")
    @Email(message = "Valid email is required")
    @Size(max = 150)
    String email,

    @Size(max = 30)
    String phone,

    @Size(max = 150)
    String companyName,

    @Size(max = 80)
    String source,

    LeadStatus status,
    Priority priority,

    @DecimalMin(value = "0.00", message = "Estimated budget cannot be negative")
    BigDecimal estimatedBudget,

    @Min(0) @Max(40)
    Integer engagementScore,

    @Min(0) @Max(35)
    Integer budgetScore,

    @Min(0) @Max(25)
    Integer interestScore,

    LocalDate followUpDate,
    Long assignedToId,
    String notes
) {}
