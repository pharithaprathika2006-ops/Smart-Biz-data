package com.smartbiz.dto;

import java.math.BigDecimal;

public record MonthlyRevenuePointDto(
    String month,
    BigDecimal revenue,
    long dealCount
) {}
