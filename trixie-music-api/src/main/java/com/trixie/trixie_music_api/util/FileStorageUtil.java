package com.trixie.trixie_music_api.util;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Component
public class FileStorageUtil {

    @Value("${app.storage.image-dir}")
    private String imageDir;

    @Value("${app.storage.audio-dir}")
    private String audioDir;

    public enum ImageFolder {
        USERS("users"),
        ARTISTS("artists"),
        ALBUMS("albums"),
        SONGS("songs");

        private final String folderName;

        ImageFolder(String folderName) {
            this.folderName = folderName;
        }

        public String getFolderName() {
            return folderName;
        }
    }

    public String saveImage(MultipartFile file, ImageFolder folder) {
        return saveImage(file, folder, null);
    }

    public String saveImage(MultipartFile file, ImageFolder folder, UUID artistId) {
        if (file == null || file.isEmpty()) {
            return null;
        }

        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new IllegalArgumentException("El archivo proporcionado debe ser una imagen válida");
        }

        try {
            Path uploadPath = Paths.get(imageDir).resolve(folder.getFolderName());
            String relativePrefix = folder.getFolderName() + "/";

            if (artistId != null) {
                uploadPath = uploadPath.resolve(artistId.toString());
                relativePrefix += artistId.toString() + "/";
            }

            uploadPath = uploadPath.normalize();
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            String extension = getExtension(file.getOriginalFilename(), ".jpg");
            String fileName = UuidV7Generator.generate().toString() + extension;
            Path destination = uploadPath.resolve(fileName).normalize();

            Files.copy(file.getInputStream(), destination, StandardCopyOption.REPLACE_EXISTING);

            return relativePrefix + fileName;
        } catch (IOException e) {
            throw new RuntimeException("Error al guardar la imagen en el servidor", e);
        }
    }

    public String saveAudio(MultipartFile file, UUID artistId) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("El archivo de audio es obligatorio");
        }

        try {
            Path uploadPath = Paths.get(audioDir).resolve(artistId.toString()).normalize();
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            String extension = getExtension(file.getOriginalFilename(), ".mp3");
            String fileName = UuidV7Generator.generate().toString() + extension;
            Path destination = uploadPath.resolve(fileName).normalize();

            Files.copy(file.getInputStream(), destination, StandardCopyOption.REPLACE_EXISTING);

            return artistId.toString() + "/" + fileName;
        } catch (IOException e) {
            throw new RuntimeException("Error al guardar el archivo de audio en el servidor", e);
        }
    }

    public void deleteImage(String relativePath) {
        deleteFile(imageDir, relativePath);
    }

    public void deleteAudio(String relativePath) {
        deleteFile(audioDir, relativePath);
    }

    public Path resolveImagePath(String relativePath) {
        return resolveSafePath(imageDir, relativePath);
    }

    public Path resolveAudioPath(String relativePath) {
        return resolveSafePath(audioDir, relativePath);
    }

    private void deleteFile(String baseDir, String relativePath) {
        if (relativePath == null || relativePath.isBlank()) {
            return;
        }
        try {
            Path target = resolveSafePath(baseDir, relativePath);
            Files.deleteIfExists(target);
        } catch (IOException e) {
            
        }
    }

    private Path resolveSafePath(String baseDir, String relativePath) {
        Path basePath = Paths.get(baseDir).toAbsolutePath().normalize();
        Path resolvedPath = basePath.resolve(relativePath).normalize();
        if (!resolvedPath.startsWith(basePath)) {
            throw new IllegalArgumentException("Ruta de archivo no permitida");
        }
        return resolvedPath;
    }

    private String getExtension(String originalFilename, String defaultExt) {
        if (originalFilename != null && originalFilename.contains(".")) {
            return originalFilename.substring(originalFilename.lastIndexOf(".")).toLowerCase();
        }
        return defaultExt;
    }
}
