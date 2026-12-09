package com.smartbiz.controller;

import com.smartbiz.dto.AuditLogDto;
import com.smartbiz.dto.PagedResponse;
import com.smartbiz.service.AuditLogService;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/audit-logs")
@PreAuthorize("hasRole('ADMIN')")
public class AuditLogController {

    private final AuditLogService auditLogService;

    public AuditLogController(AuditLogService auditLogService) {
        this.auditLogService = auditLogService;
    }

    @GetMapping
    public ResponseEntity<PagedResponse<AuditLogDto>> getAuditLogs(
        @RequestParam(required = false) String moduleName,
        @RequestParam(required = false) String actionType,
        @RequestParam(required = false) String search,
        @PageableDefault(size = 20) Pageable pageable
    ) {
        return ResponseEntity.ok(auditLogService.getAuditLogs(moduleName, actionType, search, pageable));
    }
}
