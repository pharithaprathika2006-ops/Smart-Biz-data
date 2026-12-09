package com.smartbiz.service;

import com.smartbiz.dto.auth.*;

public interface AuthService {
    AuthResponse register(RegisterRequest request);
    AuthResponse login(LoginRequest request);
    UserProfileResponse getCurrentProfile();
    UserProfileResponse updateProfile(UpdateProfileRequest request);
    MessageResponse changePassword(ChangePasswordRequest request);
    MessageResponse forgotPassword(ForgotPasswordRequest request);
    MessageResponse resetPassword(ResetPasswordRequest request);
}
