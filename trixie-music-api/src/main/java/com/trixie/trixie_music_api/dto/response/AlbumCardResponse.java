package com.trixie.trixie_music_api.dto.response;

import lombok.*;

import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AlbumCardResponse {

    private UUID id;
    private String name;
    private String coverRoute;
    private UUID artistId;
    private String artistName;
    private boolean isFavorite;
    private List<String> categories;
}
