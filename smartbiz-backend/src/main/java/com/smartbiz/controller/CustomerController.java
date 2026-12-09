package com.smartbiz.controller;

import com.smartbiz.dto.*;
import com.smartbiz.entity.enums.CustomerStatus;
import com.smartbiz.entity.enums.CustomerType;
import com.smartbiz.service.CustomerService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @GetMapping
    public ResponseEntity<PagedResponse<CustomerDto>> search(
        @RequestParam(required = false) String search,
        @RequestParam(required = false) CustomerType customerType,
        @RequestParam(required = false) CustomerStatus status,
        @RequestParam(required = false) Long accountManagerId,
        @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        return ResponseEntity.ok(customerService.search(search, customerType, status, accountManagerId, pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<CustomerDto> getById(@PathVariable Long id) {
        return ResponseEntity.ok(customerService.getById(id));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<CustomerDto> create(@Valid @RequestBody CustomerRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(customerService.create(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<CustomerDto> update(@PathVariable Long id, @Valid @RequestBody CustomerRequest request) {
        return ResponseEntity.ok(customerService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        customerService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/interactions")
    public ResponseEntity<List<LeadActivityDto>> getInteractions(@PathVariable Long id) {
        return ResponseEntity.ok(customerService.getInteractions(id));
    }

    @PostMapping("/{id}/interactions")
    public ResponseEntity<LeadActivityDto> addInteraction(
        @PathVariable Long id,
        @Valid @RequestBody LeadActivityRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(customerService.addInteraction(id, request));
    }

    @GetMapping("/{id}/leads")
    public ResponseEntity<List<LeadDto>> getLinkedLeads(@PathVariable Long id) {
        return ResponseEntity.ok(customerService.getLinkedLeads(id));
    }

    @GetMapping("/{id}/deals")
    public ResponseEntity<List<DealDto>> getLinkedDeals(@PathVariable Long id) {
        return ResponseEntity.ok(customerService.getLinkedDeals(id));
    }
}
