package com.smartbiz.controller;

import com.smartbiz.dto.PagedResponse;
import com.smartbiz.dto.ProjectDto;
import com.smartbiz.dto.ProjectMemberAssignRequest;
import com.smartbiz.dto.ProjectRequest;
import com.smartbiz.entity.enums.ProjectStatus;
import com.smartbiz.service.ProjectService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/projects")
public class ProjectController {

    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    @GetMapping
    public ResponseEntity<PagedResponse<ProjectDto>> search(
        @RequestParam(required = false) String search,
        @RequestParam(required = false) ProjectStatus status,
        @RequestParam(required = false) Long managerId,
        @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        return ResponseEntity.ok(projectService.search(search, status, managerId, pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProjectDto> getById(@PathVariable Long id) {
        return ResponseEntity.ok(projectService.getById(id));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<ProjectDto> create(@Valid @RequestBody ProjectRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(projectService.create(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<ProjectDto> update(@PathVariable Long id, @Valid @RequestBody ProjectRequest request) {
        return ResponseEntity.ok(projectService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        projectService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/members")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<ProjectDto> assignMember(
        @PathVariable Long id,
        @Valid @RequestBody ProjectMemberAssignRequest request
    ) {
        return ResponseEntity.ok(projectService.assignMember(id, request));
    }

    @DeleteMapping("/{id}/members/{employeeId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<ProjectDto> removeMember(@PathVariable Long id, @PathVariable Long employeeId) {
        return ResponseEntity.ok(projectService.removeMember(id, employeeId));
    }
}
