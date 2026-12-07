package com.trixie.trixie_music_api.dto.response;

import lombok.*;

import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AdminDashboardStatsResponse {

    private long totalActiveUsers;
    private long totalActiveArtists;
    private long totalActiveAlbums;
    private long totalActiveSongs;

    private double catalogAudioSizeMb;
    private double diskTotalGb;
    private double diskUsedGb;
    private double diskFreeGb;

    private List<GlobalTopSongItem> top10Songs;
    private List<CategoryDistributionItem> categoryDistribution;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class GlobalTopSongItem {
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
    public static class CategoryDistributionItem {
        private UUID categoryId;
        private String categoryName;
        private long songCount;
        private long totalPlays;
    }
}
