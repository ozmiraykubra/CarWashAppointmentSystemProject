package com.carwash.api.controller;

import com.carwash.api.dto.request.appointment.RescheduleAppointmentRequest;
import com.carwash.api.dto.response.AppointmentResponse;
import com.carwash.api.service.Version1AppointmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.version1.enabled", havingValue = "true")
public class AdvancedAppointmentController {

    private final Version1AppointmentService appointmentService;

    @PostMapping("/appointments/my/{id}/pay")
    public ResponseEntity<AppointmentResponse> markAsPaid(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long id) {
        return ResponseEntity.ok(appointmentService.markAsPaid(userDetails.getUsername(), id));
    }

    @PatchMapping("/appointments/my/{id}/reschedule")
    public ResponseEntity<AppointmentResponse> rescheduleAppointment(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long id,
            @Valid @RequestBody RescheduleAppointmentRequest request) {
        return ResponseEntity.ok(appointmentService.rescheduleAppointment(userDetails.getUsername(), id, request));
    }
}
