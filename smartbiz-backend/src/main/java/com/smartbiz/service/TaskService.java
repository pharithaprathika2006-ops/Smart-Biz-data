package com.smartbiz.service;

import com.smartbiz.dto.PagedResponse;
import com.smartbiz.dto.TaskDto;
import com.smartbiz.dto.TaskRequest;
import com.smartbiz.entity.enums.Priority;
import com.smartbiz.entity.enums.TaskStatus;
import org.springframework.data.domain.Pageable;

public interface TaskService {
    PagedResponse<TaskDto> search(String search, TaskStatus status, Priority priority, Long projectId, Long assignedToId, boolean overdueOnly, Pageable pageable);
    TaskDto getById(Long id);
    TaskDto create(TaskRequest request);
    TaskDto update(Long id, TaskRequest request);
    void delete(Long id);
}
