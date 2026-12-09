package com.smartbiz.service.impl;

import com.smartbiz.dto.EmployeeDto;
import com.smartbiz.dto.EmployeeRequest;
import com.smartbiz.dto.PagedResponse;
import com.smartbiz.dto.TaskDto;
import com.smartbiz.entity.Department;
import com.smartbiz.entity.Employee;
import com.smartbiz.entity.User;
import com.smartbiz.entity.enums.EmployeeStatus;
import com.smartbiz.entity.enums.Role;
import com.smartbiz.entity.enums.TaskStatus;
import com.smartbiz.exception.BadRequestException;
import com.smartbiz.exception.DuplicateResourceException;
import com.smartbiz.exception.ResourceNotFoundException;
import com.smartbiz.mapper.EntityMapper;
import com.smartbiz.repository.DepartmentRepository;
import com.smartbiz.repository.EmployeeRepository;
import com.smartbiz.repository.TaskRepository;
import com.smartbiz.repository.UserRepository;
import com.smartbiz.service.AuditLogService;
import com.smartbiz.service.EmployeeService;
import com.smartbiz.util.CodeGenerator;
import com.smartbiz.util.SecurityUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;
    private final UserRepository userRepository;
    private final TaskRepository taskRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuditLogService auditLogService;
    private final EntityMapper mapper;

    public EmployeeServiceImpl(
        EmployeeRepository employeeRepository,
        DepartmentRepository departmentRepository,
        UserRepository userRepository,
        TaskRepository taskRepository,
        PasswordEncoder passwordEncoder,
        AuditLogService auditLogService,
        EntityMapper mapper
    ) {
        this.employeeRepository = employeeRepository;
        this.departmentRepository = departmentRepository;
        this.userRepository = userRepository;
        this.taskRepository = taskRepository;
        this.passwordEncoder = passwordEncoder;
        this.auditLogService = auditLogService;
        this.mapper = mapper;
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<EmployeeDto> search(
        String search,
        Long departmentId,
        String designation,
        EmployeeStatus status,
        Pageable pageable
    ) {
        String q = (search == null || search.isBlank()) ? null : search.trim();
        String desig = (designation == null || designation.isBlank()) ? null : designation.trim();
        Page<EmployeeDto> page = employeeRepository
            .searchEmployees(q, departmentId, desig, status, pageable)
            .map(this::toDtoWithTaskMetrics);
        return PagedResponse.from(page);
    }

    @Override
    @Transactional(readOnly = true)
    public EmployeeDto getById(Long id) {
        Employee emp = employeeRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Employee not found."));
        return toDtoWithTaskMetrics(emp);
    }

    @Override
    @Transactional
    public EmployeeDto create(EmployeeRequest request) {
        String email = request.email().trim().toLowerCase();
        if (employeeRepository.existsByEmailIgnoreCase(email)) {
            throw new DuplicateResourceException("An employee with this email already exists.");
        }

        String code = (request.employeeCode() != null && !request.employeeCode().isBlank())
            ? request.employeeCode().trim().toUpperCase()
            : CodeGenerator.generate("EMP");
        if (employeeRepository.existsByEmployeeCodeIgnoreCase(code)) {
            throw new DuplicateResourceException("Employee code already exists.");
        }

        Department dept = departmentRepository.findById(request.departmentId())
            .orElseThrow(() -> new ResourceNotFoundException("Department not found."));

        Employee emp = new Employee();
        emp.setEmployeeCode(code);
        emp.setDepartment(dept);
        emp.setFullName(request.fullName().trim());
        emp.setEmail(email);
        emp.setPhone(request.phone().trim());
        emp.setDesignation(request.designation().trim());
        emp.setJoiningDate(request.joiningDate());
        emp.setSalary(request.salary());
        emp.setStatus(request.status() != null ? request.status() : EmployeeStatus.ACTIVE);

        if (Boolean.TRUE.equals(request.createLoginAccount())) {
            if (userRepository.existsByEmailIgnoreCase(email)) {
                throw new DuplicateResourceException("A user account with this email already exists.");
            }
            if (request.initialPassword() == null || request.initialPassword().length() < 8) {
                throw new BadRequestException("Initial password must be at least 8 characters when creating login account.");
            }
            Role requestedRole = request.userRole() != null ? request.userRole() : Role.EMPLOYEE;
            if (requestedRole != Role.EMPLOYEE && !SecurityUtils.hasRole(Role.ADMIN)) {
                throw new BadRequestException("Only administrators can assign MANAGER or ADMIN roles.");
            }
            User user = new User();
            user.setFullName(emp.getFullName());
            user.setEmail(email);
            user.setPasswordHash(passwordEncoder.encode(request.initialPassword()));
            user.setRole(requestedRole);
            user.setIsActive(emp.getStatus() == EmployeeStatus.ACTIVE);
            user = userRepository.save(user);
            emp.setUser(user);
        } else {
            userRepository.findByEmailIgnoreCase(email).ifPresent(emp::setUser);
        }

        emp = employeeRepository.save(emp);
        auditLogService.logCurrent("CREATE", "EMPLOYEE", emp.getId(), "Created employee " + emp.getFullName() + " (" + emp.getEmployeeCode() + ")");
        return toDtoWithTaskMetrics(emp);
    }

    @Override
    @Transactional
    public EmployeeDto update(Long id, EmployeeRequest request) {
        Employee emp = employeeRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Employee not found."));

        String email = request.email().trim().toLowerCase();
        employeeRepository.findByEmailIgnoreCase(email).ifPresent(existing -> {
            if (!existing.getId().equals(id)) {
                throw new DuplicateResourceException("Another employee already uses this email.");
            }
        });

        Department dept = departmentRepository.findById(request.departmentId())
            .orElseThrow(() -> new ResourceNotFoundException("Department not found."));

        emp.setDepartment(dept);
        emp.setFullName(request.fullName().trim());
        emp.setEmail(email);
        emp.setPhone(request.phone().trim());
        emp.setDesignation(request.designation().trim());
        emp.setJoiningDate(request.joiningDate());
        emp.setSalary(request.salary());
        if (request.status() != null) {
            emp.setStatus(request.status());
        }

        if (emp.getUser() != null && request.userRole() != null && SecurityUtils.hasRole(Role.ADMIN)) {
            emp.getUser().setRole(request.userRole());
            emp.getUser().setIsActive(emp.getStatus() == EmployeeStatus.ACTIVE);
            userRepository.save(emp.getUser());
        }

        emp = employeeRepository.save(emp);
        auditLogService.logCurrent("UPDATE", "EMPLOYEE", emp.getId(), "Updated employee " + emp.getFullName());
        return toDtoWithTaskMetrics(emp);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Employee emp = employeeRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Employee not found."));
        employeeRepository.delete(emp);
        auditLogService.logCurrent("DELETE", "EMPLOYEE", id, "Deleted employee " + emp.getFullName());
    }

    @Override
    @Transactional(readOnly = true)
    public List<String> getDesignations() {
        return employeeRepository.findDistinctDesignations();
    }

    @Override
    @Transactional(readOnly = true)
    public List<TaskDto> getEmployeeTasks(Long employeeId) {
        if (!employeeRepository.existsById(employeeId)) {
            throw new ResourceNotFoundException("Employee not found.");
        }
        return taskRepository.findByAssignedToIdOrderByDueDateAsc(employeeId)
            .stream()
            .map(mapper::toTaskDto)
            .toList();
    }

    private EmployeeDto toDtoWithTaskMetrics(Employee emp) {
        long total = taskRepository.countByAssignedToId(emp.getId());
        long completed = taskRepository.countByAssignedToIdAndStatus(emp.getId(), TaskStatus.COMPLETED);
        return mapper.toEmployeeDto(emp, total, completed);
    }
}
