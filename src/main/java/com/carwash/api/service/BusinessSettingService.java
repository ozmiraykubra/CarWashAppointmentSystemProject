package com.carwash.api.service;

import com.carwash.api.dto.response.BusinessSettingResponse;

import java.util.List;

public interface BusinessSettingService {
    List<BusinessSettingResponse> getAllSettings();
    BusinessSettingResponse getSettingByKey(String key);
}
