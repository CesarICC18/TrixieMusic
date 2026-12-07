package com.trixie.trixie_music_api.controller;

import com.trixie.trixie_music_api.dto.request.ForgotPasswordRequest;
import com.trixie.trixie_music_api.dto.request.ResetPasswordRequest;
import com.trixie.trixie_music_api.dto.request.UserLoginRequest;
import com.trixie.trixie_music_api.dto.request.UserRegisterRequest;
import com.trixie.trixie_music_api.util.JSendResponse;
import com.trixie.trixie_music_api.dto.response.LoginResponse;
import com.trixie.trixie_music_api.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;

    @PostMapping(value = "/register", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<JSendResponse<LoginResponse>> register(
            @Valid @ModelAttribute UserRegisterRequest request) {
        LoginResponse response = userService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(JSendResponse.success(response));
    }

    @PostMapping("/login")
    public ResponseEntity<JSendResponse<LoginResponse>> login(
            @Valid @RequestBody UserLoginRequest request) {
        LoginResponse response = userService.login(request);
        return ResponseEntity.ok(JSendResponse.success(response));
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<JSendResponse<String>> forgotPassword(
            @Valid @RequestBody ForgotPasswordRequest request) {
        userService.requestPasswordReset(request);
        return ResponseEntity.ok(JSendResponse.success(
                "Si el correo existe en nuestro sistema, recibirás un enlace de recuperación."));
    }

    @PostMapping("/reset-password")
    public ResponseEntity<JSendResponse<String>> resetPassword(
            @Valid @RequestBody ResetPasswordRequest request) {
        userService.resetPassword(request);
        return ResponseEntity.ok(JSendResponse.success("Contraseña actualizada correctamente."));
    }
}
