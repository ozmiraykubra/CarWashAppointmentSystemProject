package com.carwash.api.controller;

import com.carwash.api.dto.request.user.AdminProfileUpdateRequest;
import com.carwash.api.dto.response.UserResponse;
import com.carwash.api.service.AdminUserService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.version1.enabled", havingValue = "true")
public class AdminUserController {

    private final AdminUserService userService;

    @Operation(summary = "[ADMIN] Tüm kullanıcıları listele (sayfalı)")
    @GetMapping("/admin/users")
    public ResponseEntity<Page<UserResponse>> getAllUsers(
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return ResponseEntity.ok(userService.getAllUsersPaged(pageable));
    }

    @Operation(summary = "[ADMIN] Kullanıcı detayını getir")
    @GetMapping("/admin/users/{id}")
    public ResponseEntity<UserResponse> getUserById(@PathVariable Long id) {
        return ResponseEntity.ok(userService.getUserById(id));
    }

    @Operation(summary = "[ADMIN] Kullanıcıyı aktif/pasif yap")
    @PatchMapping("/admin/users/{id}/status")
    public ResponseEntity<UserResponse> toggleUserStatus(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(userService.toggleUserStatus(id, userDetails.getUsername()));
    }

    @Operation(summary = "[ADMIN] Kendi email/şifresini güncelle")
    @PutMapping("/admin/profile")
    public ResponseEntity<UserResponse> updateAdminProfile(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody AdminProfileUpdateRequest request) {
        return ResponseEntity.ok(userService.updateAdminProfile(userDetails.getUsername(), request));
    }
}
