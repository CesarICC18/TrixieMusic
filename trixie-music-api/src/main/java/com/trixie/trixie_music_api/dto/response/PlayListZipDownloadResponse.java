package com.trixie.trixie_music_api.dto.response;

import lombok.*;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PlayListZipDownloadResponse {

    private String fileName;
    private StreamingResponseBody streamBody;
}
