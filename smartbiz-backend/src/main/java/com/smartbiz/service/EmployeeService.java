package com.smartbiz.service;

import com.smartbiz.dto.EmployeeDto;
import com.smartbiz.dto.EmployeeRequest;
import com.smartbiz.dto.PagedResponse;
import com.smartbiz.dto.TaskDto;
import com.smartbiz.entity.enums.EmployeeStatus;
import org.springframework.data.domain.Pageable;
import java.util.List;

public interface EmployeeService {
    PagedResponse<EmployeeDto> search(String search, Long departmentId, String designation, EmployeeStatus status, Pageable pageable);
    EmployeeDto getById(Long id);
    EmployeeDto create(EmployeeRequest request);
    EmployeeDto update(Long id, EmployeeRequest request);
    void delete(Long id);
    List<String> getDesignations();
    List<TaskDto> getEmployeeTasks(Long employeeId);
}
