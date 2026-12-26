package com.carwash.api.service.impl;

import com.carwash.api.entity.PasswordResetToken;
import com.carwash.api.entity.User;
import com.carwash.api.exception.BusinessException;
import com.carwash.api.repository.PasswordResetTokenRepository;
import com.carwash.api.repository.UserRepository;
import com.carwash.api.service.EmailService;
import com.carwash.api.service.PasswordResetService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class PasswordResetServiceImpl implements PasswordResetService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final EmailService emailService;

    @Override
    @Transactional
    public void forgotPassword(String email) {
        userRepository.findByEmail(email).ifPresent(user -> {
            passwordResetTokenRepository.deleteByUserId(user.getId());
            String token = UUID.randomUUID().toString();
            PasswordResetToken resetToken = PasswordResetToken.builder()
                    .user(user).token(token).expiresAt(LocalDateTime.now().plusHours(1)).used(false).build();
            passwordResetTokenRepository.save(resetToken);
            String resetLink = "http://localhost:3001/reset-password?token=" + token;
            emailService.sendPasswordResetEmail(user, resetLink);
            log.info("Password reset email sent for {}", email);
        });
    }

    @Override
    @Transactional
    public void resetPassword(String token, String newPassword) {
        PasswordResetToken resetToken = passwordResetTokenRepository.findByToken(token)
                .orElseThrow(() -> new BusinessException("Şifre sıfırlama bağlantısı geçersiz."));
        if (resetToken.isUsed()) {
            throw new BusinessException("Bu bağlantı daha önce kullanılmış.");
        }
        if (resetToken.isExpired()) {
            throw new BusinessException("Şifre sıfırlama bağlantısının süresi dolmuş. Lütfen yeni bir istek oluşturun.");
        }
        User user = resetToken.getUser();
        user.revokeSessions();
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
        resetToken.setUsed(true);
        passwordResetTokenRepository.save(resetToken);
        log.info("Password reset completed for {}", user.getEmail());
    }
}
