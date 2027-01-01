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
        applyCompanyPrices(services, userDetails);
        return ResponseEntity.ok(services);
    }

    @GetMapping("/services/{id}")
    public ResponseEntity<WashServiceResponse> getServiceById(
            @PathVariable Long id, @AuthenticationPrincipal UserDetails userDetails) {
        var service = washServiceService.getServiceById(id);
        applyCompanyPrices(List.of(service), userDetails);
        return ResponseEntity.ok(service);
    }

    private void applyCompanyPrices(List<WashServiceResponse> services, UserDetails principal) {
        if (!version1Enabled || principal == null) return;
        userRepository.findByEmail(principal.getUsername())
                .filter(user -> user.getUserType() == com.carwash.api.enums.UserType.CORPORATE)
                .ifPresent(user -> {
                    var prices = companyPriceRepository.findAllByUserId(user.getId()).stream()
                            .collect(java.util.stream.Collectors.toMap(
                                    price -> price.getWashService().getId(), price -> price.getCustomPrice()));
                    for (var service : services) {
                        var price = prices.get(service.getId());
                        if (price != null) {
                            service.setPrice(price);
                            // The customer UI otherwise prefers a vehicle price over the agreement.
                            service.setVehiclePrices(java.util.Map.of());
                        }
                    }
                });
    }
}
