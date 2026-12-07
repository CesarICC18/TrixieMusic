package com.trixie.trixie_music_api.service;

import com.trixie.trixie_music_api.dto.request.PlayListReorderRequest;
import com.trixie.trixie_music_api.dto.request.PlayListRequest;
import com.trixie.trixie_music_api.dto.response.PlayListCardResponse;
import com.trixie.trixie_music_api.dto.response.PlayListDetailResponse;
import com.trixie.trixie_music_api.dto.response.PlayListZipDownloadResponse;
import org.springframework.data.domain.Page;

import java.util.UUID;

public interface PlayListService {
    PlayListCardResponse createPlayList(PlayListRequest request);

    PlayListCardResponse updatePlayList(UUID id, PlayListRequest request);

    void deletePlayList(UUID id);

    PlayListCardResponse getMyFavoritesPlayListCard();

    Page<PlayListCardResponse> getMyCustomPlayLists(String search, int page);

    PlayListDetailResponse getPlayListDetail(UUID id);

    void addSongToPlayList(UUID playListId, UUID songId);

    void removeSongFromPlayList(UUID playListId, UUID songId);

    void reorderPlayListSongs(UUID playListId, PlayListReorderRequest request);

    PlayListZipDownloadResponse downloadPlayListAsZip(UUID id);
}
