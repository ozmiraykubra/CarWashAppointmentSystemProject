package com.carwash.api.controller;

import com.carwash.api.dto.request.service.WashServiceRequest;
import com.carwash.api.dto.response.WashServiceResponse;
import com.carwash.api.service.WashServiceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.version1.enabled", havingValue = "true")
public class AdminWashServiceController {

    private final WashServiceService washServiceService;

    @GetMapping("/admin/services")
    public ResponseEntity<List<WashServiceResponse>> getAllServices() {
        return ResponseEntity.ok(washServiceService.getAllServices());
    }

    @PostMapping("/admin/services")
    public ResponseEntity<WashServiceResponse> createService(@Valid @RequestBody WashServiceRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(washServiceService.createService(request));
    }

    @PutMapping("/admin/services/{id}")
    public ResponseEntity<WashServiceResponse> updateService(
            @PathVariable Long id,
            @Valid @RequestBody WashServiceRequest request) {
        return ResponseEntity.ok(washServiceService.updateService(id, request));
    }

    @PatchMapping("/admin/services/{id}/status")
    public ResponseEntity<WashServiceResponse> toggleStatus(@PathVariable Long id) {
        return ResponseEntity.ok(washServiceService.toggleStatus(id));
    }

    @DeleteMapping("/admin/services/{id}")
    public ResponseEntity<Void> deleteService(@PathVariable Long id) {
        washServiceService.deleteService(id);
        return ResponseEntity.noContent().build();
    }
}
