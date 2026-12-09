package com.smartbiz.dto;

import com.smartbiz.entity.enums.CustomerStatus;
import com.smartbiz.entity.enums.CustomerType;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CustomerRequest(
    @Size(max = 30)
    String customerCode,

    @NotBlank(message = "Customer name is required")
    @Size(max = 120)
    String customerName,

    @NotBlank(message = "Email is required")
    @Email(message = "Valid email is required")
    @Size(max = 150)
    String email,

    @NotBlank(message = "Phone is required")
    @Size(max = 30)
    String phone,

    @Size(max = 150)
    String companyName,

    @Size(max = 255)
    String address,

    CustomerType customerType,
    CustomerStatus status,
    Long accountManagerId
) {}
