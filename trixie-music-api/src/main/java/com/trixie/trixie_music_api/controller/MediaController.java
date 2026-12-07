package com.trixie.trixie_music_api.controller;

import com.trixie.trixie_music_api.util.FileStorageUtil;
import jakarta.persistence.EntityNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/api/media")
@RequiredArgsConstructor
public class MediaController {

    private final FileStorageUtil fileStorageUtil;

    @GetMapping("/images/**")
    public ResponseEntity<Resource> getImage(HttpServletRequest request) {
        String fullPath = request.getRequestURI();
        String prefix = "/api/media/images/";

        if (!fullPath.startsWith(prefix) || fullPath.length() <= prefix.length()) {
            throw new IllegalArgumentException("Ruta de imagen no especificada");
        }

        String relativePath = fullPath.substring(prefix.length());

        try {
            Path imagePath = fileStorageUtil.resolveImagePath(relativePath);
            Resource resource = new UrlResource(imagePath.toUri());

            if (!resource.exists() || !resource.isReadable()) {
                throw new EntityNotFoundException("Imagen no encontrada");
            }

            String contentType = Files.probeContentType(imagePath);
            MediaType mediaType = (contentType != null)
                    ? MediaType.parseMediaType(contentType)
                    : MediaType.IMAGE_JPEG;

            return ResponseEntity.ok()
                    .contentType(mediaType)
                    .cacheControl(CacheControl.maxAge(7, TimeUnit.DAYS).cachePublic())
                    .body(resource);

        } catch (IOException e) {
            throw new RuntimeException("Error al leer la imagen desde el servidor", e);
        }
    }
}
