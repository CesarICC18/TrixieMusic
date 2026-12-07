package com.trixie.trixie_music_api.dto.response;

import lombok.*;

import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ArtistPublicHeaderResponse {

    private UUID id;
    private String name;
    private String imageRoute;
    private boolean isFavorite;

    private List<TopSongItem> topSongs;
    private List<TopAlbumItem> topAlbums;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class TopSongItem {
        private UUID id;
        private String name;
        private String coverRoute; // Portada propia o heredada del álbum
        private Integer durationSeconds;
        private Long playCount;
        private boolean isLiked;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class TopAlbumItem {
        private UUID id;
        private String name;
        private String coverRoute;
        private Long totalPlays;
        private boolean isFavorite;
    }
}
