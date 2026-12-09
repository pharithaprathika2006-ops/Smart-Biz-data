package com.smartbiz.service;

import com.smartbiz.dto.DepartmentDto;
import com.smartbiz.dto.DepartmentRequest;
import java.util.List;

public interface DepartmentService {
    List<DepartmentDto> getAll();
    DepartmentDto getById(Long id);
    DepartmentDto create(DepartmentRequest request);
    DepartmentDto update(Long id, DepartmentRequest request);
    void delete(Long id);
}
