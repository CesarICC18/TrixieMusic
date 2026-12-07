package com.trixie.trixie_music_api.dto.response;

import lombok.*;

import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserPersonalStatsResponse {

    private long totalPlays;
    private long uniqueSongsPlayed;
    private long likedSongsCount;

    private List<TopSongStat> topSongs;
    private List<TopArtistStat> topArtists;
    private List<TopCategoryStat> topCategories;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class TopSongStat {
        private UUID songId;
        private String name;
        private String artistName;
        private String coverRoute;
        private Long playCount;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class TopArtistStat {
        private UUID artistId;
        private String name;
        private String imageRoute;
        private Long totalPlays;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class TopCategoryStat {
        private UUID categoryId;
        private String name;
        private Long totalPlays;
    }
}
