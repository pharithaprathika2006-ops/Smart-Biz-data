package com.smartbiz.controller;

import com.smartbiz.dto.*;
import com.smartbiz.service.DashboardAnalyticsService;
import com.smartbiz.service.ReportExportService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/reports")
@PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
public class ReportController {

    private final DashboardAnalyticsService analyticsService;
    private final ReportExportService reportExportService;

    public ReportController(DashboardAnalyticsService analyticsService, ReportExportService reportExportService) {
        this.analyticsService = analyticsService;
        this.reportExportService = reportExportService;
    }

    @GetMapping("/revenue")
    public ResponseEntity<List<MonthlyRevenuePointDto>> revenueReport(
        @RequestParam(required = false) Long departmentId,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate
    ) {
        return ResponseEntity.ok(analyticsService.getMonthlyRevenue(departmentId, startDate, endDate));
    }

    @GetMapping("/employees")
    public ResponseEntity<List<EmployeePerformanceDto>> employeesReport() {
        return ResponseEntity.ok(analyticsService.getEmployeePerformance());
    }

    @GetMapping("/projects")
    public ResponseEntity<List<LabelCountDto>> projectsReport() {
        return ResponseEntity.ok(analyticsService.getProjectStatusBreakdown());
    }

    @GetMapping("/sales")
    public ResponseEntity<List<StageSummaryDto>> salesReport() {
        return ResponseEntity.ok(analyticsService.getSalesPipeline());
    }

    @GetMapping("/export")
    public ResponseEntity<byte[]> exportReport(
        @RequestParam String module,
        @RequestParam(defaultValue = "pdf") String format,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
        @RequestParam(required = false) Long departmentId
    ) {
        byte[] bytes = reportExportService.exportReport(module, format, startDate, endDate, departmentId);
        boolean isExcel = format.equalsIgnoreCase("excel") || format.equalsIgnoreCase("xlsx");
        String ext = isExcel ? "xlsx" : "pdf";
        MediaType mediaType = isExcel
            ? MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
            : MediaType.APPLICATION_PDF;

        String safeModule = module.replaceAll("[^a-zA-Z0-9_-]", "");
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"smartbiz-" + safeModule + "-report." + ext + "\"")
            .contentType(mediaType)
            .body(bytes);
    }
}
