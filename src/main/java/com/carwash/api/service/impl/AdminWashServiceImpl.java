package com.carwash.api.service.impl;

import com.carwash.api.dto.request.service.WashServiceRequest;
import com.carwash.api.dto.response.WashServiceResponse;
import com.carwash.api.entity.WashService;
import com.carwash.api.exception.BusinessException;
import com.carwash.api.exception.ResourceNotFoundException;
import com.carwash.api.repository.WashServiceRepository;
import com.carwash.api.service.AdminWashService;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminWashServiceImpl implements AdminWashService {
    private final WashServiceRepository washServiceRepository;

    @Override
    @Transactional(readOnly = true)
    public List<WashServiceResponse> getAllServices() {
        return washServiceRepository.findAll().stream().map(WashServiceResponse::from).toList();
    }

    @Override
    @Transactional
    public WashServiceResponse createService(WashServiceRequest request) {
        WashService service = WashService.builder().name(request.getName()).description(request.getDescription())
                .price(request.getPrice()).durationMinutes(request.getDurationMinutes() != null ? request.getDurationMinutes() : 30)
                .vehiclePrices(request.getVehiclePrices() != null ? request.getVehiclePrices() : new HashMap<>())
                .isActive(!Boolean.FALSE.equals(request.getAvailable())).build();
        return WashServiceResponse.from(washServiceRepository.save(service));
    }

    @Override
    @Transactional
    public WashServiceResponse updateService(Long id, WashServiceRequest request) {
        WashService service = findById(id);
        service.setName(request.getName());
        service.setDescription(request.getDescription());
        if (request.getAvailable() != null) service.setActive(request.getAvailable());
        service.setPrice(request.getPrice());
        if (request.getVehiclePrices() != null) service.setVehiclePrices(request.getVehiclePrices());
        if (request.getDurationMinutes() != null) service.setDurationMinutes(request.getDurationMinutes());
        return WashServiceResponse.from(washServiceRepository.save(service));
    }

    @Override
    @Transactional
    public WashServiceResponse toggleStatus(Long id) {
        WashService service = findById(id);
        service.setActive(!service.isActive());
        return WashServiceResponse.from(washServiceRepository.save(service));
    }

    @Override
    @Transactional
    public void deleteService(Long id) {
        WashService service = findById(id);
        try {
            washServiceRepository.delete(service);
            washServiceRepository.flush();
        } catch (DataIntegrityViolationException e) {
            throw new BusinessException("Bu hizmet geçmiş veya aktif randevularda kullanıldığı için silinemez. Listeden kaldırmak yerine 'Pasif' duruma getirebilirsiniz.");
        }
    }

    private WashService findById(Long id) {
        return washServiceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Hizmet bulunamadı: " + id));
    }
}
