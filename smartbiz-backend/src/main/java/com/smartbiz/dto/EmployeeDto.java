package com.smartbiz.dto;

import com.smartbiz.entity.enums.EmployeeStatus;
import com.smartbiz.entity.enums.Role;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record EmployeeDto(
    Long id,
    String employeeCode,
    Long userId,
    Role userRole,
    Long departmentId,
    String departmentName,
    String fullName,
    String email,
    String phone,
    String designation,
    LocalDate joiningDate,
    BigDecimal salary,
    EmployeeStatus status,
    long totalTasks,
    long completedTasks,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {}
