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
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpHeaders;
import java.time.Duration;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;

    @PostMapping("/login")
    public ResponseEntity<JSendResponse<String>> login(@Valid @RequestBody UserLoginRequest request) {
        LoginResponse response = userService.login(request);
        ResponseCookie jwtCookie = buildJwtCookie(response.getToken(), Duration.ofDays(7));

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, jwtCookie.toString())
                .body(JSendResponse.success("Sesión iniciada correctamente"));
    }

    // En POST /api/auth/register (haz exactamente lo mismo)
    @PostMapping("/register")
    public ResponseEntity<JSendResponse<String>> register(@Valid @ModelAttribute UserRegisterRequest request) {
        LoginResponse response = userService.register(request);
        ResponseCookie jwtCookie = buildJwtCookie(response.getToken(), Duration.ofDays(7));

        return ResponseEntity.status(HttpStatus.CREATED)
                .header(HttpHeaders.SET_COOKIE, jwtCookie.toString())
                .body(JSendResponse.success("Cuenta registrada correctamente"));
    }

    // Nuevo endpoint para cerrar sesión y borrar la cookie
    @PostMapping("/logout")
    public ResponseEntity<JSendResponse<String>> logout() {
        ResponseCookie cleanCookie = buildJwtCookie("", Duration.ZERO);

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cleanCookie.toString())
                .body(JSendResponse.success("Sesión cerrada correctamente"));
    }

    // Método auxiliar privado dentro de AuthController
    private ResponseCookie buildJwtCookie(String token, Duration maxAge) {
        return ResponseCookie.from("tm_jwt", token)
                .httpOnly(true)
                .secure(false) // Cambiar a true cuando uses HTTPS
                .path("/")
                .maxAge(maxAge)
                .sameSite("Lax")
                .build();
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
