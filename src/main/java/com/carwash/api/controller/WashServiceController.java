package com.carwash.api.controller;

import com.carwash.api.dto.response.WashServiceResponse;
import com.carwash.api.repository.CompanyServicePriceRepository;
import com.carwash.api.repository.UserRepository;
import com.carwash.api.service.WashServiceService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class WashServiceController {

    private final WashServiceService washServiceService;
    private final CompanyServicePriceRepository companyPriceRepository;
    private final UserRepository userRepository;

    @Value("${app.version1.enabled:false}")
    private boolean version1Enabled;

    // Herkese açık (public) — kurumsal kullanıcıysa özel fiyatı göster
    @GetMapping("/services")
    public ResponseEntity<List<WashServiceResponse>> getActiveServices(
            @AuthenticationPrincipal UserDetails userDetails) {
        List<WashServiceResponse> services = washServiceService.getActiveServices();
        if (userDetails != null) {
            userRepository.findByEmail(userDetails.getUsername()).ifPresent(user -> {
                if (version1Enabled && user.getUserType() == com.carwash.api.enums.UserType.CORPORATE) {
                    services.forEach(srv -> {
                        companyPriceRepository
                                .findByUserIdAndWashServiceId(user.getId(), srv.getId())
                                .ifPresent(cp -> srv.setPrice(cp.getCustomPrice()));
                    });
                }
            });
        }
        return ResponseEntity.ok(services);
    }

    @GetMapping("/services/{id}")
    public ResponseEntity<WashServiceResponse> getServiceById(@PathVariable Long id) {
        return ResponseEntity.ok(washServiceService.getServiceById(id));
    }

}
