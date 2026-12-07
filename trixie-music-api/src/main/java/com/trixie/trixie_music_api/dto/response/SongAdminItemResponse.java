package com.trixie.trixie_music_api.dto.response;

import lombok.*;

import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SongAdminItemResponse {

    private UUID id;
    private String name;
    private String coverRoute;
    private Integer durationSeconds;
    private Double fileSizeMb;
    private Long playCount;
    private Boolean active;
    private List<String> categories;
}
