package com.trixie.trixie_music_api.util;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authorization.AuthorizationDeniedException;
import org.springframework.validation.BindException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import java.util.HashMap;
import java.util.Map;
import java.util.NoSuchElementException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler({MethodArgumentNotValidException.class, BindException.class})
    public ResponseEntity<JSendResponse<Map<String, String>>> handleValidationExceptions(BindException ex) {
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(err ->
                errors.merge(err.getField(), err.getDefaultMessage(), (a, b) -> a + ". " + b)
        );

        return ResponseEntity.badRequest().body(JSendResponse.fail(errors));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<JSendResponse<Map<String, String>>> badRequestException(
            IllegalArgumentException ex) {
        return ResponseEntity.badRequest().body(JSendResponse.fail(Map.of("error", ex.getMessage())));
    }

    @ExceptionHandler({EntityNotFoundException.class, NoSuchElementException.class})
    public ResponseEntity<JSendResponse<Map<String, String>>> handleNotFound(RuntimeException ex) {
        String message = ex.getMessage() != null ? ex.getMessage() : "Recurso no encontrado";

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(JSendResponse.fail(Map.of("error", message)));
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<JSendResponse<Map<String, String>>> maxUploadSizeExceeded(
            MaxUploadSizeExceededException ex) {
        return ResponseEntity.status(HttpStatus.CONTENT_TOO_LARGE)
                .body(JSendResponse.fail(Map.of("error", "El archivo supera el tamaño máximo permitido (100 MB)")));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<JSendResponse<Map<String, String>>> dataIntegrityViolation(
            DataIntegrityViolationException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(JSendResponse.fail(Map.of("error", "El registro ya existe o tiene datos relacionados")));
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<JSendResponse<Map<String, String>>> badCredentialsException(
            BadCredentialsException ex) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(JSendResponse.fail(Map.of("error", "El usuario o contraseña son inválidos")));
    }

    @ExceptionHandler({AccessDeniedException.class, AuthorizationDeniedException.class})
    public ResponseEntity<JSendResponse<Map<String, String>>> accessDeniedException(RuntimeException ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(JSendResponse.fail(Map.of("error", "No tienes suficientes permisos")));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<JSendResponse<Void>> handleGeneralException(Exception ex) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(JSendResponse.error("Ocurrió un error interno en el servidor: " + ex.getMessage()));
    }
}
