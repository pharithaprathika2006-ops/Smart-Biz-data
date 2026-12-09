package com.smartbiz.service;

import com.smartbiz.dto.*;
import com.smartbiz.entity.enums.LeadStatus;
import com.smartbiz.entity.enums.Priority;
import org.springframework.data.domain.Pageable;
import java.util.List;

public interface LeadService {
    PagedResponse<LeadDto> search(String search, LeadStatus status, Priority priority, Long assignedToId, Pageable pageable);
    LeadDto getById(Long id);
    LeadDto create(LeadRequest request);
    LeadDto update(Long id, LeadRequest request);
    void delete(Long id);
    LeadDto assignLead(Long id, Long employeeId);
    LeadDto updateStatus(Long id, LeadStatus status);
    CustomerDto convertLead(Long id, LeadConvertRequest request);
    List<LeadActivityDto> getActivities(Long leadId);
    LeadActivityDto addActivity(Long leadId, LeadActivityRequest request);
}
