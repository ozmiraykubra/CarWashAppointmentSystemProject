package com.carwash.api.controller;

import com.carwash.api.dto.response.BusinessSettingResponse;
import com.carwash.api.service.BusinessSettingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class BusinessSettingController {

    private final BusinessSettingService businessSettingService;

    // Herkese açık
    @GetMapping("/settings")
    public ResponseEntity<List<BusinessSettingResponse>> getAllSettings() {
        return ResponseEntity.ok(businessSettingService.getAllSettings());
    }

    @GetMapping("/settings/{key}")
    public ResponseEntity<BusinessSettingResponse> getSettingByKey(@PathVariable String key) {
        return ResponseEntity.ok(businessSettingService.getSettingByKey(key));
    }

}
