package com.smartbiz.controller;

import com.smartbiz.dto.*;
import com.smartbiz.service.DashboardAnalyticsService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/analytics")
@PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
public class AnalyticsController {

    private final DashboardAnalyticsService analyticsService;

    public AnalyticsController(DashboardAnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    @GetMapping("/revenue")
    public ResponseEntity<List<MonthlyRevenuePointDto>> revenue(
        @RequestParam(required = false) Long departmentId,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate
    ) {
        return ResponseEntity.ok(analyticsService.getMonthlyRevenue(departmentId, startDate, endDate));
    }

    @GetMapping("/sales")
    public ResponseEntity<List<StageSummaryDto>> sales() {
        return ResponseEntity.ok(analyticsService.getSalesPipeline());
    }

    @GetMapping("/customers")
    public ResponseEntity<List<LabelCountDto>> customers() {
        return ResponseEntity.ok(analyticsService.getCustomerGrowth());
    }

    @GetMapping("/projects")
    public ResponseEntity<List<LabelCountDto>> projects() {
        return ResponseEntity.ok(analyticsService.getProjectStatusBreakdown());
    }

    @GetMapping("/tasks")
    public ResponseEntity<List<LabelCountDto>> tasks() {
        return ResponseEntity.ok(analyticsService.getTaskStatusBreakdown());
    }

    @GetMapping("/departments")
    public ResponseEntity<List<LabelCountDto>> departments() {
        return ResponseEntity.ok(analyticsService.getDepartmentHeadcount());
    }

    @GetMapping("/employees")
    public ResponseEntity<List<EmployeePerformanceDto>> employees() {
        return ResponseEntity.ok(analyticsService.getEmployeePerformance());
    }
}
