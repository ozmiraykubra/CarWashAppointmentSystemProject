package com.carwash.api.service;

import com.carwash.api.dto.request.service.WashServiceRequest;
import com.carwash.api.dto.response.WashServiceResponse;

import java.util.List;

public interface AdminWashService {
    List<WashServiceResponse> getAllServices();
    WashServiceResponse createService(WashServiceRequest request);
    WashServiceResponse updateService(Long id, WashServiceRequest request);
    WashServiceResponse toggleStatus(Long id);
    void deleteService(Long id);
}
