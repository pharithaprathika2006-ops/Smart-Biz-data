package com.smartbiz.service;

import com.smartbiz.dto.*;
import com.smartbiz.entity.enums.CustomerStatus;
import com.smartbiz.entity.enums.CustomerType;
import org.springframework.data.domain.Pageable;
import java.util.List;

public interface CustomerService {
    PagedResponse<CustomerDto> search(String search, CustomerType customerType, CustomerStatus status, Long accountManagerId, Pageable pageable);
    CustomerDto getById(Long id);
    CustomerDto create(CustomerRequest request);
    CustomerDto update(Long id, CustomerRequest request);
    void delete(Long id);
    List<LeadActivityDto> getInteractions(Long customerId);
    LeadActivityDto addInteraction(Long customerId, LeadActivityRequest request);
    List<LeadDto> getLinkedLeads(Long customerId);
    List<DealDto> getLinkedDeals(Long customerId);
}
