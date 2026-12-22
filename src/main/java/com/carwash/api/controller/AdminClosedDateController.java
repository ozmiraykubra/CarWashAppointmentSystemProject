package com.carwash.api.controller;

import com.carwash.api.dto.request.closeddate.ClosedDateRequest;
import com.carwash.api.dto.response.ClosedDateResponse;
import com.carwash.api.service.AdminClosedDateService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/admin/closed-dates")
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.version1.enabled", havingValue = "true")
public class AdminClosedDateController {

    private final AdminClosedDateService closedDateService;

    @PostMapping
    public ResponseEntity<ClosedDateResponse> addClosedDate(@Valid @RequestBody ClosedDateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(closedDateService.addClosedDate(request));
    }

    @DeleteMapping("/{date}")
    public ResponseEntity<Void> removeClosedDate(
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        closedDateService.removeClosedDate(date);
        return ResponseEntity.noContent().build();
    }
}
