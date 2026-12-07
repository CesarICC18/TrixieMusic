package com.trixie.trixie_music_api.controller;

import com.trixie.trixie_music_api.dto.response.RecentlyPlayedResponse;
import com.trixie.trixie_music_api.service.PlaybackHistoryService;
import com.trixie.trixie_music_api.util.JSendResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/history")
@RequiredArgsConstructor
public class PlaybackHistoryController {

    private final PlaybackHistoryService playbackHistoryService;

    @PostMapping("/play/{songId}")
    public ResponseEntity<JSendResponse<String>> registerPlay(@PathVariable UUID songId) {
        playbackHistoryService.registerPlay(songId);
        return ResponseEntity.ok(JSendResponse.success("Reproducción registrada correctamente."));
    }

    @GetMapping("/recent")
    public ResponseEntity<JSendResponse<List<RecentlyPlayedResponse>>> getRecentlyPlayed() {
        return ResponseEntity.ok(JSendResponse.success(
                playbackHistoryService.getRecentlyPlayed()));
    }
}
