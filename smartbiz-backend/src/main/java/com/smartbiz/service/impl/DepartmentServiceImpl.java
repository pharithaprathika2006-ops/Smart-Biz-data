package com.smartbiz.service.impl;

import com.smartbiz.dto.DepartmentDto;
import com.smartbiz.dto.DepartmentRequest;
import com.smartbiz.entity.Department;
import com.smartbiz.exception.DuplicateResourceException;
import com.smartbiz.exception.ResourceNotFoundException;
import com.smartbiz.mapper.EntityMapper;
import com.smartbiz.repository.DepartmentRepository;
import com.smartbiz.service.AuditLogService;
import com.smartbiz.service.DepartmentService;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class DepartmentServiceImpl implements DepartmentService {

    private final DepartmentRepository departmentRepository;
    private final AuditLogService auditLogService;
    private final EntityMapper mapper;

    public DepartmentServiceImpl(
        DepartmentRepository departmentRepository,
        AuditLogService auditLogService,
        EntityMapper mapper
    ) {
        this.departmentRepository = departmentRepository;
        this.auditLogService = auditLogService;
        this.mapper = mapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<DepartmentDto> getAll() {
        return departmentRepository.findAll(Sort.by(Sort.Direction.ASC, "name"))
            .stream()
            .map(mapper::toDepartmentDto)
            .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public DepartmentDto getById(Long id) {
        Department dept = departmentRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Department not found."));
        return mapper.toDepartmentDto(dept);
    }

    @Override
    @Transactional
    public DepartmentDto create(DepartmentRequest request) {
        if (departmentRepository.existsByCodeIgnoreCase(request.code().trim())
            || departmentRepository.existsByNameIgnoreCase(request.name().trim())) {
            throw new DuplicateResourceException("Department code or name already exists.");
        }
        Department dept = new Department();
        dept.setCode(request.code().trim().toUpperCase());
        dept.setName(request.name().trim());
        dept.setDescription(request.description());
        dept = departmentRepository.save(dept);
        auditLogService.logCurrent("CREATE", "DEPARTMENT", dept.getId(), "Created department " + dept.getName());
        return mapper.toDepartmentDto(dept);
    }

    @Override
    @Transactional
    public DepartmentDto update(Long id, DepartmentRequest request) {
        Department dept = departmentRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Department not found."));
        dept.setCode(request.code().trim().toUpperCase());
        dept.setName(request.name().trim());
        dept.setDescription(request.description());
        dept = departmentRepository.save(dept);
        auditLogService.logCurrent("UPDATE", "DEPARTMENT", dept.getId(), "Updated department " + dept.getName());
        return mapper.toDepartmentDto(dept);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Department dept = departmentRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Department not found."));
        departmentRepository.delete(dept);
        auditLogService.logCurrent("DELETE", "DEPARTMENT", id, "Deleted department " + dept.getName());
    }
}
