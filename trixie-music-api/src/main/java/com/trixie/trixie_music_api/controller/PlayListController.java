package com.trixie.trixie_music_api.controller;

import com.trixie.trixie_music_api.dto.request.PlayListReorderRequest;
import com.trixie.trixie_music_api.dto.request.PlayListRequest;
import com.trixie.trixie_music_api.dto.response.PlayListCardResponse;
import com.trixie.trixie_music_api.dto.response.PlayListDetailResponse;
import com.trixie.trixie_music_api.dto.response.PlayListZipDownloadResponse;
import com.trixie.trixie_music_api.service.PlayListService;
import com.trixie.trixie_music_api.util.JSendResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

@RestController
@RequestMapping("/api/playlists")
@RequiredArgsConstructor
public class PlayListController {

    private final PlayListService playListService;

    @GetMapping("/favorites")
    public ResponseEntity<JSendResponse<PlayListCardResponse>> getMyFavoritesPlayListCard() {
        return ResponseEntity.ok(JSendResponse.success(
                playListService.getMyFavoritesPlayListCard()));
    }

    @GetMapping
    public ResponseEntity<JSendResponse<Page<PlayListCardResponse>>> getMyCustomPlayLists(
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page) {
        return ResponseEntity.ok(JSendResponse.success(
                playListService.getMyCustomPlayLists(search, page)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<JSendResponse<PlayListDetailResponse>> getPlayListDetail(
            @PathVariable UUID id) {
        return ResponseEntity.ok(JSendResponse.success(
                playListService.getPlayListDetail(id)));
    }

    @PostMapping
    public ResponseEntity<JSendResponse<PlayListCardResponse>> createPlayList(
            @Valid @RequestBody PlayListRequest request) {
        PlayListCardResponse created = playListService.createPlayList(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(JSendResponse.success(created));
    }

    @PutMapping("/{id}")
    public ResponseEntity<JSendResponse<PlayListCardResponse>> updatePlayList(
            @PathVariable UUID id,
            @Valid @RequestBody PlayListRequest request) {
        return ResponseEntity.ok(JSendResponse.success(
                playListService.updatePlayList(id, request)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<JSendResponse<String>> deletePlayList(@PathVariable UUID id) {
        playListService.deletePlayList(id);
        return ResponseEntity.ok(JSendResponse.success(
                "Playlist eliminada correctamente."));
    }

    @PostMapping("/{playListId}/songs/{songId}")
    public ResponseEntity<JSendResponse<String>> addSongToPlayList(
            @PathVariable UUID playListId,
            @PathVariable UUID songId) {
        playListService.addSongToPlayList(playListId, songId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(JSendResponse.success("Canción agregada a la playlist."));
    }

    @DeleteMapping("/{playListId}/songs/{songId}")
    public ResponseEntity<JSendResponse<String>> removeSongFromPlayList(
            @PathVariable UUID playListId,
            @PathVariable UUID songId) {
        playListService.removeSongFromPlayList(playListId, songId);
        return ResponseEntity.ok(JSendResponse.success(
                "Canción eliminada de la playlist."));
    }

    @PutMapping("/{playListId}/songs/reorder")
    public ResponseEntity<JSendResponse<String>> reorderPlayListSongs(
            @PathVariable UUID playListId,
            @Valid @RequestBody PlayListReorderRequest request) {
        playListService.reorderPlayListSongs(playListId, request);
        return ResponseEntity.ok(JSendResponse.success(
                "Orden de la playlist actualizado correctamente."));
    }

    @GetMapping("/{id}/download-zip")
    public ResponseEntity<byte[]> downloadPlayListAsZip(@PathVariable UUID id) throws java.io.IOException {
        PlayListZipDownloadResponse zipData = playListService.downloadPlayListAsZip(id);
        java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
        zipData.getStreamBody().writeTo(baos);
        byte[] bytes = baos.toByteArray();

        ContentDisposition contentDisposition = ContentDisposition.attachment()
                .filename(zipData.getFileName(), StandardCharsets.UTF_8)
                .build();

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, contentDisposition.toString())
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .contentLength(bytes.length)
                .body(bytes);
    }
}
