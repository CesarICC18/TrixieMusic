package com.trixie.trixie_music_api.dto.response;

import lombok.*;
import org.springframework.core.io.Resource;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SongDownloadResponse {

    private Resource resource;
    private String fileName;
    private long contentLength;
}
