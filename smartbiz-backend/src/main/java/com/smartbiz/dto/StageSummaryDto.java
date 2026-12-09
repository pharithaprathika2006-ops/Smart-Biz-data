package com.smartbiz.dto;

import java.math.BigDecimal;

public record StageSummaryDto(
    String stage,
    long count,
    BigDecimal totalValue
) {}
