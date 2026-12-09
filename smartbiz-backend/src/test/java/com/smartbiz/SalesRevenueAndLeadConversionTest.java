package com.smartbiz;

import com.smartbiz.dto.CustomerDto;
import com.smartbiz.dto.DealRequest;
import com.smartbiz.dto.LeadConvertRequest;
import com.smartbiz.dto.LeadRequest;
import com.smartbiz.entity.Department;
import com.smartbiz.entity.Employee;
import com.smartbiz.entity.User;
import com.smartbiz.entity.enums.*;
import com.smartbiz.repository.*;
import com.smartbiz.security.CustomUserDetails;
import com.smartbiz.service.DashboardAnalyticsService;
import com.smartbiz.service.DealService;
import com.smartbiz.service.LeadService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
@Transactional
class SalesRevenueAndLeadConversionTest {

    @Autowired private LeadService leadService;
    @Autowired private DealService dealService;
    @Autowired private DashboardAnalyticsService dashboardService;
    @Autowired private DepartmentRepository departmentRepository;
    @Autowired private EmployeeRepository employeeRepository;
    @Autowired private UserRepository userRepository;
    @Autowired private PasswordEncoder passwordEncoder;

    private Employee salesRep;

    @BeforeEach
    void setupSecurityAndFixtures() {
        User admin = new User();
        admin.setFullName("Admin Tester");
        admin.setEmail("admin.test@smartbiz.local");
        admin.setPasswordHash(passwordEncoder.encode("Password123!"));
        admin.setRole(Role.ADMIN);
        admin = userRepository.save(admin);

        CustomUserDetails details = new CustomUserDetails(admin);
        SecurityContextHolder.getContext().setAuthentication(
            new UsernamePasswordAuthenticationToken(details, null, details.getAuthorities())
        );

        Department dept = new Department();
        dept.setCode("SLS");
        dept.setName("Sales");
        dept = departmentRepository.save(dept);

        salesRep = new Employee();
        salesRep.setEmployeeCode("EMP-T01");
        salesRep.setDepartment(dept);
        salesRep.setFullName("Jordan Lee");
        salesRep.setEmail("jordan.lee@smartbiz.local");
        salesRep.setPhone("555-0100");
        salesRep.setDesignation("Account Executive");
        salesRep.setJoiningDate(LocalDate.now().minusMonths(6));
        salesRep.setSalary(new BigDecimal("85000.00"));
        salesRep.setStatus(EmployeeStatus.ACTIVE);
        salesRep = employeeRepository.save(salesRep);
    }

    @Test
    void onlyWonDealsShouldCountTowardRecognizedRevenue() {
        LeadRequest leadReq = new LeadRequest(
            "Acme Buyer", "buyer@acme.test", "555-0199", "Acme Corp",
            "REFERRAL", LeadStatus.QUALIFIED, Priority.HIGH, new BigDecimal("50000.00"),
            30, 30, 20, LocalDate.now().plusDays(2), salesRep.getId(), "High-intent buyer"
        );
        var lead = leadService.create(leadReq);
        assertEquals(80, lead.totalScore());

        CustomerDto customer = leadService.convertLead(
            lead.id(),
            new LeadConvertRequest(CustomerType.ENTERPRISE, false, null, null, null)
        );
        assertNotNull(customer.id());

        dealService.create(new DealRequest(
            null, "Won Enterprise License", customer.id(), lead.id(), salesRep.getId(),
            DealStage.WON, new BigDecimal("42000.00"), LocalDate.now(), "Signed"
        ));
        dealService.create(new DealRequest(
            null, "Pending Proposal", customer.id(), null, salesRep.getId(),
            DealStage.PROPOSAL, new BigDecimal("99000.00"), LocalDate.now().plusDays(15), "Pending"
        ));
        dealService.create(new DealRequest(
            null, "Lost Expansion", customer.id(), null, salesRep.getId(),
            DealStage.LOST, new BigDecimal("25000.00"), LocalDate.now(), "Lost"
        ));

        var summary = dashboardService.getSummary();
        assertEquals(0, new BigDecimal("42000.00").compareTo(summary.totalRecognizedRevenue()));
        assertEquals(1, summary.wonDeals());
    }
}
