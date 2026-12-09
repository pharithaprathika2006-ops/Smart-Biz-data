package com.smartbiz.dto;

import com.smartbiz.entity.enums.DealStage;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;

public record DealRequest(
    @Size(max = 30)
    String dealCode,

    @NotBlank(message = "Deal title is required")
    @Size(max = 150)
    String title,

    @NotNull(message = "Customer is required")
    Long customerId,

    Long leadId,

    @NotNull(message = "Sales representative is required")
    Long salesRepId,

    DealStage stage,

    @NotNull(message = "Deal value is required")
    @DecimalMin(value = "0.00", message = "Deal value must be zero or positive")
    BigDecimal dealValue,

    LocalDate expectedCloseDate,
    String notes
) {}
