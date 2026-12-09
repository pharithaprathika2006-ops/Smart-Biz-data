package com.smartbiz.dto;

import com.smartbiz.entity.enums.LeadStatus;
import com.smartbiz.entity.enums.Priority;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record LeadDto(
    Long id,
    String leadName,
    String email,
    String phone,
    String companyName,
    String source,
    LeadStatus status,
    Priority priority,
    BigDecimal estimatedBudget,
    Integer engagementScore,
    Integer budgetScore,
    Integer interestScore,
    Integer totalScore,
    LocalDate followUpDate,
    Long assignedToId,
    String assignedToName,
    Long convertedCustomerId,
    String convertedCustomerName,
    String notes,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {}
