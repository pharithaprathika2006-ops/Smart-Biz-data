package com.smartbiz.service.impl;

import com.smartbiz.dto.PagedResponse;
import com.smartbiz.dto.TaskDto;
import com.smartbiz.dto.TaskRequest;
import com.smartbiz.entity.Employee;
import com.smartbiz.entity.Project;
import com.smartbiz.entity.Task;
import com.smartbiz.entity.User;
import com.smartbiz.entity.enums.NotificationType;
import com.smartbiz.entity.enums.Priority;
import com.smartbiz.entity.enums.Role;
import com.smartbiz.entity.enums.TaskStatus;
import com.smartbiz.exception.DuplicateResourceException;
import com.smartbiz.exception.ResourceNotFoundException;
import com.smartbiz.exception.UnauthorizedException;
import com.smartbiz.mapper.EntityMapper;
import com.smartbiz.repository.EmployeeRepository;
import com.smartbiz.repository.ProjectRepository;
import com.smartbiz.repository.TaskRepository;
import com.smartbiz.repository.UserRepository;
import com.smartbiz.service.AuditLogService;
import com.smartbiz.service.NotificationService;
import com.smartbiz.service.TaskService;
import com.smartbiz.util.CodeGenerator;
import com.smartbiz.util.SecurityUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
public class TaskServiceImpl implements TaskService {

    private final TaskRepository taskRepository;
    private final ProjectRepository projectRepository;
    private final EmployeeRepository employeeRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;
    private final AuditLogService auditLogService;
    private final EntityMapper mapper;

    public TaskServiceImpl(
        TaskRepository taskRepository,
        ProjectRepository projectRepository,
        EmployeeRepository employeeRepository,
        UserRepository userRepository,
        NotificationService notificationService,
        AuditLogService auditLogService,
        EntityMapper mapper
    ) {
        this.taskRepository = taskRepository;
        this.projectRepository = projectRepository;
        this.employeeRepository = employeeRepository;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
        this.auditLogService = auditLogService;
        this.mapper = mapper;
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<TaskDto> search(
        String search,
        TaskStatus status,
        Priority priority,
        Long projectId,
        Long assignedToId,
        boolean overdueOnly,
        Pageable pageable
    ) {
        String q = (search == null || search.isBlank()) ? null : search.trim();
        Long scopedAssigneeId = assignedToId;
        if (SecurityUtils.hasRole(Role.EMPLOYEE)) {
            scopedAssigneeId = employeeRepository.findByUserId(SecurityUtils.getCurrentUser().getId())
                .map(Employee::getId)
                .orElse(-1L);
        }
        Page<TaskDto> page = taskRepository
            .searchTasks(q, status, priority, projectId, scopedAssigneeId, overdueOnly, LocalDate.now(), pageable)
            .map(mapper::toTaskDto);
        return PagedResponse.from(page);
    }

    @Override
    @Transactional(readOnly = true)
    public TaskDto getById(Long id) {
        Task task = taskRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Task not found."));
        return mapper.toTaskDto(task);
    }

    @Override
    @Transactional
    public TaskDto create(TaskRequest request) {
        String code = (request.taskCode() != null && !request.taskCode().isBlank())
            ? request.taskCode().trim().toUpperCase()
            : CodeGenerator.generate("TASK");
        if (taskRepository.existsByTaskCodeIgnoreCase(code)) {
            throw new DuplicateResourceException("Task code already exists.");
        }

        Task task = new Task();
        task.setTaskCode(code);
        User creator = userRepository.findById(SecurityUtils.getCurrentUser().getId()).orElse(null);
        task.setCreatedBy(creator);
        applyRequest(task, request);
        task = taskRepository.save(task);
        recalculateProjectCompletion(task.getProject());

        if (task.getAssignedTo().getUser() != null) {
            notificationService.createNotification(
                task.getAssignedTo().getUser(),
                "New Task Assigned: " + task.getTitle(),
                "Task " + task.getTaskCode() + " in project " + task.getProject().getName() + " is due on " + task.getDueDate() + ".",
                NotificationType.TASK_ASSIGNED,
                "TASK",
                task.getId()
            );
        }

        auditLogService.logCurrent("CREATE", "TASK", task.getId(), "Created task " + task.getTitle());
        return mapper.toTaskDto(task);
    }

    @Override
    @Transactional
    public TaskDto update(Long id, TaskRequest request) {
        Task task = taskRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Task not found."));

        if (SecurityUtils.hasRole(Role.EMPLOYEE)) {
            Long myEmpId = employeeRepository.findByUserId(SecurityUtils.getCurrentUser().getId())
                .map(Employee::getId)
                .orElse(-1L);
            if (!task.getAssignedTo().getId().equals(myEmpId)) {
                throw new UnauthorizedException("Employees can only update their own assigned tasks.");
            }
            if (request.status() != null) {
                task.setStatus(request.status());
                task.setCompletedAt(request.status() == TaskStatus.COMPLETED ? LocalDateTime.now() : null);
            }
        } else {
            Long previousAssigneeId = task.getAssignedTo().getId();
            applyRequest(task, request);
            if (!task.getAssignedTo().getId().equals(previousAssigneeId) && task.getAssignedTo().getUser() != null) {
                notificationService.createNotification(
                    task.getAssignedTo().getUser(),
                    "Task Reassigned: " + task.getTitle(),
                    "Task " + task.getTaskCode() + " has been assigned to you (Due: " + task.getDueDate() + ").",
                    NotificationType.TASK_ASSIGNED,
                    "TASK",
                    task.getId()
                );
            }
        }

        task = taskRepository.save(task);
        recalculateProjectCompletion(task.getProject());
        auditLogService.logCurrent("UPDATE", "TASK", task.getId(), "Updated task " + task.getTitle() + " (status: " + task.getStatus() + ")");
        return mapper.toTaskDto(task);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Task task = taskRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Task not found."));
        Project project = task.getProject();
        taskRepository.delete(task);
        taskRepository.flush();
        recalculateProjectCompletion(project);
        auditLogService.logCurrent("DELETE", "TASK", id, "Deleted task " + task.getTitle());
    }

    private void applyRequest(Task task, TaskRequest request) {
        Project project = projectRepository.findById(request.projectId())
            .orElseThrow(() -> new ResourceNotFoundException("Project not found."));
        Employee assignee = employeeRepository.findById(request.assignedToId())
            .orElseThrow(() -> new ResourceNotFoundException("Assigned employee not found."));

        task.setTitle(request.title().trim());
        task.setDescription(request.description());
        task.setProject(project);
        task.setAssignedTo(assignee);
        task.setDueDate(request.dueDate());
        if (request.priority() != null) {
            task.setPriority(request.priority());
        }
        TaskStatus nextStatus = request.status() != null ? request.status() : task.getStatus();
        task.setStatus(nextStatus);
        if (nextStatus == TaskStatus.COMPLETED) {
            if (task.getCompletedAt() == null) {
                task.setCompletedAt(LocalDateTime.now());
            }
        } else {
            task.setCompletedAt(null);
        }
    }

    private void recalculateProjectCompletion(Project project) {
        long total = taskRepository.countByProjectId(project.getId());
        if (total > 0) {
            long completed = taskRepository.countByProjectIdAndStatus(project.getId(), TaskStatus.COMPLETED);
            int pct = (int) Math.round((completed * 100.0) / total);
            project.setCompletionPercentage(pct);
            projectRepository.save(project);
        }
    }
}
