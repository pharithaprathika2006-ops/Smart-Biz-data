package com.smartbiz.service;

import com.smartbiz.dto.*;
import com.smartbiz.entity.enums.ProjectStatus;
import org.springframework.data.domain.Pageable;

public interface ProjectService {
    PagedResponse<ProjectDto> search(String search, ProjectStatus status, Long managerId, Pageable pageable);
    ProjectDto getById(Long id);
    ProjectDto create(ProjectRequest request);
    ProjectDto update(Long id, ProjectRequest request);
    void delete(Long id);
    ProjectDto assignMember(Long projectId, ProjectMemberAssignRequest request);
    ProjectDto removeMember(Long projectId, Long employeeId);
}
