package com.smartbiz.repository;

import com.smartbiz.entity.Deal;
import com.smartbiz.entity.enums.DealStage;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface DealRepository extends JpaRepository<Deal, Long> {
    Optional<Deal> findByDealCodeIgnoreCase(String dealCode);
    boolean existsByDealCodeIgnoreCase(String dealCode);
    List<Deal> findByCustomerIdOrderByCreatedAtDesc(Long customerId);
    long countByStage(DealStage stage);

    @Query("""
        SELECT d FROM Deal d
        JOIN FETCH d.customer c
        JOIN FETCH d.salesRep sr
        WHERE (:search IS NULL OR LOWER(d.title) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(d.dealCode) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(c.customerName) LIKE LOWER(CONCAT('%', :search, '%')))
          AND (:stage IS NULL OR d.stage = :stage)
          AND (:salesRepId IS NULL OR sr.id = :salesRepId)
          AND (:customerId IS NULL OR c.id = :customerId)
        """)
    Page<Deal> searchDeals(
        @Param("search") String search,
        @Param("stage") DealStage stage,
        @Param("salesRepId") Long salesRepId,
        @Param("customerId") Long customerId,
        Pageable pageable
    );

    @Query("SELECT COALESCE(SUM(d.dealValue), 0) FROM Deal d WHERE d.stage = com.smartbiz.entity.enums.DealStage.WON")
    BigDecimal sumRecognizedRevenue();

    @Query("""
        SELECT COALESCE(SUM(d.dealValue), 0)
        FROM Deal d
        WHERE d.stage = com.smartbiz.entity.enums.DealStage.WON
          AND (:departmentId IS NULL OR d.salesRep.department.id = :departmentId)
          AND (:startDate IS NULL OR d.closedAt >= :startDate)
          AND (:endDate IS NULL OR d.closedAt <= :endDate)
        """)
    BigDecimal sumFilteredRecognizedRevenue(
        @Param("departmentId") Long departmentId,
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate
    );

    @Query("""
        SELECT d.stage, COUNT(d.id), COALESCE(SUM(d.dealValue), 0)
        FROM Deal d
        GROUP BY d.stage
        """)
    List<Object[]> summarizeDealsByStage();

    @Query("""
        SELECT YEAR(COALESCE(d.closedAt, d.updatedAt)),
               MONTH(COALESCE(d.closedAt, d.updatedAt)),
               COALESCE(SUM(d.dealValue), 0),
               COUNT(d.id)
        FROM Deal d
        WHERE d.stage = com.smartbiz.entity.enums.DealStage.WON
          AND (:departmentId IS NULL OR d.salesRep.department.id = :departmentId)
          AND (:startDate IS NULL OR COALESCE(d.closedAt, d.updatedAt) >= :startDate)
          AND (:endDate IS NULL OR COALESCE(d.closedAt, d.updatedAt) <= :endDate)
        GROUP BY YEAR(COALESCE(d.closedAt, d.updatedAt)), MONTH(COALESCE(d.closedAt, d.updatedAt))
        ORDER BY YEAR(COALESCE(d.closedAt, d.updatedAt)) ASC, MONTH(COALESCE(d.closedAt, d.updatedAt)) ASC
        """)
    List<Object[]> findMonthlyRecognizedRevenue(
        @Param("departmentId") Long departmentId,
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate
    );

    @Query("""
        SELECT sr.id, sr.fullName, COUNT(d.id), COALESCE(SUM(d.dealValue), 0)
        FROM Deal d
        JOIN d.salesRep sr
        WHERE d.stage = com.smartbiz.entity.enums.DealStage.WON
        GROUP BY sr.id, sr.fullName
        ORDER BY COALESCE(SUM(d.dealValue), 0) DESC
        """)
    List<Object[]> findTopSalesRepsByWonRevenue();
}
