package com.smartbiz.repository;

import com.smartbiz.entity.Project;
import com.smartbiz.entity.enums.ProjectStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface ProjectRepository extends JpaRepository<Project, Long> {
    Optional<Project> findByProjectCodeIgnoreCase(String projectCode);
    boolean existsByProjectCodeIgnoreCase(String projectCode);
    long countByStatus(ProjectStatus status);

    @Query("""
        SELECT DISTINCT p FROM Project p
        JOIN FETCH p.manager m
        LEFT JOIN p.members pm
        WHERE (:search IS NULL OR LOWER(p.name) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(p.projectCode) LIKE LOWER(CONCAT('%', :search, '%')))
          AND (:status IS NULL OR p.status = :status)
          AND (:managerId IS NULL OR m.id = :managerId)
          AND (:memberEmployeeId IS NULL OR pm.employee.id = :memberEmployeeId OR m.id = :memberEmployeeId)
        """)
    Page<Project> searchProjects(
        @Param("search") String search,
        @Param("status") ProjectStatus status,
        @Param("managerId") Long managerId,
        @Param("memberEmployeeId") Long memberEmployeeId,
        Pageable pageable
    );

    @Query("SELECT p.status, COUNT(p.id) FROM Project p GROUP BY p.status")
    List<Object[]> countProjectsByStatus();
}
