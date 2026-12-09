package com.smartbiz.dto;

public record EmployeePerformanceDto(
    Long employeeId,
    String employeeName,
    long totalTasks,
    long completedTasks,
    double completionRate
) {}
