package com.trixie.trixie_music_api.dto.request;

import lombok.*;

import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AlbumArtistFilterRequest {

    @Builder.Default
    private int page = 0;

    private String search;
    private List<UUID> categoryIds;
    private Boolean active;
}
