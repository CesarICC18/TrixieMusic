package com.trixie.trixie_music_api.dto.response;

import lombok.*;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HomeRecommendationsResponse {
    private boolean personalized;
    private List<ArtistCardResponse> featuredArtists;
    private List<AlbumCardResponse> recommendedAlbums;
    private List<SongCardResponse> recommendedSongs;
}
