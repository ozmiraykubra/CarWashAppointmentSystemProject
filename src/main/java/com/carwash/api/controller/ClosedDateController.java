package com.carwash.api.controller;

import com.carwash.api.dto.response.ClosedDateResponse;
import com.carwash.api.service.ClosedDateService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin/closed-dates")
@RequiredArgsConstructor
@Tag(name = "Kapalı Günler", description = "Bayram, bakım veya özel kapalı gün yönetimi")
public class ClosedDateController {

    private final ClosedDateService closedDateService;

    @Operation(summary = "Gelecekteki tüm kapalı günleri listele")
    @GetMapping
    public ResponseEntity<List<ClosedDateResponse>> getUpcomingClosedDates() {
        return ResponseEntity.ok(closedDateService.getUpcomingClosedDates());
    }
}
