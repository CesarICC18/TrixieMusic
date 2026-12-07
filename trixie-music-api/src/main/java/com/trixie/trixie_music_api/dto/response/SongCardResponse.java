package com.trixie.trixie_music_api.dto.response;

import lombok.*;

import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SongCardResponse {

    private UUID id;
    private String name;
    private String coverRoute;
    private Integer durationSeconds;
    private Long playCount;
    private UUID artistId;
    private String artistName;
    private UUID albumId;
    private String albumName;
    private boolean isLiked;
    private List<String> categories;
}
