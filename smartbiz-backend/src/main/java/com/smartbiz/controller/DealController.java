package com.smartbiz.controller;

import com.smartbiz.dto.DealDto;
import com.smartbiz.dto.DealRequest;
import com.smartbiz.dto.PagedResponse;
import com.smartbiz.entity.enums.DealStage;
import com.smartbiz.service.DealService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/deals")
public class DealController {

    private final DealService dealService;

    public DealController(DealService dealService) {
        this.dealService = dealService;
    }

    @GetMapping
    public ResponseEntity<PagedResponse<DealDto>> search(
        @RequestParam(required = false) String search,
        @RequestParam(required = false) DealStage stage,
        @RequestParam(required = false) Long salesRepId,
        @RequestParam(required = false) Long customerId,
        @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        return ResponseEntity.ok(dealService.search(search, stage, salesRepId, customerId, pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<DealDto> getById(@PathVariable Long id) {
        return ResponseEntity.ok(dealService.getById(id));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<DealDto> create(@Valid @RequestBody DealRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(dealService.create(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<DealDto> update(@PathVariable Long id, @Valid @RequestBody DealRequest request) {
        return ResponseEntity.ok(dealService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        dealService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
