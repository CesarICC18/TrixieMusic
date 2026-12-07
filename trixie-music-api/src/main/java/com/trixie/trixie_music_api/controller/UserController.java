package com.trixie.trixie_music_api.controller;

import com.trixie.trixie_music_api.dto.request.UserFilterRequest;
import com.trixie.trixie_music_api.dto.request.UserUpdateRequest;
import com.trixie.trixie_music_api.util.JSendResponse;
import com.trixie.trixie_music_api.dto.response.LoginResponse;
import com.trixie.trixie_music_api.dto.response.UserResponse;
import com.trixie.trixie_music_api.service.UserService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Set;
import java.util.UUID;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/me")
    public ResponseEntity<JSendResponse<UserResponse>> getMyProfile() {
        return ResponseEntity.ok(JSendResponse.success(userService.getMyProfile()));
    }

    @PutMapping(value = "/me", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<JSendResponse<LoginResponse>> updateMyProfile(
            @Valid @ModelAttribute UserUpdateRequest request) {
        // Devuelve un nuevo token JWT actualizado por si el usuario cambió su correo
        LoginResponse response = userService.updateProfile(request);
        return ResponseEntity.ok(JSendResponse.success(response));
    }

    @DeleteMapping("/me/profile-picture")
    public ResponseEntity<JSendResponse<String>> deleteMyProfilePicture() {
        userService.deleteProfilePicture();
        return ResponseEntity.ok(JSendResponse.success("Foto de perfil eliminada correctamente."));
    }

    @GetMapping("/admin")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<JSendResponse<Page<UserResponse>>> getAllUsersAdmin(
            @ModelAttribute UserFilterRequest filter) {
        return ResponseEntity.ok(JSendResponse.success(userService.getAllUsers(filter)));
    }

    @PatchMapping("/admin/{id}/toggle-status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<JSendResponse<String>> toggleUserStatus(@PathVariable UUID id) {
        userService.toggleUserStatus(id);
        return ResponseEntity.ok(JSendResponse.success("Estado del usuario actualizado correctamente."));
    }

    @PutMapping("/admin/{id}/roles")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<JSendResponse<String>> updateUserRoles(
            @PathVariable UUID id,
            @RequestBody @NotEmpty(message = "Debe enviar al menos un rol") Set<String> roleNames) {
        userService.updateUserRoles(id, roleNames);
        return ResponseEntity.ok(JSendResponse.success("Roles del usuario actualizados correctamente."));
    }
}
