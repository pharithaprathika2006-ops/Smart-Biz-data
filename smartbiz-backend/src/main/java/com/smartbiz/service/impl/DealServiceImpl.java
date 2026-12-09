package com.smartbiz.service.impl;

import com.smartbiz.dto.DealDto;
import com.smartbiz.dto.DealRequest;
import com.smartbiz.dto.PagedResponse;
import com.smartbiz.entity.Customer;
import com.smartbiz.entity.Deal;
import com.smartbiz.entity.Employee;
import com.smartbiz.entity.Lead;
import com.smartbiz.entity.enums.DealStage;
import com.smartbiz.entity.enums.NotificationType;
import com.smartbiz.exception.DuplicateResourceException;
import com.smartbiz.exception.ResourceNotFoundException;
import com.smartbiz.mapper.EntityMapper;
import com.smartbiz.repository.CustomerRepository;
import com.smartbiz.repository.DealRepository;
import com.smartbiz.repository.EmployeeRepository;
import com.smartbiz.repository.LeadRepository;
import com.smartbiz.service.AuditLogService;
import com.smartbiz.service.DealService;
import com.smartbiz.service.NotificationService;
import com.smartbiz.util.CodeGenerator;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;

@Service
public class DealServiceImpl implements DealService {

    private final DealRepository dealRepository;
    private final CustomerRepository customerRepository;
    private final LeadRepository leadRepository;
    private final EmployeeRepository employeeRepository;
    private final NotificationService notificationService;
    private final AuditLogService auditLogService;
    private final EntityMapper mapper;

    public DealServiceImpl(
        DealRepository dealRepository,
        CustomerRepository customerRepository,
        LeadRepository leadRepository,
        EmployeeRepository employeeRepository,
        NotificationService notificationService,
        AuditLogService auditLogService,
        EntityMapper mapper
    ) {
        this.dealRepository = dealRepository;
        this.customerRepository = customerRepository;
        this.leadRepository = leadRepository;
        this.employeeRepository = employeeRepository;
        this.notificationService = notificationService;
        this.auditLogService = auditLogService;
        this.mapper = mapper;
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<DealDto> search(String search, DealStage stage, Long salesRepId, Long customerId, Pageable pageable) {
        String q = (search == null || search.isBlank()) ? null : search.trim();
        Page<DealDto> page = dealRepository.searchDeals(q, stage, salesRepId, customerId, pageable).map(mapper::toDealDto);
        return PagedResponse.from(page);
    }

    @Override
    @Transactional(readOnly = true)
    public DealDto getById(Long id) {
        Deal deal = dealRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Deal not found."));
        return mapper.toDealDto(deal);
    }

    @Override
    @Transactional
    public DealDto create(DealRequest request) {
        String code = (request.dealCode() != null && !request.dealCode().isBlank())
            ? request.dealCode().trim().toUpperCase()
            : CodeGenerator.generate("DEAL");
        if (dealRepository.existsByDealCodeIgnoreCase(code)) {
            throw new DuplicateResourceException("Deal code already exists.");
        }

        Deal deal = new Deal();
        deal.setDealCode(code);
        applyRequest(deal, request);
        deal = dealRepository.save(deal);

        if (deal.getSalesRep().getUser() != null) {
            notificationService.createNotification(
                deal.getSalesRep().getUser(),
                "New Deal Created: " + deal.getTitle(),
                "Deal " + deal.getDealCode() + " (" + deal.getStage() + ") has been assigned to you.",
                NotificationType.DEAL_STATUS_CHANGED,
                "DEAL",
                deal.getId()
            );
        }

        auditLogService.logCurrent("CREATE", "DEAL", deal.getId(), "Created deal " + deal.getTitle() + " (" + deal.getStage() + ")");
        return mapper.toDealDto(deal);
    }

    @Override
    @Transactional
    public DealDto update(Long id, DealRequest request) {
        Deal deal = dealRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Deal not found."));
        DealStage previousStage = deal.getStage();

        applyRequest(deal, request);
        deal = dealRepository.save(deal);

        if (previousStage != deal.getStage() && deal.getSalesRep().getUser() != null) {
            notificationService.createNotification(
                deal.getSalesRep().getUser(),
                "Deal Stage Updated: " + deal.getTitle(),
                "Deal " + deal.getDealCode() + " moved from " + previousStage + " to " + deal.getStage() + ".",
                NotificationType.DEAL_STATUS_CHANGED,
                "DEAL",
                deal.getId()
            );
        }

        auditLogService.logCurrent("UPDATE", "DEAL", deal.getId(), "Updated deal " + deal.getTitle() + " (stage: " + deal.getStage() + ")");
        return mapper.toDealDto(deal);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Deal deal = dealRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Deal not found."));
        dealRepository.delete(deal);
        auditLogService.logCurrent("DELETE", "DEAL", id, "Deleted deal " + deal.getTitle());
    }

    private void applyRequest(Deal deal, DealRequest request) {
        Customer customer = customerRepository.findById(request.customerId())
            .orElseThrow(() -> new ResourceNotFoundException("Customer not found."));
        Employee salesRep = employeeRepository.findById(request.salesRepId())
            .orElseThrow(() -> new ResourceNotFoundException("Sales representative not found."));

        deal.setTitle(request.title().trim());
        deal.setCustomer(customer);
        deal.setSalesRep(salesRep);
        deal.setDealValue(request.dealValue());
        deal.setExpectedCloseDate(request.expectedCloseDate());
        deal.setNotes(request.notes());

        if (request.leadId() != null) {
            Lead lead = leadRepository.findById(request.leadId())
                .orElseThrow(() -> new ResourceNotFoundException("Lead not found."));
            deal.setLead(lead);
        } else {
            deal.setLead(null);
        }

        DealStage targetStage = request.stage() != null ? request.stage() : deal.getStage();
        deal.setStage(targetStage);

        if (targetStage == DealStage.WON || targetStage == DealStage.LOST) {
            if (deal.getClosedAt() == null) {
                deal.setClosedAt(LocalDateTime.now());
            }
        } else {
            deal.setClosedAt(null);
        }
    }
}
