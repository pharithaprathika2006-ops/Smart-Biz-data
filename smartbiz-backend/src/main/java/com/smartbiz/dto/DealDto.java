package com.smartbiz.dto;

import com.smartbiz.entity.enums.DealStage;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record DealDto(
    Long id,
    String dealCode,
    String title,
    Long customerId,
    String customerName,
    Long leadId,
    String leadName,
    Long salesRepId,
    String salesRepName,
    DealStage stage,
    BigDecimal dealValue,
    LocalDate expectedCloseDate,
    LocalDateTime closedAt,
    String notes,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {}
