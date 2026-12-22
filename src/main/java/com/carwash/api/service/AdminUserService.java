package com.carwash.api.service;

import com.carwash.api.dto.request.user.AdminProfileUpdateRequest;
import com.carwash.api.dto.response.UserResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface AdminUserService {
    Page<UserResponse> getAllUsersPaged(Pageable pageable);
    UserResponse getUserById(Long id);
    UserResponse toggleUserStatus(Long id, String adminEmail);
    UserResponse updateAdminProfile(String currentEmail, AdminProfileUpdateRequest request);
}
