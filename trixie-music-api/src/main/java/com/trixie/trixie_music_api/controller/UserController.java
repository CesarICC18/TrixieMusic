package com.trixie.trixie_music_api.controller;

import com.trixie.trixie_music_api.annotation.Auditar;
import com.trixie.trixie_music_api.dto.request.UserFilterRequest;
import com.trixie.trixie_music_api.dto.request.UserUpdateRequest;
import com.trixie.trixie_music_api.dto.response.LoginResponse;
import com.trixie.trixie_music_api.dto.response.UserResponse;
import com.trixie.trixie_music_api.model.enums.AuditAction;
import com.trixie.trixie_music_api.model.enums.AuditEntity;
import com.trixie.trixie_music_api.service.UserService;
import com.trixie.trixie_music_api.util.JSendResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;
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
    @Auditar(action = AuditAction.UPDATE, entity = AuditEntity.USER, detail = "Perfil de usuario actualizado")
    public ResponseEntity<JSendResponse<String>> updateMyProfile(
            @Valid @ModelAttribute UserUpdateRequest request) {
        LoginResponse response = userService.updateProfile(request);

        ResponseCookie jwtCookie = ResponseCookie.from("tm_jwt", response.getToken())
                .httpOnly(true)
                .secure(false)
                .path("/")
                .maxAge(Duration.ofDays(7))
                .sameSite("Lax")
                .build();

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, jwtCookie.toString())
                .body(JSendResponse.success("Perfil actualizado correctamente."));
    }

    @DeleteMapping("/me/profile-picture")
    @Auditar(action = AuditAction.DELETE, entity = AuditEntity.USER, detail = "Foto de perfil eliminada")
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
    @Auditar(action = AuditAction.UPDATE, entity = AuditEntity.USER, detail = "Estado de usuario cambiado por admin")
    public ResponseEntity<JSendResponse<String>> toggleUserStatus(@PathVariable UUID id) {
        userService.toggleUserStatus(id);
        return ResponseEntity.ok(JSendResponse.success("Estado del usuario actualizado correctamente."));
    }

    @PutMapping("/admin/{id}/roles")
    @PreAuthorize("hasRole('ADMIN')")
    @Auditar(action = AuditAction.UPDATE, entity = AuditEntity.USER, detail = "Roles de usuario actualizados por admin")
    public ResponseEntity<JSendResponse<String>> updateUserRoles(
            @PathVariable UUID id,
            @RequestBody @NotEmpty(message = "Debe enviar al menos un rol") Set<String> roleNames) {
        userService.updateUserRoles(id, roleNames);
        return ResponseEntity.ok(JSendResponse.success("Roles del usuario actualizados correctamente."));
    }
}
