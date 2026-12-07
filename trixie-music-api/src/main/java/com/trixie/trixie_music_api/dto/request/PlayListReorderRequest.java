package com.trixie.trixie_music_api.dto.request;

import jakarta.validation.constraints.NotEmpty;
import lombok.*;

import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PlayListReorderRequest {

    @NotEmpty(message = "La lista ordenada de canciones no puede estar vacía")
    private List<UUID> orderedSongIds;
}
