package com.smartbiz.service;

import com.smartbiz.dto.DealDto;
import com.smartbiz.dto.DealRequest;
import com.smartbiz.dto.PagedResponse;
import com.smartbiz.entity.enums.DealStage;
import org.springframework.data.domain.Pageable;

public interface DealService {
    PagedResponse<DealDto> search(String search, DealStage stage, Long salesRepId, Long customerId, Pageable pageable);
    DealDto getById(Long id);
    DealDto create(DealRequest request);
    DealDto update(Long id, DealRequest request);
    void delete(Long id);
}
