package com.trixie.trixie_music_api.service;

import com.trixie.trixie_music_api.dto.request.SongArtistFilterRequest;
import com.trixie.trixie_music_api.dto.request.SongRequest;
import com.trixie.trixie_music_api.dto.request.SongUpdateRequest;
import com.trixie.trixie_music_api.dto.response.SongAdminDetailResponse;
import com.trixie.trixie_music_api.dto.response.SongAdminItemResponse;
import com.trixie.trixie_music_api.dto.response.SongCardResponse;
import com.trixie.trixie_music_api.dto.response.SongDownloadResponse;
import com.trixie.trixie_music_api.dto.response.SongSelectResponse;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import java.util.List;
import java.util.UUID;

public interface SongService {

    SongAdminDetailResponse createSong(SongRequest request);

    SongAdminDetailResponse updateSong(UUID id, SongUpdateRequest request);

    SongAdminDetailResponse getSongAdminDetail(UUID id);

    void toggleSongStatus(UUID id);

    void deleteSong(UUID id);

    void assignSongToAlbum(UUID songId, UUID albumId);

    void removeSongFromAlbum(UUID songId);

    List<SongAdminItemResponse> getSongsByAlbumAdmin(UUID albumId);

    Page<SongAdminItemResponse> getSinglesByArtistAdmin(UUID artistId, SongArtistFilterRequest filter);

    List<SongCardResponse> getSongsByAlbumPublic(UUID albumId);

    Page<SongCardResponse> getSinglesByArtistPublic(UUID artistId, SongArtistFilterRequest filter);

    Page<SongCardResponse> searchPublicSongs(String query, int page);

    List<SongSelectResponse> autocompleteSongs(String query);

    boolean toggleLikeSong(UUID id);

    Resource getSongResourceForStreaming(UUID id);

    SongDownloadResponse getSongForDownload(UUID id);
}
