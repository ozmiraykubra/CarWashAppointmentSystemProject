package com.carwash.api.service.impl;

import com.carwash.api.dto.response.WashServiceResponse;
import com.carwash.api.entity.WashService;
import com.carwash.api.exception.ResourceNotFoundException;
import com.carwash.api.repository.WashServiceRepository;
import com.carwash.api.service.WashServiceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;


@Slf4j
@Service
@RequiredArgsConstructor
public class WashServiceServiceImpl implements WashServiceService {

    private final WashServiceRepository washServiceRepository;

    @Override
    @Transactional(readOnly = true)
    public List<WashServiceResponse> getActiveServices() {
        return washServiceRepository.findAllByIsActiveTrue()
                .stream().map(WashServiceResponse::from).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public WashServiceResponse getServiceById(Long id) {
        return WashServiceResponse.from(findById(id));
    }

    private WashService findById(Long id) {
        return washServiceRepository.findById(id).filter(WashService::isActive)
                .orElseThrow(() -> new ResourceNotFoundException("Hizmet bulunamadı: " + id));
    }
}

