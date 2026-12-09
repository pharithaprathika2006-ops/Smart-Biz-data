package com.smartbiz.service.impl;

import com.smartbiz.dto.*;
import com.smartbiz.entity.enums.DealStage;
import com.smartbiz.entity.enums.LeadStatus;
import com.smartbiz.entity.enums.TaskStatus;
import com.smartbiz.repository.*;
import com.smartbiz.service.DashboardAnalyticsService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
public class DashboardAnalyticsServiceImpl implements DashboardAnalyticsService {

    private final EmployeeRepository employeeRepository;
    private final CustomerRepository customerRepository;
    private final LeadRepository leadRepository;
    private final ProjectRepository projectRepository;
    private final DealRepository dealRepository;
    private final TaskRepository taskRepository;

    public DashboardAnalyticsServiceImpl(
        EmployeeRepository employeeRepository,
        CustomerRepository customerRepository,
        LeadRepository leadRepository,
        ProjectRepository projectRepository,
        DealRepository dealRepository,
        TaskRepository taskRepository
    ) {
        this.employeeRepository = employeeRepository;
        this.customerRepository = customerRepository;
        this.leadRepository = leadRepository;
        this.projectRepository = projectRepository;
        this.dealRepository = dealRepository;
        this.taskRepository = taskRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public DashboardSummaryDto getSummary() {
        long totalEmployees = employeeRepository.count();
        long totalCustomers = customerRepository.count();
        long totalLeads = leadRepository.count();
        long convertedLeads = leadRepository.countByStatus(LeadStatus.CONVERTED);
        double leadConversionRate = totalLeads > 0 ? Math.round((convertedLeads * 10000.0) / totalLeads) / 100.0 : 0.0;
        long totalProjects = projectRepository.count();
        long totalDeals = dealRepository.count();
        long wonDeals = dealRepository.countByStage(DealStage.WON);
        BigDecimal totalRevenue = dealRepository.sumRecognizedRevenue();
        long completedTasks = taskRepository.countByStatus(TaskStatus.COMPLETED);
        long pendingTasks = taskRepository.countByStatusNot(TaskStatus.COMPLETED);
        long overdueTasks = taskRepository.findUpcomingOrOverdueTasks(LocalDate.now().minusDays(1)).size();

        return new DashboardSummaryDto(
            totalEmployees,
            totalCustomers,
            totalLeads,
            convertedLeads,
            leadConversionRate,
            totalProjects,
            totalDeals,
            wonDeals,
            totalRevenue != null ? totalRevenue : BigDecimal.ZERO,
            pendingTasks,
            completedTasks,
            overdueTasks
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<MonthlyRevenuePointDto> getMonthlyRevenue(Long departmentId, LocalDate startDate, LocalDate endDate) {
        LocalDateTime start = startDate != null ? startDate.atStartOfDay() : null;
        LocalDateTime end = endDate != null ? endDate.atTime(LocalTime.MAX) : null;

        return dealRepository.findMonthlyRecognizedRevenue(departmentId, start, end)
            .stream()
            .map(row -> {
                int year = ((Number) row[0]).intValue();
                int month = ((Number) row[1]).intValue();
                String monthKey = String.format("%04d-%02d", year, month);
                BigDecimal rev = (BigDecimal) row[2];
                long count = ((Number) row[3]).longValue();
                return new MonthlyRevenuePointDto(monthKey, rev, count);
            })
            .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<StageSummaryDto> getSalesPipeline() {
        return dealRepository.summarizeDealsByStage()
            .stream()
            .map(row -> new StageSummaryDto(
                row[0].toString(),
                ((Number) row[1]).longValue(),
                (BigDecimal) row[2]
            ))
            .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<LabelCountDto> getLeadStatusBreakdown() {
        return leadRepository.countLeadsByStatus()
            .stream()
            .map(row -> new LabelCountDto(row[0].toString(), ((Number) row[1]).longValue()))
            .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmployeePerformanceDto> getEmployeePerformance() {
        return taskRepository.summarizeEmployeeTaskPerformance()
            .stream()
            .map(row -> {
                Long id = ((Number) row[0]).longValue();
                String name = (String) row[1];
                long total = ((Number) row[2]).longValue();
                long completed = ((Number) row[3]).longValue();
                double rate = total > 0 ? Math.round((completed * 10000.0) / total) / 100.0 : 0.0;
                return new EmployeePerformanceDto(id, name, total, completed, rate);
            })
            .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<LabelCountDto> getCustomerGrowth() {
        return customerRepository.findMonthlyCustomerGrowth()
            .stream()
            .map(row -> {
                int year = ((Number) row[0]).intValue();
                int month = ((Number) row[1]).intValue();
                return new LabelCountDto(String.format("%04d-%02d", year, month), ((Number) row[2]).longValue());
            })
            .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<LabelCountDto> getProjectStatusBreakdown() {
        return projectRepository.countProjectsByStatus()
            .stream()
            .map(row -> new LabelCountDto(row[0].toString(), ((Number) row[1]).longValue()))
            .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<LabelCountDto> getTaskStatusBreakdown() {
        return taskRepository.countTasksByStatus()
            .stream()
            .map(row -> new LabelCountDto(row[0].toString(), ((Number) row[1]).longValue()))
            .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<LabelCountDto> getDepartmentHeadcount() {
        return employeeRepository.countEmployeesByDepartment()
            .stream()
            .map(row -> new LabelCountDto((String) row[0], ((Number) row[1]).longValue()))
            .toList();
    }
}
