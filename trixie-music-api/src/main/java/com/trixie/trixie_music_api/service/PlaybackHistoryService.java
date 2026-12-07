package com.trixie.trixie_music_api.service;

import com.trixie.trixie_music_api.dto.response.RecentlyPlayedResponse;

import java.util.List;
import java.util.UUID;

public interface PlaybackHistoryService {

    void registerPlay(UUID songId);

    List<RecentlyPlayedResponse> getRecentlyPlayed();
}
