package com.smartbiz.service.impl;

import com.smartbiz.dto.*;
import com.smartbiz.entity.*;
import com.smartbiz.entity.enums.NotificationType;
import com.smartbiz.entity.enums.ProjectStatus;
import com.smartbiz.entity.enums.Role;
import com.smartbiz.entity.enums.TaskStatus;
import com.smartbiz.exception.BadRequestException;
import com.smartbiz.exception.DuplicateResourceException;
import com.smartbiz.exception.ResourceNotFoundException;
import com.smartbiz.mapper.EntityMapper;
import com.smartbiz.repository.*;
import com.smartbiz.service.AuditLogService;
import com.smartbiz.service.NotificationService;
import com.smartbiz.service.ProjectService;
import com.smartbiz.util.CodeGenerator;
import com.smartbiz.util.SecurityUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final ProjectMemberRepository projectMemberRepository;
    private final EmployeeRepository employeeRepository;
    private final CustomerRepository customerRepository;
    private final TaskRepository taskRepository;
    private final NotificationService notificationService;
    private final AuditLogService auditLogService;
    private final EntityMapper mapper;

    public ProjectServiceImpl(
        ProjectRepository projectRepository,
        ProjectMemberRepository projectMemberRepository,
        EmployeeRepository employeeRepository,
        CustomerRepository customerRepository,
        TaskRepository taskRepository,
        NotificationService notificationService,
        AuditLogService auditLogService,
        EntityMapper mapper
    ) {
        this.projectRepository = projectRepository;
        this.projectMemberRepository = projectMemberRepository;
        this.employeeRepository = employeeRepository;
        this.customerRepository = customerRepository;
        this.taskRepository = taskRepository;
        this.notificationService = notificationService;
        this.auditLogService = auditLogService;
        this.mapper = mapper;
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<ProjectDto> search(String search, ProjectStatus status, Long managerId, Pageable pageable) {
        String q = (search == null || search.isBlank()) ? null : search.trim();
        Long scopedMemberEmployeeId = null;
        if (SecurityUtils.hasRole(Role.EMPLOYEE)) {
            scopedMemberEmployeeId = employeeRepository.findByUserId(SecurityUtils.getCurrentUser().getId())
                .map(Employee::getId)
                .orElse(-1L);
        }
        Page<ProjectDto> page = projectRepository
            .searchProjects(q, status, managerId, scopedMemberEmployeeId, pageable)
            .map(this::toProjectDtoWithDetails);
        return PagedResponse.from(page);
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectDto getById(Long id) {
        Project project = projectRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Project not found."));
        return toProjectDtoWithDetails(project);
    }

    @Override
    @Transactional
    public ProjectDto create(ProjectRequest request) {
        validateDates(request);
        String code = (request.projectCode() != null && !request.projectCode().isBlank())
            ? request.projectCode().trim().toUpperCase()
            : CodeGenerator.generate("PROJ");
        if (projectRepository.existsByProjectCodeIgnoreCase(code)) {
            throw new DuplicateResourceException("Project code already exists.");
        }

        Project project = new Project();
        project.setProjectCode(code);
        applyRequest(project, request);
        project = projectRepository.save(project);

        if (request.memberEmployeeIds() != null) {
            syncMembers(project, request.memberEmployeeIds());
        }

        notifyProjectStakeholders(project, "New Project Created: " + project.getName(),
            "You are assigned to project " + project.getName() + " (" + project.getProjectCode() + ").");
        auditLogService.logCurrent("CREATE", "PROJECT", project.getId(), "Created project " + project.getName());
        return toProjectDtoWithDetails(project);
    }

    @Override
    @Transactional
    public ProjectDto update(Long id, ProjectRequest request) {
        validateDates(request);
        Project project = projectRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Project not found."));
        applyRequest(project, request);
        project = projectRepository.save(project);

        if (request.memberEmployeeIds() != null) {
            syncMembers(project, request.memberEmployeeIds());
        }

        notifyProjectStakeholders(project, "Project Updated: " + project.getName(),
            "Project " + project.getName() + " status is now " + project.getStatus() + " (" + project.getCompletionPercentage() + "%).");
        auditLogService.logCurrent("UPDATE", "PROJECT", project.getId(), "Updated project " + project.getName());
        return toProjectDtoWithDetails(project);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Project project = projectRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Project not found."));
        projectRepository.delete(project);
        auditLogService.logCurrent("DELETE", "PROJECT", id, "Deleted project " + project.getName());
    }

    @Override
    @Transactional
    public ProjectDto assignMember(Long projectId, ProjectMemberAssignRequest request) {
        Project project = projectRepository.findById(projectId)
            .orElseThrow(() -> new ResourceNotFoundException("Project not found."));
        Employee emp = employeeRepository.findById(request.employeeId())
            .orElseThrow(() -> new ResourceNotFoundException("Employee not found."));

        if (projectMemberRepository.findByProjectIdAndEmployeeId(projectId, emp.getId()).isEmpty()) {
            ProjectMember pm = new ProjectMember();
            pm.setProject(project);
            pm.setEmployee(emp);
            pm.setProjectRole(request.projectRole() != null && !request.projectRole().isBlank() ? request.projectRole().trim() : "MEMBER");
            projectMemberRepository.save(pm);

            if (emp.getUser() != null) {
                notificationService.createNotification(
                    emp.getUser(),
                    "Added to Project: " + project.getName(),
                    "You have been assigned to project " + project.getName() + ".",
                    NotificationType.PROJECT_UPDATED,
                    "PROJECT",
                    project.getId()
                );
            }
        }
        auditLogService.logCurrent("ASSIGN", "PROJECT", projectId, "Assigned " + emp.getFullName() + " to project " + project.getName());
        return toProjectDtoWithDetails(project);
    }

    @Override
    @Transactional
    public ProjectDto removeMember(Long projectId, Long employeeId) {
        Project project = projectRepository.findById(projectId)
            .orElseThrow(() -> new ResourceNotFoundException("Project not found."));
        projectMemberRepository.deleteByProjectIdAndEmployeeId(projectId, employeeId);
        auditLogService.logCurrent("UNASSIGN", "PROJECT", projectId, "Removed employee #" + employeeId + " from project " + project.getName());
        return toProjectDtoWithDetails(project);
    }

    private void validateDates(ProjectRequest request) {
        if (request.endDate() != null && request.endDate().isBefore(request.startDate())) {
            throw new BadRequestException("Project end date cannot be earlier than start date.");
        }
    }

    private void applyRequest(Project project, ProjectRequest request) {
        Employee manager = employeeRepository.findById(request.managerId())
            .orElseThrow(() -> new ResourceNotFoundException("Project manager employee not found."));

        project.setName(request.name().trim());
        project.setDescription(request.description());
        project.setManager(manager);
        project.setStartDate(request.startDate());
        project.setEndDate(request.endDate());
        project.setBudget(request.budget());

        if (request.customerId() != null) {
            Customer customer = customerRepository.findById(request.customerId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found."));
            project.setCustomer(customer);
        } else {
            project.setCustomer(null);
        }

        if (request.completionPercentage() != null) {
            project.setCompletionPercentage(request.completionPercentage());
        }
        if (request.status() != null) {
            project.setStatus(request.status());
            if (request.status() == ProjectStatus.COMPLETED && request.completionPercentage() == null) {
                project.setCompletionPercentage(100);
            }
        }
    }

    private void syncMembers(Project project, List<Long> memberIds) {
        List<ProjectMember> existing = projectMemberRepository.findByProjectId(project.getId());
        for (ProjectMember pm : existing) {
            if (!memberIds.contains(pm.getEmployee().getId())) {
                projectMemberRepository.delete(pm);
            }
        }
        for (Long empId : memberIds) {
            if (projectMemberRepository.findByProjectIdAndEmployeeId(project.getId(), empId).isEmpty()) {
                Employee emp = employeeRepository.findById(empId)
                    .orElseThrow(() -> new ResourceNotFoundException("Team member employee not found: " + empId));
                ProjectMember pm = new ProjectMember();
                pm.setProject(project);
                pm.setEmployee(emp);
                pm.setProjectRole("MEMBER");
                projectMemberRepository.save(pm);
            }
        }
    }

    private void notifyProjectStakeholders(Project project, String title, String message) {
        if (project.getManager().getUser() != null) {
            notificationService.createNotification(
                project.getManager().getUser(), title, message, NotificationType.PROJECT_UPDATED, "PROJECT", project.getId()
            );
        }
        for (ProjectMember pm : projectMemberRepository.findByProjectId(project.getId())) {
            if (pm.getEmployee().getUser() != null) {
                notificationService.createNotification(
                    pm.getEmployee().getUser(), title, message, NotificationType.PROJECT_UPDATED, "PROJECT", project.getId()
                );
            }
        }
    }

    private ProjectDto toProjectDtoWithDetails(Project p) {
        long totalTasks = taskRepository.countByProjectId(p.getId());
        long completedTasks = taskRepository.countByProjectIdAndStatus(p.getId(), TaskStatus.COMPLETED);
        List<ProjectMemberDto> members = projectMemberRepository.findByProjectId(p.getId())
            .stream()
            .map(mapper::toProjectMemberDto)
            .toList();
        return mapper.toProjectDto(p, totalTasks, completedTasks, members);
    }
}
