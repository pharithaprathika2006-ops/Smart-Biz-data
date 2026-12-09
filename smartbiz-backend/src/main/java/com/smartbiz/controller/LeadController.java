package com.smartbiz.controller;

import com.smartbiz.dto.*;
import com.smartbiz.entity.enums.LeadStatus;
import com.smartbiz.entity.enums.Priority;
import com.smartbiz.service.LeadService;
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
@RequestMapping("/api/leads")
public class LeadController {

    private final LeadService leadService;

    public LeadController(LeadService leadService) {
        this.leadService = leadService;
    }

    @GetMapping
    public ResponseEntity<PagedResponse<LeadDto>> search(
        @RequestParam(required = false) String search,
        @RequestParam(required = false) LeadStatus status,
        @RequestParam(required = false) Priority priority,
        @RequestParam(required = false) Long assignedToId,
        @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        return ResponseEntity.ok(leadService.search(search, status, priority, assignedToId, pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<LeadDto> getById(@PathVariable Long id) {
        return ResponseEntity.ok(leadService.getById(id));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<LeadDto> create(@Valid @RequestBody LeadRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(leadService.create(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<LeadDto> update(@PathVariable Long id, @Valid @RequestBody LeadRequest request) {
        return ResponseEntity.ok(leadService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        leadService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}/assign")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<LeadDto> assign(@PathVariable Long id, @Valid @RequestBody LeadAssignRequest request) {
        return ResponseEntity.ok(leadService.assignLead(id, request.employeeId()));
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<LeadDto> updateStatus(@PathVariable Long id, @Valid @RequestBody LeadStatusRequest request) {
        return ResponseEntity.ok(leadService.updateStatus(id, request.status()));
    }

    @PostMapping("/{id}/convert")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<CustomerDto> convert(
        @PathVariable Long id,
        @Valid @RequestBody(required = false) LeadConvertRequest request
    ) {
        return ResponseEntity.ok(leadService.convertLead(id, request));
    }

    @GetMapping("/{id}/activities")
    public ResponseEntity<List<LeadActivityDto>> getActivities(@PathVariable Long id) {
        return ResponseEntity.ok(leadService.getActivities(id));
    }

    @PostMapping("/{id}/activities")
    public ResponseEntity<LeadActivityDto> addActivity(
        @PathVariable Long id,
        @Valid @RequestBody LeadActivityRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(leadService.addActivity(id, request));
    }
}
