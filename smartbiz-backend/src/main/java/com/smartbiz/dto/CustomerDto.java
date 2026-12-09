package com.smartbiz.dto;

import com.smartbiz.entity.enums.CustomerStatus;
import com.smartbiz.entity.enums.CustomerType;
import java.time.LocalDateTime;

public record CustomerDto(
    Long id,
    String customerCode,
    String customerName,
    String email,
    String phone,
    String companyName,
    String address,
    CustomerType customerType,
    CustomerStatus status,
    Long accountManagerId,
    String accountManagerName,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {}
