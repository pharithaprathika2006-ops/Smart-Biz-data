package com.smartbiz.repository;

import com.smartbiz.entity.Lead;
import com.smartbiz.entity.enums.LeadStatus;
import com.smartbiz.entity.enums.Priority;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface LeadRepository extends JpaRepository<Lead, Long> {
    Optional<Lead> findByEmailIgnoreCase(String email);
    long countByStatus(LeadStatus status);
    List<Lead> findByConvertedCustomerId(Long customerId);

    @Query("""
        SELECT l FROM Lead l
        LEFT JOIN FETCH l.assignedTo a
        WHERE (:search IS NULL OR LOWER(l.leadName) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(l.email) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(l.companyName) LIKE LOWER(CONCAT('%', :search, '%')))
          AND (:status IS NULL OR l.status = :status)
          AND (:priority IS NULL OR l.priority = :priority)
          AND (:assignedToId IS NULL OR a.id = :assignedToId)
        """)
    Page<Lead> searchLeads(
        @Param("search") String search,
        @Param("status") LeadStatus status,
        @Param("priority") Priority priority,
        @Param("assignedToId") Long assignedToId,
        Pageable pageable
    );

    @Query("SELECT l.status, COUNT(l.id) FROM Lead l GROUP BY l.status")
    List<Object[]> countLeadsByStatus();
}
