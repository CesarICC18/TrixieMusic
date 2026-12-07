package com.trixie.trixie_music_api.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Set;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SongUpdateRequest {

    @NotBlank(message = "El nombre de la canción es obligatorio")
    @Size(min = 1, max = 150, message = "El nombre debe tener entre 1 y 150 caracteres")
    private String name;

    @NotNull(message = "El artista es obligatorio")
    private UUID artistId;

    private UUID albumId;

    @NotEmpty(message = "La canción debe tener al menos un género asociado")
    private Set<UUID> categoryIds;

    private MultipartFile audioFile;
    private MultipartFile cover;
}
