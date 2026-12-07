package com.trixie.trixie_music_api.service;

import com.trixie.trixie_music_api.dto.request.ForgotPasswordRequest;
import com.trixie.trixie_music_api.dto.request.ResetPasswordRequest;
import com.trixie.trixie_music_api.dto.request.UserFilterRequest;
import com.trixie.trixie_music_api.dto.request.UserLoginRequest;
import com.trixie.trixie_music_api.dto.request.UserRegisterRequest;
import com.trixie.trixie_music_api.dto.request.UserUpdateRequest;
import com.trixie.trixie_music_api.dto.response.LoginResponse;
import com.trixie.trixie_music_api.dto.response.UserResponse;
import org.springframework.data.domain.Page;
import java.util.Set;
import java.util.UUID;

public interface UserService {

    LoginResponse register(UserRegisterRequest request);

    LoginResponse login(UserLoginRequest request);

    LoginResponse updateProfile(UserUpdateRequest request);

    void requestPasswordReset(ForgotPasswordRequest request);

    void resetPassword(ResetPasswordRequest request);

    UserResponse getMyProfile();

    void deleteProfilePicture();

    Page<UserResponse> getAllUsers(UserFilterRequest filter);

    void toggleUserStatus(UUID targetUserId);

    void updateUserRoles(UUID targetUserId, Set<String> roleNames);
}