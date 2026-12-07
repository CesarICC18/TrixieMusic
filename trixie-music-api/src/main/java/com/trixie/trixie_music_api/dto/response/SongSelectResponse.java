package com.trixie.trixie_music_api.dto.response;

import lombok.*;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SongSelectResponse {

    private UUID id;
    private String name;
    private String artistName;
    private String coverRoute;
}
