package com.smartbiz.service;

import com.smartbiz.dto.AuditLogDto;
import com.smartbiz.dto.PagedResponse;
import org.springframework.data.domain.Pageable;

public interface AuditLogService {
    void log(Long actorUserId, String actorEmail, String actionType, String moduleName, Long recordId, String description);
    void logCurrent(String actionType, String moduleName, Long recordId, String description);
    PagedResponse<AuditLogDto> getAuditLogs(String moduleName, String actionType, String search, Pageable pageable);
}
