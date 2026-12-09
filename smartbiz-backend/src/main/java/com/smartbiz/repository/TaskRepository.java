package com.smartbiz.repository;

import com.smartbiz.entity.Task;
import com.smartbiz.entity.enums.Priority;
import com.smartbiz.entity.enums.TaskStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface TaskRepository extends JpaRepository<Task, Long> {
    Optional<Task> findByTaskCodeIgnoreCase(String taskCode);
    boolean existsByTaskCodeIgnoreCase(String taskCode);
    long countByStatus(TaskStatus status);
    long countByStatusNot(TaskStatus status);
    long countByProjectId(Long projectId);
    long countByProjectIdAndStatus(Long projectId, TaskStatus status);
    long countByAssignedToId(Long employeeId);
    long countByAssignedToIdAndStatus(Long employeeId, TaskStatus status);
    List<Task> findByAssignedToIdOrderByDueDateAsc(Long employeeId);

    @Query("""
        SELECT t FROM Task t
        JOIN FETCH t.project p
        JOIN FETCH t.assignedTo a
        WHERE (:search IS NULL OR LOWER(t.title) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(t.taskCode) LIKE LOWER(CONCAT('%', :search, '%')))
          AND (:status IS NULL OR t.status = :status)
          AND (:priority IS NULL OR t.priority = :priority)
          AND (:projectId IS NULL OR p.id = :projectId)
          AND (:assignedToId IS NULL OR a.id = :assignedToId)
          AND (:overdueOnly = false OR (t.dueDate < :today AND t.status <> com.smartbiz.entity.enums.TaskStatus.COMPLETED))
        """)
    Page<Task> searchTasks(
        @Param("search") String search,
        @Param("status") TaskStatus status,
        @Param("priority") Priority priority,
        @Param("projectId") Long projectId,
        @Param("assignedToId") Long assignedToId,
        @Param("overdueOnly") boolean overdueOnly,
        @Param("today") LocalDate today,
        Pageable pageable
    );

    @Query("""
        SELECT t FROM Task t
        JOIN FETCH t.assignedTo a
        WHERE t.status <> com.smartbiz.entity.enums.TaskStatus.COMPLETED
          AND t.dueDate <= :cutoffDate
        ORDER BY t.dueDate ASC
        """)
    List<Task> findUpcomingOrOverdueTasks(@Param("cutoffDate") LocalDate cutoffDate);

    @Query("""
        SELECT a.id, a.fullName,
               COUNT(t.id),
               SUM(CASE WHEN t.status = com.smartbiz.entity.enums.TaskStatus.COMPLETED THEN 1 ELSE 0 END)
        FROM Task t
        JOIN t.assignedTo a
        GROUP BY a.id, a.fullName
        ORDER BY SUM(CASE WHEN t.status = com.smartbiz.entity.enums.TaskStatus.COMPLETED THEN 1 ELSE 0 END) DESC
        """)
    List<Object[]> summarizeEmployeeTaskPerformance();

    @Query("SELECT t.status, COUNT(t.id) FROM Task t GROUP BY t.status")
    List<Object[]> countTasksByStatus();
}
