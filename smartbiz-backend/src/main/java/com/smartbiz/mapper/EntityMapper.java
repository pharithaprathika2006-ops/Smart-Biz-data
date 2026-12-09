package com.smartbiz.mapper;

import com.smartbiz.dto.*;
import com.smartbiz.dto.auth.UserProfileResponse;
import com.smartbiz.entity.*;
import com.smartbiz.entity.enums.TaskStatus;
import org.springframework.stereotype.Component;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

@Component
public class EntityMapper {

    public UserProfileResponse toUserProfile(User user) {
        Employee emp = user.getEmployee();
        return new UserProfileResponse(
            user.getId(),
            user.getFullName(),
            user.getEmail(),
            user.getRole(),
            user.getIsActive(),
            emp != null ? emp.getId() : null,
            emp != null ? emp.getEmployeeCode() : null,
            user.getLastLoginAt(),
            user.getCreatedAt()
        );
    }

    public DepartmentDto toDepartmentDto(Department d) {
        return new DepartmentDto(d.getId(), d.getCode(), d.getName(), d.getDescription(), d.getCreatedAt());
    }

    public EmployeeDto toEmployeeDto(Employee e, long totalTasks, long completedTasks) {
        return new EmployeeDto(
            e.getId(),
            e.getEmployeeCode(),
            e.getUser() != null ? e.getUser().getId() : null,
            e.getUser() != null ? e.getUser().getRole() : null,
            e.getDepartment().getId(),
            e.getDepartment().getName(),
            e.getFullName(),
            e.getEmail(),
            e.getPhone(),
            e.getDesignation(),
            e.getJoiningDate(),
            e.getSalary(),
            e.getStatus(),
            totalTasks,
            completedTasks,
            e.getCreatedAt(),
            e.getUpdatedAt()
        );
    }

    public CustomerDto toCustomerDto(Customer c) {
        return new CustomerDto(
            c.getId(),
            c.getCustomerCode(),
            c.getCustomerName(),
            c.getEmail(),
            c.getPhone(),
            c.getCompanyName(),
            c.getAddress(),
            c.getCustomerType(),
            c.getStatus(),
            c.getAccountManager() != null ? c.getAccountManager().getId() : null,
            c.getAccountManager() != null ? c.getAccountManager().getFullName() : null,
            c.getCreatedAt(),
            c.getUpdatedAt()
        );
    }

    public LeadDto toLeadDto(Lead l) {
        return new LeadDto(
            l.getId(),
            l.getLeadName(),
            l.getEmail(),
            l.getPhone(),
            l.getCompanyName(),
            l.getSource(),
            l.getStatus(),
            l.getPriority(),
            l.getEstimatedBudget(),
            l.getEngagementScore(),
            l.getBudgetScore(),
            l.getInterestScore(),
            l.getTotalScore(),
            l.getFollowUpDate(),
            l.getAssignedTo() != null ? l.getAssignedTo().getId() : null,
            l.getAssignedTo() != null ? l.getAssignedTo().getFullName() : null,
            l.getConvertedCustomer() != null ? l.getConvertedCustomer().getId() : null,
            l.getConvertedCustomer() != null ? l.getConvertedCustomer().getCustomerName() : null,
            l.getNotes(),
            l.getCreatedAt(),
            l.getUpdatedAt()
        );
    }

    public LeadActivityDto toLeadActivityDto(LeadActivity a) {
        return new LeadActivityDto(
            a.getId(),
            a.getLead() != null ? a.getLead().getId() : null,
            a.getCustomer() != null ? a.getCustomer().getId() : null,
            a.getPerformedBy() != null ? a.getPerformedBy().getId() : null,
            a.getPerformedBy() != null ? a.getPerformedBy().getFullName() : null,
            a.getActivityType(),
            a.getSubject(),
            a.getDescription(),
            a.getActivityDate(),
            a.getCreatedAt()
        );
    }

    public DealDto toDealDto(Deal d) {
        return new DealDto(
            d.getId(),
            d.getDealCode(),
            d.getTitle(),
            d.getCustomer().getId(),
            d.getCustomer().getCustomerName(),
            d.getLead() != null ? d.getLead().getId() : null,
            d.getLead() != null ? d.getLead().getLeadName() : null,
            d.getSalesRep().getId(),
            d.getSalesRep().getFullName(),
            d.getStage(),
            d.getDealValue(),
            d.getExpectedCloseDate(),
            d.getClosedAt(),
            d.getNotes(),
            d.getCreatedAt(),
            d.getUpdatedAt()
        );
    }

    public ProjectMemberDto toProjectMemberDto(ProjectMember pm) {
        Employee e = pm.getEmployee();
        return new ProjectMemberDto(
            pm.getId(),
            e.getId(),
            e.getEmployeeCode(),
            e.getFullName(),
            e.getDesignation(),
            pm.getProjectRole(),
            pm.getAssignedAt()
        );
    }

    public ProjectDto toProjectDto(Project p, long totalTasks, long completedTasks, List<ProjectMemberDto> members) {
        return new ProjectDto(
            p.getId(),
            p.getProjectCode(),
            p.getName(),
            p.getDescription(),
            p.getCustomer() != null ? p.getCustomer().getId() : null,
            p.getCustomer() != null ? p.getCustomer().getCustomerName() : null,
            p.getManager().getId(),
            p.getManager().getFullName(),
            p.getStartDate(),
            p.getEndDate(),
            p.getBudget(),
            p.getCompletionPercentage(),
            p.getStatus(),
            totalTasks,
            completedTasks,
            members != null ? members : Collections.emptyList(),
            p.getCreatedAt(),
            p.getUpdatedAt()
        );
    }

    public TaskDto toTaskDto(Task t) {
        boolean overdue = t.getStatus() != TaskStatus.COMPLETED
            && t.getDueDate() != null
            && t.getDueDate().isBefore(LocalDate.now());
        return new TaskDto(
            t.getId(),
            t.getTaskCode(),
            t.getTitle(),
            t.getDescription(),
            t.getProject().getId(),
            t.getProject().getName(),
            t.getAssignedTo().getId(),
            t.getAssignedTo().getFullName(),
            t.getCreatedBy() != null ? t.getCreatedBy().getId() : null,
            t.getStatus(),
            t.getPriority(),
            t.getDueDate(),
            overdue,
            t.getCompletedAt(),
            t.getCreatedAt(),
            t.getUpdatedAt()
        );
    }

    public NotificationDto toNotificationDto(Notification n) {
        return new NotificationDto(
            n.getId(),
            n.getRecipientUser().getId(),
            n.getTitle(),
            n.getMessage(),
            n.getType(),
            n.getReferenceModule(),
            n.getReferenceId(),
            n.getIsRead(),
            n.getReadAt(),
            n.getCreatedAt()
        );
    }

    public AuditLogDto toAuditLogDto(AuditLog a) {
        return new AuditLogDto(
            a.getId(),
            a.getActorUser() != null ? a.getActorUser().getId() : null,
            a.getActorEmail(),
            a.getActionType(),
            a.getModuleName(),
            a.getRecordId(),
            a.getDescription(),
            a.getCreatedAt()
        );
    }
}
