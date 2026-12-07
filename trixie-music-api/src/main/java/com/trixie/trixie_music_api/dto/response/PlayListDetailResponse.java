package com.trixie.trixie_music_api.dto.response;

import lombok.*;

import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PlayListDetailResponse {

    private UUID id;
    private String name;
    private Boolean isFavorites;
    private List<PlayListSongItem> songs;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class PlayListSongItem {
        private UUID songId;
        private String name;
        private String coverRoute;
        private Integer durationSeconds;
        private Integer position;
        private UUID artistId;
        private String artistName;
        private UUID albumId;
        private String albumName;
        private boolean isLiked;
    }
}
