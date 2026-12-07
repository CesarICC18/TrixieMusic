package com.trixie.trixie_music_api.service;

import com.trixie.trixie_music_api.dto.request.AlbumArtistFilterRequest;
import com.trixie.trixie_music_api.dto.request.AlbumRequest;
import com.trixie.trixie_music_api.dto.response.AlbumAdminResponse;
import com.trixie.trixie_music_api.dto.response.AlbumCardResponse;
import com.trixie.trixie_music_api.dto.response.AlbumSelectResponse;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.UUID;

public interface AlbumService {

    AlbumAdminResponse createAlbum(AlbumRequest request);

    AlbumAdminResponse updateAlbum(UUID id, AlbumRequest request);

    void toggleAlbumStatus(UUID id);

    Page<AlbumAdminResponse> getAlbumsByArtistAdmin(UUID artistId, AlbumArtistFilterRequest filter);

    Page<AlbumCardResponse> getAlbumsByArtistPublic(UUID artistId, AlbumArtistFilterRequest filter);

    boolean toggleFavoriteAlbum(UUID id);

    Page<AlbumCardResponse> searchPublicAlbums(String query, int page);

    List<AlbumSelectResponse> autocompleteAlbumsByArtist(UUID artistId, String query);

    Page<AlbumCardResponse> getMyFavoriteAlbums(int page);
}
