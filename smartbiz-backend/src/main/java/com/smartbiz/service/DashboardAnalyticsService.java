package com.smartbiz.service;

import com.smartbiz.dto.*;
import java.time.LocalDate;
import java.util.List;

public interface DashboardAnalyticsService {
    DashboardSummaryDto getSummary();
    List<MonthlyRevenuePointDto> getMonthlyRevenue(Long departmentId, LocalDate startDate, LocalDate endDate);
    List<StageSummaryDto> getSalesPipeline();
    List<LabelCountDto> getLeadStatusBreakdown();
    List<EmployeePerformanceDto> getEmployeePerformance();
    List<LabelCountDto> getCustomerGrowth();
    List<LabelCountDto> getProjectStatusBreakdown();
    List<LabelCountDto> getTaskStatusBreakdown();
    List<LabelCountDto> getDepartmentHeadcount();
}
