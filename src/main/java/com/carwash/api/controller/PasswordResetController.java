package com.carwash.api.controller;

import com.carwash.api.service.PasswordResetService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.version1.enabled", havingValue = "true")
public class PasswordResetController {

    private final PasswordResetService passwordResetService;

    public record ForgotRequest(@NotBlank @Email String email) {}
    public record ResetRequest(@NotBlank String token, @NotBlank @Size(min = 6) String newPassword) {}

    @PostMapping("/forgot-password")
    public ResponseEntity<Map<String, String>> forgotPassword(@Valid @RequestBody ForgotRequest body) {
        passwordResetService.forgotPassword(body.email());
        return ResponseEntity.ok(Map.of("message", "Eğer bu e-posta sistemde kayıtlıysa, sıfırlama bağlantısı gönderildi."));
    }

    @PostMapping("/reset-password")
    public ResponseEntity<Map<String, String>> resetPassword(@Valid @RequestBody ResetRequest body) {
        passwordResetService.resetPassword(body.token(), body.newPassword());
        return ResponseEntity.ok(Map.of("message", "Şifreniz başarıyla güncellendi."));
    }
}
