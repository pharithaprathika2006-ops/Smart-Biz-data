package com.smartbiz.service.impl;

import com.smartbiz.dto.AuditLogDto;
import com.smartbiz.dto.PagedResponse;
import com.smartbiz.entity.AuditLog;
import com.smartbiz.entity.User;
import com.smartbiz.mapper.EntityMapper;
import com.smartbiz.repository.AuditLogRepository;
import com.smartbiz.repository.UserRepository;
import com.smartbiz.security.CustomUserDetails;
import com.smartbiz.service.AuditLogService;
import com.smartbiz.util.SecurityUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuditLogServiceImpl implements AuditLogService {

    private final AuditLogRepository auditLogRepository;
    private final UserRepository userRepository;
    private final EntityMapper mapper;

    public AuditLogServiceImpl(AuditLogRepository auditLogRepository, UserRepository userRepository, EntityMapper mapper) {
        this.auditLogRepository = auditLogRepository;
        this.userRepository = userRepository;
        this.mapper = mapper;
    }

    @Override
    @Transactional
    public void log(Long actorUserId, String actorEmail, String actionType, String moduleName, Long recordId, String description) {
        AuditLog entry = new AuditLog();
        if (actorUserId != null) {
            User actor = userRepository.findById(actorUserId).orElse(null);
            entry.setActorUser(actor);
        }
        entry.setActorEmail(actorEmail != null ? actorEmail : "system@smartbiz.local");
        entry.setActionType(actionType);
        entry.setModuleName(moduleName);
        entry.setRecordId(recordId);
        entry.setDescription(description);
        auditLogRepository.save(entry);
    }

    @Override
    @Transactional
    public void logCurrent(String actionType, String moduleName, Long recordId, String description) {
        CustomUserDetails current = SecurityUtils.getCurrentUser();
        log(current.getId(), current.getEmail(), actionType, moduleName, recordId, description);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<AuditLogDto> getAuditLogs(String moduleName, String actionType, String search, Pageable pageable) {
        String mod = (moduleName == null || moduleName.isBlank()) ? null : moduleName.trim();
        String act = (actionType == null || actionType.isBlank()) ? null : actionType.trim();
        String q = (search == null || search.isBlank()) ? null : search.trim();
        Page<AuditLogDto> page = auditLogRepository.searchAuditLogs(mod, act, q, pageable).map(mapper::toAuditLogDto);
        return PagedResponse.from(page);
    }
}
