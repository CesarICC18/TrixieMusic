package com.trixie.trixie_music_api.dto.response;

import lombok.*;

import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AlbumAdminResponse {

    private UUID id;
    private String name;
    private String coverRoute;
    private Boolean active;
    private List<CategoryItem> categories;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class CategoryItem {
        private UUID id;
        private String name;
    }
}
