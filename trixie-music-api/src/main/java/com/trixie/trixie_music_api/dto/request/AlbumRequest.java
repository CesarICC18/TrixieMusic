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
public class AlbumRequest {

    @NotBlank(message = "El nombre del álbum es obligatorio")
    @Size(min = 1, max = 120, message = "El nombre debe tener entre 1 y 120 caracteres")
    private String name;

    @NotNull(message = "El artista del álbum es obligatorio")
    private UUID artistId;

    @NotEmpty(message = "El álbum debe tener al menos un género asociado")
    private Set<UUID> categoryIds;

    private MultipartFile cover;
}
