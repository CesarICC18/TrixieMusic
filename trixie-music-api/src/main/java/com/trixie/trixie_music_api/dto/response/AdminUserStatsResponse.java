package com.trixie.trixie_music_api.dto.response;

import lombok.*;

import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AdminUserStatsResponse {

    private UUID userId;
    private String username;
    private String email;

    private long totalPlays;
    private long customPlayListsCount;
    private long likedSongsCount;

    private List<UserPersonalStatsResponse.TopSongStat> topSongs;
    private List<UserPersonalStatsResponse.TopCategoryStat> topCategories;
}
