package com.smartbiz.repository;

import com.smartbiz.entity.AuditLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {
    @Query("""
        SELECT a FROM AuditLog a
        WHERE (:moduleName IS NULL OR LOWER(a.moduleName) = LOWER(:moduleName))
          AND (:actionType IS NULL OR LOWER(a.actionType) = LOWER(:actionType))
          AND (:search IS NULL OR LOWER(a.actorEmail) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(a.description) LIKE LOWER(CONCAT('%', :search, '%')))
        ORDER BY a.createdAt DESC
        """)
    Page<AuditLog> searchAuditLogs(
        @Param("moduleName") String moduleName,
        @Param("actionType") String actionType,
        @Param("search") String search,
        Pageable pageable
    );
}
