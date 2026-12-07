package com.trixie.trixie_music_api.dto.response;

import lombok.*;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ZeroPlaySongResponse {

    private UUID songId;
    private String name;
    private String artistName;
    private String albumName;
    private Double fileSizeMb;
    private Boolean active;
}
