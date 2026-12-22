package com.carwash.api.service;

import com.carwash.api.dto.request.settings.BusinessSettingRequest;
import com.carwash.api.dto.response.BusinessSettingResponse;

public interface AdminBusinessSettingService {
    BusinessSettingResponse createSetting(BusinessSettingRequest request);
    BusinessSettingResponse updateSettingByKey(String key, BusinessSettingRequest request);
}
