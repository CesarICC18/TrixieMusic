package com.trixie.trixie_music_api.dto.response;

import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RecentlyPlayedResponse {

    private UUID songId;
    private String name;
    private String coverRoute;
    private Integer durationSeconds;
    private UUID artistId;
    private String artistName;
    private UUID albumId;
    private String albumName;
    private Long userPlayCount;
    private LocalDateTime lastPlayedAt;
    private boolean isLiked;
}
