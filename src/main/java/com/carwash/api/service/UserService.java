package com.carwash.api.service;

import com.carwash.api.dto.request.user.ChangePasswordRequest;
import com.carwash.api.dto.request.user.UpdateProfileRequest;
import com.carwash.api.dto.response.UserResponse;

public interface UserService {
    UserResponse getMe(String email);
    UserResponse updateProfile(String email, UpdateProfileRequest request);
    void changePassword(String email, ChangePasswordRequest request);

}
