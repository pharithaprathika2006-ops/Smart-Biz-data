package com.smartbiz.dto;

import com.smartbiz.entity.enums.CustomerType;
import jakarta.validation.constraints.DecimalMin;
import java.math.BigDecimal;
import java.time.LocalDate;

public record LeadConvertRequest(
    CustomerType customerType,
    Boolean createDeal,
    String dealTitle,
    @DecimalMin(value = "0.00")
    BigDecimal dealValue,
    LocalDate expectedCloseDate
) {}
