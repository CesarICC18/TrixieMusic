package com.trixie.trixie_music_api.dto.response;

import lombok.*;

import java.util.Set;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SongAdminDetailResponse {

    private UUID id;
    private String name;
    private UUID artistId;
    private UUID albumId;
    private Set<UUID> categoryIds;
    private String coverRoute;
    private Integer durationSeconds;
    private Double fileSizeMb;
    private Boolean active;
}
