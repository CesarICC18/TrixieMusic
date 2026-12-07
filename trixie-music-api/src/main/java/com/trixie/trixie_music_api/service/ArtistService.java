package com.trixie.trixie_music_api.service;

import com.trixie.trixie_music_api.dto.request.ArtistFilterRequest;
import com.trixie.trixie_music_api.dto.request.ArtistRequest;
import com.trixie.trixie_music_api.dto.response.ArtistAdminResponse;
import com.trixie.trixie_music_api.dto.response.ArtistCardResponse;
import com.trixie.trixie_music_api.dto.response.ArtistPublicHeaderResponse;
import com.trixie.trixie_music_api.dto.response.ArtistSelectResponse;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.UUID;

public interface ArtistService {

    ArtistAdminResponse createArtist(ArtistRequest request);

    ArtistAdminResponse updateArtist(UUID id, ArtistRequest request);

    void toggleArtistStatus(UUID id);

    Page<ArtistAdminResponse> getAllArtistsAdmin(ArtistFilterRequest filter);

    ArtistAdminResponse getArtistAdminHeader(UUID id);

    ArtistPublicHeaderResponse getArtistPublicHeader(UUID id);

    boolean toggleFavoriteArtist(UUID id);

    Page<ArtistCardResponse> searchPublicArtists(String query, int page);

    List<ArtistSelectResponse> autocompleteArtists(String query);

    Page<ArtistCardResponse> getMyFavoriteArtists(int page);
}
