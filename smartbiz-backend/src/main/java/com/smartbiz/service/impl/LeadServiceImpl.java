package com.smartbiz.service.impl;

import com.smartbiz.config.LeadScoringConfig;
import com.smartbiz.dto.*;
import com.smartbiz.entity.*;
import com.smartbiz.entity.enums.*;
import com.smartbiz.exception.BadRequestException;
import com.smartbiz.exception.ResourceNotFoundException;
import com.smartbiz.mapper.EntityMapper;
import com.smartbiz.repository.*;
import com.smartbiz.service.AuditLogService;
import com.smartbiz.service.LeadService;
import com.smartbiz.service.NotificationService;
import com.smartbiz.util.CodeGenerator;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class LeadServiceImpl implements LeadService {

    private final LeadRepository leadRepository;
    private final EmployeeRepository employeeRepository;
    private final CustomerRepository customerRepository;
    private final DealRepository dealRepository;
    private final LeadActivityRepository leadActivityRepository;
    private final LeadScoringConfig leadScoringConfig;
    private final NotificationService notificationService;
    private final AuditLogService auditLogService;
    private final EntityMapper mapper;

    public LeadServiceImpl(
        LeadRepository leadRepository,
        EmployeeRepository employeeRepository,
        CustomerRepository customerRepository,
        DealRepository dealRepository,
        LeadActivityRepository leadActivityRepository,
        LeadScoringConfig leadScoringConfig,
        NotificationService notificationService,
        AuditLogService auditLogService,
        EntityMapper mapper
    ) {
        this.leadRepository = leadRepository;
        this.employeeRepository = employeeRepository;
        this.customerRepository = customerRepository;
        this.dealRepository = dealRepository;
        this.leadActivityRepository = leadActivityRepository;
        this.leadScoringConfig = leadScoringConfig;
        this.notificationService = notificationService;
        this.auditLogService = auditLogService;
        this.mapper = mapper;
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<LeadDto> search(String search, LeadStatus status, Priority priority, Long assignedToId, Pageable pageable) {
        String q = (search == null || search.isBlank()) ? null : search.trim();
        Page<LeadDto> page = leadRepository.searchLeads(q, status, priority, assignedToId, pageable).map(mapper::toLeadDto);
        return PagedResponse.from(page);
    }

    @Override
    @Transactional(readOnly = true)
    public LeadDto getById(Long id) {
        Lead lead = leadRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Lead not found."));
        return mapper.toLeadDto(lead);
    }

    @Override
    @Transactional
    public LeadDto create(LeadRequest request) {
        Lead lead = new Lead();
        applyRequest(lead, request);
        lead = leadRepository.save(lead);

        if (lead.getAssignedTo() != null && lead.getAssignedTo().getUser() != null) {
            notificationService.createNotification(
                lead.getAssignedTo().getUser(),
                "New Lead Assigned: " + lead.getLeadName(),
                "You have been assigned lead " + lead.getLeadName() + " (Score: " + lead.getTotalScore() + "/100).",
                NotificationType.LEAD_ASSIGNED,
                "LEAD",
                lead.getId()
            );
        }

        auditLogService.logCurrent("CREATE", "LEAD", lead.getId(), "Created lead " + lead.getLeadName());
        return mapper.toLeadDto(lead);
    }

    @Override
    @Transactional
    public LeadDto update(Long id, LeadRequest request) {
        Lead lead = leadRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Lead not found."));
        Long previousAssigneeId = lead.getAssignedTo() != null ? lead.getAssignedTo().getId() : null;
        applyRequest(lead, request);
        lead = leadRepository.save(lead);

        if (lead.getAssignedTo() != null
            && !lead.getAssignedTo().getId().equals(previousAssigneeId)
            && lead.getAssignedTo().getUser() != null) {
            notificationService.createNotification(
                lead.getAssignedTo().getUser(),
                "Lead Assigned: " + lead.getLeadName(),
                "Lead " + lead.getLeadName() + " has been assigned to you.",
                NotificationType.LEAD_ASSIGNED,
                "LEAD",
                lead.getId()
            );
        }

        auditLogService.logCurrent("UPDATE", "LEAD", lead.getId(), "Updated lead " + lead.getLeadName());
        return mapper.toLeadDto(lead);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Lead lead = leadRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Lead not found."));
        leadRepository.delete(lead);
        auditLogService.logCurrent("DELETE", "LEAD", id, "Deleted lead " + lead.getLeadName());
    }

    @Override
    @Transactional
    public LeadDto assignLead(Long id, Long employeeId) {
        Lead lead = leadRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Lead not found."));
        Employee emp = employeeRepository.findById(employeeId)
            .orElseThrow(() -> new ResourceNotFoundException("Employee not found."));
        lead.setAssignedTo(emp);
        lead = leadRepository.save(lead);

        if (emp.getUser() != null) {
            notificationService.createNotification(
                emp.getUser(),
                "Lead Assigned: " + lead.getLeadName(),
                "Lead " + lead.getLeadName() + " has been assigned to you.",
                NotificationType.LEAD_ASSIGNED,
                "LEAD",
                lead.getId()
            );
        }
        auditLogService.logCurrent("ASSIGN", "LEAD", lead.getId(), "Assigned lead " + lead.getLeadName() + " to " + emp.getFullName());
        return mapper.toLeadDto(lead);
    }

    @Override
    @Transactional
    public LeadDto updateStatus(Long id, LeadStatus status) {
        Lead lead = leadRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Lead not found."));
        lead.setStatus(status);
        lead = leadRepository.save(lead);
        auditLogService.logCurrent("STATUS_CHANGE", "LEAD", lead.getId(), "Updated lead status to " + status);
        return mapper.toLeadDto(lead);
    }

    @Override
    @Transactional
    public CustomerDto convertLead(Long id, LeadConvertRequest request) {
        Lead lead = leadRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Lead not found."));

        if (lead.getStatus() == LeadStatus.CONVERTED && lead.getConvertedCustomer() != null) {
            throw new BadRequestException("Lead has already been converted to customer " + lead.getConvertedCustomer().getCustomerCode());
        }
        if (lead.getStatus() == LeadStatus.LOST) {
            throw new BadRequestException("Cannot convert a LOST lead.");
        }

        // Reuse existing customer with matching email to avoid duplicates
        String email = lead.getEmail().trim().toLowerCase();
        Customer customer = customerRepository.findByEmailIgnoreCase(email).orElseGet(() -> {
            Customer c = new Customer();
            c.setCustomerCode(CodeGenerator.generate("CUST"));
            c.setCustomerName(lead.getLeadName());
            c.setEmail(email);
            c.setPhone(lead.getPhone() != null && !lead.getPhone().isBlank() ? lead.getPhone() : "N/A");
            c.setCompanyName(lead.getCompanyName());
            c.setCustomerType(request != null && request.customerType() != null ? request.customerType() : CustomerType.SMB);
            c.setStatus(CustomerStatus.ACTIVE);
            c.setAccountManager(lead.getAssignedTo());
            return customerRepository.save(c);
        });

        lead.setStatus(LeadStatus.CONVERTED);
        lead.setConvertedCustomer(customer);
        leadRepository.save(lead);

        if (request != null && Boolean.TRUE.equals(request.createDeal())) {
            Employee salesRep = lead.getAssignedTo();
            if (salesRep == null) {
                throw new BadRequestException("Lead must be assigned to an employee before creating a sales deal during conversion.");
            }
            Deal deal = new Deal();
            deal.setDealCode(CodeGenerator.generate("DEAL"));
            deal.setTitle(
                request.dealTitle() != null && !request.dealTitle().isBlank()
                    ? request.dealTitle().trim()
                    : (lead.getCompanyName() != null ? lead.getCompanyName() + " Opportunity" : lead.getLeadName() + " Deal")
            );
            deal.setCustomer(customer);
            deal.setLead(lead);
            deal.setSalesRep(salesRep);
            deal.setStage(DealStage.NEW);
            BigDecimal value = request.dealValue() != null
                ? request.dealValue()
                : (lead.getEstimatedBudget() != null ? lead.getEstimatedBudget() : BigDecimal.ZERO);
            deal.setDealValue(value);
            deal.setExpectedCloseDate(request.expectedCloseDate());
            dealRepository.save(deal);
        }

        auditLogService.logCurrent("CONVERT", "LEAD", lead.getId(), "Converted lead " + lead.getLeadName() + " to customer " + customer.getCustomerCode());
        return mapper.toCustomerDto(customer);
    }

    @Override
    @Transactional(readOnly = true)
    public List<LeadActivityDto> getActivities(Long leadId) {
        if (!leadRepository.existsById(leadId)) {
            throw new ResourceNotFoundException("Lead not found.");
        }
        return leadActivityRepository.findByLeadIdOrderByActivityDateDesc(leadId)
            .stream()
            .map(mapper::toLeadActivityDto)
            .toList();
    }

    @Override
    @Transactional
    public LeadActivityDto addActivity(Long leadId, LeadActivityRequest request) {
        Lead lead = leadRepository.findById(leadId)
            .orElseThrow(() -> new ResourceNotFoundException("Lead not found."));
        LeadActivity activity = new LeadActivity();
        activity.setLead(lead);
        if (lead.getConvertedCustomer() != null) {
            activity.setCustomer(lead.getConvertedCustomer());
        }
        if (request.performedById() != null) {
            Employee emp = employeeRepository.findById(request.performedById())
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found."));
            activity.setPerformedBy(emp);
        }
        activity.setActivityType(request.activityType());
        activity.setSubject(request.subject().trim());
        activity.setDescription(request.description());
        activity.setActivityDate(request.activityDate() != null ? request.activityDate() : LocalDateTime.now());
        activity = leadActivityRepository.save(activity);

        auditLogService.logCurrent("CREATE", "LEAD_ACTIVITY", activity.getId(), "Added follow-up activity for lead " + lead.getLeadName());
        return mapper.toLeadActivityDto(activity);
    }

    private void applyRequest(Lead lead, LeadRequest request) {
        lead.setLeadName(request.leadName().trim());
        lead.setEmail(request.email().trim().toLowerCase());
        lead.setPhone(request.phone());
        lead.setCompanyName(request.companyName());
        lead.setSource(request.source() != null && !request.source().isBlank() ? request.source().trim() : "WEBSITE");
        if (request.status() != null) {
            lead.setStatus(request.status());
        }
        if (request.priority() != null) {
            lead.setPriority(request.priority());
        }
        lead.setEstimatedBudget(request.estimatedBudget());

        int eng = clamp(request.engagementScore(), leadScoringConfig.getMaxEngagement());
        int bud = clamp(request.budgetScore(), leadScoringConfig.getMaxBudget());
        int itr = clamp(request.interestScore(), leadScoringConfig.getMaxInterest());
        lead.setEngagementScore(eng);
        lead.setBudgetScore(bud);
        lead.setInterestScore(itr);
        lead.setTotalScore(eng + bud + itr);

        lead.setFollowUpDate(request.followUpDate());
        lead.setNotes(request.notes());

        if (request.assignedToId() != null) {
            Employee emp = employeeRepository.findById(request.assignedToId())
                .orElseThrow(() -> new ResourceNotFoundException("Assigned employee not found."));
            lead.setAssignedTo(emp);
        } else {
            lead.setAssignedTo(null);
        }
    }

    private int clamp(Integer val, int max) {
        if (val == null) return 0;
        return Math.max(0, Math.min(max, val));
    }
}
