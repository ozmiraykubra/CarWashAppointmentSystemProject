package com.carwash.api.service;

import com.carwash.api.dto.response.WashServiceResponse;

import java.util.List;

public interface WashServiceService {
    List<WashServiceResponse> getActiveServices();
    WashServiceResponse getServiceById(Long id);
}
