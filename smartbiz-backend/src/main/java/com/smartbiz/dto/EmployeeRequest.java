package com.smartbiz.dto;

import com.smartbiz.entity.enums.EmployeeStatus;
import com.smartbiz.entity.enums.Role;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

public record EmployeeRequest(
    @Size(max = 30)
    String employeeCode,

    @NotNull(message = "Department is required")
    Long departmentId,

    @NotBlank(message = "Full name is required")
    @Size(max = 120)
    String fullName,

    @NotBlank(message = "Email is required")
    @Email(message = "Valid email is required")
    @Size(max = 150)
    String email,

    @NotBlank(message = "Phone is required")
    @Size(max = 30)
    String phone,

    @NotBlank(message = "Designation is required")
    @Size(max = 100)
    String designation,

    @NotNull(message = "Joining date is required")
    LocalDate joiningDate,

    @NotNull(message = "Salary is required")
    @DecimalMin(value = "0.00", message = "Salary must be zero or positive")
    BigDecimal salary,

    EmployeeStatus status,

    Boolean createLoginAccount,
    Role userRole,
    String initialPassword
) {}
