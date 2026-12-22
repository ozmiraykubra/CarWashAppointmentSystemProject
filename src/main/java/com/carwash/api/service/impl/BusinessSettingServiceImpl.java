package com.carwash.api.service.impl;

import com.carwash.api.dto.response.BusinessSettingResponse;
import com.carwash.api.exception.ResourceNotFoundException;
import com.carwash.api.repository.BusinessSettingRepository;
import com.carwash.api.service.BusinessSettingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class BusinessSettingServiceImpl implements BusinessSettingService {

    private final BusinessSettingRepository businessSettingRepository;

    @Override
    public List<BusinessSettingResponse> getAllSettings() {
        return businessSettingRepository.findAll()
                .stream().map(BusinessSettingResponse::from).collect(Collectors.toList());
    }

    @Override
    public BusinessSettingResponse getSettingByKey(String key) {
        return BusinessSettingResponse.from(businessSettingRepository.findBySettingKey(key)
                .orElseThrow(() -> new ResourceNotFoundException("Ayar bulunamadı: " + key)));
    }

}

