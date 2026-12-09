package com.smartbiz.controller;

import com.smartbiz.dto.*;
import com.smartbiz.mapper.EntityMapper;
import com.smartbiz.repository.AuditLogRepository;
import com.smartbiz.repository.TaskRepository;
import com.smartbiz.service.DashboardAnalyticsService;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final DashboardAnalyticsService dashboardService;
    private final TaskRepository taskRepository;
    private final AuditLogRepository auditLogRepository;
    private final EntityMapper mapper;

    public DashboardController(
        DashboardAnalyticsService dashboardService,
        TaskRepository taskRepository,
        AuditLogRepository auditLogRepository,
        EntityMapper mapper
    ) {
        this.dashboardService = dashboardService;
        this.taskRepository = taskRepository;
        this.auditLogRepository = auditLogRepository;
        this.mapper = mapper;
    }

    @GetMapping("/summary")
    public ResponseEntity<DashboardSummaryDto> summary() {
        return ResponseEntity.ok(dashboardService.getSummary());
    }

    @GetMapping("/revenue")
    public ResponseEntity<List<MonthlyRevenuePointDto>> revenue(
        @RequestParam(required = false) Long departmentId,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate
    ) {
        return ResponseEntity.ok(dashboardService.getMonthlyRevenue(departmentId, startDate, endDate));
    }

    @GetMapping("/sales")
    public ResponseEntity<List<StageSummaryDto>> sales() {
        return ResponseEntity.ok(dashboardService.getSalesPipeline());
    }

    @GetMapping("/leads")
    public ResponseEntity<List<LabelCountDto>> leads() {
        return ResponseEntity.ok(dashboardService.getLeadStatusBreakdown());
    }

    @GetMapping("/employees")
    public ResponseEntity<List<EmployeePerformanceDto>> employees() {
        return ResponseEntity.ok(dashboardService.getEmployeePerformance());
    }

    @GetMapping("/upcoming-deadlines")
    public ResponseEntity<List<TaskDto>> upcomingDeadlines() {
        return ResponseEntity.ok(
            taskRepository.findUpcomingOrOverdueTasks(LocalDate.now().plusDays(7))
                .stream()
                .limit(8)
                .map(mapper::toTaskDto)
                .toList()
        );
    }

    @GetMapping("/recent-activities")
    public ResponseEntity<List<AuditLogDto>> recentActivities() {
        return ResponseEntity.ok(
            auditLogRepository.findAll(PageRequest.of(0, 8, Sort.by(Sort.Direction.DESC, "createdAt")))
                .getContent()
                .stream()
                .map(mapper::toAuditLogDto)
                .toList()
        );
    }
}
