package com.trixie.trixie_music_api.dto.request;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserFilterRequest {

    @Builder.Default
    private int page = 0;

    private String search;
    private Boolean active;
    private String roleName;
    private String permissionName;
}
