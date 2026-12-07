package com.trixie.trixie_music_api.dto.response;

import lombok.*;

import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PlayListCardResponse {

    private UUID id;
    private String name;
    private Boolean isFavorites;
    private long songCount;
    private List<String> mosaicCovers;
}
