package com.carwash.api.service.impl;

import com.carwash.api.dto.request.user.AdminProfileUpdateRequest;
import com.carwash.api.dto.response.UserResponse;
import com.carwash.api.entity.User;
import com.carwash.api.exception.BusinessException;
import com.carwash.api.exception.ResourceNotFoundException;
import com.carwash.api.repository.UserRepository;
import com.carwash.api.service.AdminUserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class AdminUserServiceImpl implements AdminUserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional(readOnly = true)
    public List<UserResponse> getAllUsers() {
        return userRepository.findAll().stream().map(UserResponse::from).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<UserResponse> getAllUsersPaged(Pageable pageable) {
        return userRepository.findAll(pageable).map(UserResponse::from);
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getUserById(Long id) {
        return UserResponse.from(userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Kullanıcı bulunamadı: " + id)));
    }

    @Override
    @Transactional
    public UserResponse toggleUserStatus(Long id, String adminEmail) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Kullanıcı bulunamadı: " + id));
        if (user.getEmail().equals(adminEmail)) {
            throw new BusinessException("Kendi hesabınızı pasif yapamazsınız.");
        }
        user.setActive(!user.isActive());
        user.revokeSessions();
        return UserResponse.from(userRepository.save(user));
    }

    @Override
    @Transactional
    public UserResponse updateAdminProfile(String currentEmail, AdminProfileUpdateRequest request) {
        User admin = userRepository.findByEmail(currentEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Kullanıcı bulunamadı."));
        if (!admin.getEmail().equalsIgnoreCase(request.getEmail())) {
            if (userRepository.existsByEmail(request.getEmail())) {
                throw new BusinessException("Bu e-posta adresi zaten başka bir kullanıcı tarafından kullanılıyor.");
            }
            admin.setEmail(request.getEmail());
            admin.revokeSessions();
        }
        if (request.getPassword() != null && !request.getPassword().isBlank()) {
            if (request.getPassword().length() < 6) {
                throw new BusinessException("Şifre en az 6 karakter olmalıdır.");
            }
            admin.revokeSessions();
            admin.setPassword(passwordEncoder.encode(request.getPassword()));
        }
        return UserResponse.from(userRepository.save(admin));
    }
}
