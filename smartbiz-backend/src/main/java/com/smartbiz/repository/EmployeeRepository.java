package com.smartbiz.repository;

import com.smartbiz.entity.Employee;
import com.smartbiz.entity.enums.EmployeeStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    Optional<Employee> findByEmailIgnoreCase(String email);
    Optional<Employee> findByEmployeeCodeIgnoreCase(String employeeCode);
    Optional<Employee> findByUserId(Long userId);
    boolean existsByEmailIgnoreCase(String email);
    boolean existsByEmployeeCodeIgnoreCase(String employeeCode);
    long countByStatus(EmployeeStatus status);

    @Query("""
        SELECT e FROM Employee e
        JOIN FETCH e.department d
        WHERE (:search IS NULL OR LOWER(e.fullName) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(e.email) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(e.employeeCode) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(e.designation) LIKE LOWER(CONCAT('%', :search, '%')))
          AND (:departmentId IS NULL OR d.id = :departmentId)
          AND (:designation IS NULL OR LOWER(e.designation) = LOWER(:designation))
          AND (:status IS NULL OR e.status = :status)
        """)
    Page<Employee> searchEmployees(
        @Param("search") String search,
        @Param("departmentId") Long departmentId,
        @Param("designation") String designation,
        @Param("status") EmployeeStatus status,
        Pageable pageable
    );

    @Query("""
        SELECT DISTINCT e.designation FROM Employee e ORDER BY e.designation ASC
        """)
    List<String> findDistinctDesignations();

    @Query("""
        SELECT d.name, COUNT(e.id)
        FROM Employee e
        JOIN e.department d
        GROUP BY d.name
        ORDER BY COUNT(e.id) DESC
        """)
    List<Object[]> countEmployeesByDepartment();
}
