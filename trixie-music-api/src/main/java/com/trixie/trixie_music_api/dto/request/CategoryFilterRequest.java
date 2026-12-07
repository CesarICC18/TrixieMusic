package com.trixie.trixie_music_api.dto.request;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CategoryFilterRequest {

    @Builder.Default
    private int page = 0;

    private String search;
    private Boolean active;
}
