package com.trixie.trixie_music_api.dto.response;

import lombok.*;

import java.util.Set;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserResponse {

    private UUID id;
    private String username;
    private String email;
    private String pfpRoute;
    private Boolean active;
    private Set<String> roles;
}
