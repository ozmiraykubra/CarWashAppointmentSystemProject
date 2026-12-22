package com.carwash.api.controller;

import com.carwash.api.dto.request.appointment.UpdateAppointmentStatusRequest;
import com.carwash.api.dto.response.AppointmentResponse;
import com.carwash.api.enums.AppointmentStatus;
import com.carwash.api.service.Version1AppointmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.version1.enabled", havingValue = "true")
public class AdminAppointmentController {

    private final Version1AppointmentService appointmentService;

    @GetMapping("/admin/appointments")
    public ResponseEntity<Page<AppointmentResponse>> getAllAppointments(
            @RequestParam(required = false) AppointmentStatus status,
            @RequestParam(required = false) String yearMonth,
            @RequestParam(required = false) String search,
            @PageableDefault(size = 20, sort = {"appointmentDate", "appointmentTime"}, direction = Sort.Direction.DESC)
            Pageable pageable) {
        return ResponseEntity.ok(appointmentService.getAllAppointmentsPaged(status, yearMonth, search, pageable));
    }

    @GetMapping("/admin/appointments/{id}")
    public ResponseEntity<AppointmentResponse> getAppointmentById(@PathVariable Long id) {
        return ResponseEntity.ok(appointmentService.getAppointmentById(id));
    }

    @PatchMapping("/admin/appointments/{id}/status")
    public ResponseEntity<AppointmentResponse> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateAppointmentStatusRequest request) {
        return ResponseEntity.ok(appointmentService.updateStatus(id, request));
    }
}
