package com.smartbiz.service.impl;

import com.smartbiz.dto.*;
import com.smartbiz.entity.Customer;
import com.smartbiz.entity.Employee;
import com.smartbiz.entity.LeadActivity;
import com.smartbiz.entity.enums.CustomerStatus;
import com.smartbiz.entity.enums.CustomerType;
import com.smartbiz.exception.DuplicateResourceException;
import com.smartbiz.exception.ResourceNotFoundException;
import com.smartbiz.mapper.EntityMapper;
import com.smartbiz.repository.*;
import com.smartbiz.service.AuditLogService;
import com.smartbiz.service.CustomerService;
import com.smartbiz.util.CodeGenerator;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository;
    private final EmployeeRepository employeeRepository;
    private final LeadActivityRepository leadActivityRepository;
    private final LeadRepository leadRepository;
    private final DealRepository dealRepository;
    private final AuditLogService auditLogService;
    private final EntityMapper mapper;

    public CustomerServiceImpl(
        CustomerRepository customerRepository,
        EmployeeRepository employeeRepository,
        LeadActivityRepository leadActivityRepository,
        LeadRepository leadRepository,
        DealRepository dealRepository,
        AuditLogService auditLogService,
        EntityMapper mapper
    ) {
        this.customerRepository = customerRepository;
        this.employeeRepository = employeeRepository;
        this.leadActivityRepository = leadActivityRepository;
        this.leadRepository = leadRepository;
        this.dealRepository = dealRepository;
        this.auditLogService = auditLogService;
        this.mapper = mapper;
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<CustomerDto> search(
        String search,
        CustomerType customerType,
        CustomerStatus status,
        Long accountManagerId,
        Pageable pageable
    ) {
        String q = (search == null || search.isBlank()) ? null : search.trim();
        Page<CustomerDto> page = customerRepository
            .searchCustomers(q, customerType, status, accountManagerId, pageable)
            .map(mapper::toCustomerDto);
        return PagedResponse.from(page);
    }

    @Override
    @Transactional(readOnly = true)
    public CustomerDto getById(Long id) {
        Customer customer = customerRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Customer not found."));
        return mapper.toCustomerDto(customer);
    }

    @Override
    @Transactional
    public CustomerDto create(CustomerRequest request) {
        String email = request.email().trim().toLowerCase();
        if (customerRepository.existsByEmailIgnoreCase(email)) {
            throw new DuplicateResourceException("A customer with this email already exists.");
        }

        String code = (request.customerCode() != null && !request.customerCode().isBlank())
            ? request.customerCode().trim().toUpperCase()
            : CodeGenerator.generate("CUST");
        if (customerRepository.existsByCustomerCodeIgnoreCase(code)) {
            throw new DuplicateResourceException("Customer code already exists.");
        }

        Customer customer = new Customer();
        customer.setCustomerCode(code);
        applyRequest(customer, request, email);
        customer = customerRepository.save(customer);

        auditLogService.logCurrent("CREATE", "CUSTOMER", customer.getId(), "Created customer " + customer.getCustomerName());
        return mapper.toCustomerDto(customer);
    }

    @Override
    @Transactional
    public CustomerDto update(Long id, CustomerRequest request) {
        Customer customer = customerRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Customer not found."));
        String email = request.email().trim().toLowerCase();
        customerRepository.findByEmailIgnoreCase(email).ifPresent(existing -> {
            if (!existing.getId().equals(id)) {
                throw new DuplicateResourceException("Another customer already uses this email.");
            }
        });
        applyRequest(customer, request, email);
        customer = customerRepository.save(customer);

        auditLogService.logCurrent("UPDATE", "CUSTOMER", customer.getId(), "Updated customer " + customer.getCustomerName());
        return mapper.toCustomerDto(customer);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Customer customer = customerRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Customer not found."));
        customerRepository.delete(customer);
        auditLogService.logCurrent("DELETE", "CUSTOMER", id, "Deleted customer " + customer.getCustomerName());
    }

    @Override
    @Transactional(readOnly = true)
    public List<LeadActivityDto> getInteractions(Long customerId) {
        if (!customerRepository.existsById(customerId)) {
            throw new ResourceNotFoundException("Customer not found.");
        }
        return leadActivityRepository.findByCustomerIdOrderByActivityDateDesc(customerId)
            .stream()
            .map(mapper::toLeadActivityDto)
            .toList();
    }

    @Override
    @Transactional
    public LeadActivityDto addInteraction(Long customerId, LeadActivityRequest request) {
        Customer customer = customerRepository.findById(customerId)
            .orElseThrow(() -> new ResourceNotFoundException("Customer not found."));
        LeadActivity activity = new LeadActivity();
        activity.setCustomer(customer);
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

        auditLogService.logCurrent("CREATE", "CUSTOMER_INTERACTION", activity.getId(), "Logged interaction for customer " + customer.getCustomerName());
        return mapper.toLeadActivityDto(activity);
    }

    @Override
    @Transactional(readOnly = true)
    public List<LeadDto> getLinkedLeads(Long customerId) {
        return leadRepository.findByConvertedCustomerId(customerId).stream().map(mapper::toLeadDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<DealDto> getLinkedDeals(Long customerId) {
        return dealRepository.findByCustomerIdOrderByCreatedAtDesc(customerId).stream().map(mapper::toDealDto).toList();
    }

    private void applyRequest(Customer customer, CustomerRequest request, String email) {
        customer.setCustomerName(request.customerName().trim());
        customer.setEmail(email);
        customer.setPhone(request.phone().trim());
        customer.setCompanyName(request.companyName());
        customer.setAddress(request.address());
        if (request.customerType() != null) {
            customer.setCustomerType(request.customerType());
        }
        if (request.status() != null) {
            customer.setStatus(request.status());
        }
        if (request.accountManagerId() != null) {
            Employee manager = employeeRepository.findById(request.accountManagerId())
                .orElseThrow(() -> new ResourceNotFoundException("Account manager employee not found."));
            customer.setAccountManager(manager);
        } else {
            customer.setAccountManager(null);
        }
    }
}
