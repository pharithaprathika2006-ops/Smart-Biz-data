package com.smartbiz.repository;

import com.smartbiz.entity.Customer;
import com.smartbiz.entity.enums.CustomerStatus;
import com.smartbiz.entity.enums.CustomerType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface CustomerRepository extends JpaRepository<Customer, Long> {
    Optional<Customer> findByEmailIgnoreCase(String email);
    Optional<Customer> findByCustomerCodeIgnoreCase(String customerCode);
    boolean existsByEmailIgnoreCase(String email);
    boolean existsByCustomerCodeIgnoreCase(String customerCode);
    long countByStatus(CustomerStatus status);

    @Query("""
        SELECT c FROM Customer c
        LEFT JOIN FETCH c.accountManager am
        WHERE (:search IS NULL OR LOWER(c.customerName) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(c.email) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(c.companyName) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(c.customerCode) LIKE LOWER(CONCAT('%', :search, '%')))
          AND (:customerType IS NULL OR c.customerType = :customerType)
          AND (:status IS NULL OR c.status = :status)
          AND (:accountManagerId IS NULL OR am.id = :accountManagerId)
        """)
    Page<Customer> searchCustomers(
        @Param("search") String search,
        @Param("customerType") CustomerType customerType,
        @Param("status") CustomerStatus status,
        @Param("accountManagerId") Long accountManagerId,
        Pageable pageable
    );

    @Query("""
        SELECT YEAR(c.createdAt), MONTH(c.createdAt), COUNT(c.id)
        FROM Customer c
        GROUP BY YEAR(c.createdAt), MONTH(c.createdAt)
        ORDER BY YEAR(c.createdAt) ASC, MONTH(c.createdAt) ASC
        """)
    List<Object[]> findMonthlyCustomerGrowth();
}
