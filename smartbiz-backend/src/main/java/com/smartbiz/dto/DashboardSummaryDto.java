package com.smartbiz.dto;

import java.math.BigDecimal;

public record DashboardSummaryDto(
    long totalEmployees,
    long totalCustomers,
    long totalLeads,
    long convertedLeads,
    double leadConversionRate,
    long totalProjects,
    long totalDeals,
    long wonDeals,
    BigDecimal totalRecognizedRevenue,
    long pendingTasks,
    long completedTasks,
    long overdueTasks
) {}
