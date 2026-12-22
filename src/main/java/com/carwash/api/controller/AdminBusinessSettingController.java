package com.carwash.api.controller;

import com.carwash.api.dto.request.settings.BusinessSettingRequest;
import com.carwash.api.dto.response.BusinessSettingResponse;
import com.carwash.api.service.AdminBusinessSettingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.version1.enabled", havingValue = "true")
public class AdminBusinessSettingController {

    private final AdminBusinessSettingService businessSettingService;

    @PostMapping("/admin/settings")
    public ResponseEntity<BusinessSettingResponse> createSetting(@Valid @RequestBody BusinessSettingRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(businessSettingService.createSetting(request));
    }

    @PutMapping("/admin/settings/{key}")
    public ResponseEntity<BusinessSettingResponse> updateSetting(
            @PathVariable String key,
            @Valid @RequestBody BusinessSettingRequest request) {
        return ResponseEntity.ok(businessSettingService.updateSettingByKey(key, request));
    }
}
