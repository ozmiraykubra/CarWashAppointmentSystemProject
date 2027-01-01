package com.carwash.api.controller;

import com.carwash.api.dto.request.appointment.CreateAppointmentRequest;
import com.carwash.api.dto.response.AppointmentResponse;
import com.carwash.api.dto.response.TimeSlotResponse;
import com.carwash.api.service.AppointmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequiredArgsConstructor
@Tag(name = "Randevu", description = "Müşteri randevu oluşturma ve yönetimi")
public class AppointmentController {

    private final AppointmentService appointmentService;

    // ── Müşteri endpoint'leri ──────────────────────────────────────

    @Operation(summary = "Müsait saatleri listele, isteğe bağlı olarak hizmet süresini kontrol et")
    @GetMapping("/appointments/available-slots")
    public ResponseEntity<List<TimeSlotResponse>> getAvailableSlots(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required = false) Long serviceId) {
        return ResponseEntity.ok(appointmentService.getAvailableSlots(date, serviceId));
    }

    @Operation(summary = "Yeni randevu oluştur")
    @PostMapping("/appointments")
    public ResponseEntity<AppointmentResponse> createAppointment(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody CreateAppointmentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(appointmentService.createAppointment(userDetails.getUsername(), request));
    }

    @Operation(summary = "Kendi randevularımı listele (sayfalı)")
    @GetMapping("/appointments/my")
    public ResponseEntity<Page<AppointmentResponse>> getMyAppointments(
            @AuthenticationPrincipal UserDetails userDetails,
            @PageableDefault(size = 10, sort = {"appointmentDate", "appointmentTime"}, direction = Sort.Direction.DESC)
            Pageable pageable) {
        return ResponseEntity.ok(appointmentService.getMyAppointmentsPaged(userDetails.getUsername(), pageable));
    }

    @Operation(summary = "Randevu detayını getir")
    @GetMapping("/appointments/my/{id}")
    public ResponseEntity<AppointmentResponse> getMyAppointmentById(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long id) {
        return ResponseEntity.ok(appointmentService.getMyAppointmentById(userDetails.getUsername(), id));
    }

    @Operation(summary = "Randevuyu iptal et — CANCELLED olarak işaretlenir, mail gönderilir")
    @DeleteMapping("/appointments/my/{id}")
    public ResponseEntity<Void> cancelAppointment(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long id) {
        appointmentService.cancelAppointment(userDetails.getUsername(), id);
        return ResponseEntity.noContent().build();
    }

}
