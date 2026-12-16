package com.trixie.trixie_music_api.controller;

import com.trixie.trixie_music_api.annotation.Auditar;
import com.trixie.trixie_music_api.dto.request.SongArtistFilterRequest;
import com.trixie.trixie_music_api.dto.request.SongRequest;
import com.trixie.trixie_music_api.dto.request.SongUpdateRequest;
import com.trixie.trixie_music_api.dto.response.SongAdminDetailResponse;
import com.trixie.trixie_music_api.dto.response.SongAdminItemResponse;
import com.trixie.trixie_music_api.dto.response.SongCardResponse;
import com.trixie.trixie_music_api.dto.response.SongDownloadResponse;
import com.trixie.trixie_music_api.dto.response.SongSelectResponse;
import com.trixie.trixie_music_api.model.enums.AuditAction;
import com.trixie.trixie_music_api.model.enums.AuditEntity;
import com.trixie.trixie_music_api.service.SongService;
import com.trixie.trixie_music_api.util.JSendResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.ResourceRegion;
import org.springframework.data.domain.Page;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpRange;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/songs")
@RequiredArgsConstructor
public class SongController {

    private final SongService songService;

    private static final long CHUNK_SIZE = 1024 * 1024;

    @GetMapping("/search")
    public ResponseEntity<JSendResponse<Page<SongCardResponse>>> searchPublicSongs(
            @RequestParam(required = false) String query,
            @RequestParam(defaultValue = "0") int page) {
        return ResponseEntity.ok(JSendResponse.success(
                songService.searchPublicSongs(query, page)));
    }

    @GetMapping("/autocomplete")
    public ResponseEntity<JSendResponse<List<SongSelectResponse>>> autocompleteSongs(
            @RequestParam(required = false) String query) {
        return ResponseEntity.ok(JSendResponse.success(
                songService.autocompleteSongs(query)));
    }

    @GetMapping("/album/{albumId}")
    public ResponseEntity<JSendResponse<List<SongCardResponse>>> getSongsByAlbumPublic(
            @PathVariable UUID albumId) {
        return ResponseEntity.ok(JSendResponse.success(
                songService.getSongsByAlbumPublic(albumId)));
    }

    @GetMapping("/artist/{artistId}/singles")
    public ResponseEntity<JSendResponse<Page<SongCardResponse>>> getSinglesByArtistPublic(
            @PathVariable UUID artistId,
            @ModelAttribute SongArtistFilterRequest filter) {
        return ResponseEntity.ok(JSendResponse.success(
                songService.getSinglesByArtistPublic(artistId, filter)));
    }

    @PostMapping("/{id}/like")
    public ResponseEntity<JSendResponse<Boolean>> toggleLikeSong(@PathVariable UUID id) {
        boolean isLiked = songService.toggleLikeSong(id);
        return ResponseEntity.ok(JSendResponse.success(isLiked));
    }

    @GetMapping("/{id}/stream")
    public ResponseEntity<ResourceRegion> streamSong(
            @PathVariable UUID id,
            @RequestHeader HttpHeaders headers) throws IOException {
        Resource audioResource = songService.getSongResourceForStreaming(id);
        ResourceRegion region = buildResourceRegion(audioResource, headers);

        return ResponseEntity.status(HttpStatus.PARTIAL_CONTENT)
                .contentType(MediaType.parseMediaType("audio/mpeg"))
                .body(region);
    }

    @GetMapping("/{id}/download")
    public ResponseEntity<Resource> downloadSong(@PathVariable UUID id) {
        SongDownloadResponse download = songService.getSongForDownload(id);

        ContentDisposition contentDisposition = ContentDisposition.attachment()
                .filename(download.getFileName(), StandardCharsets.UTF_8)
                .build();

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, contentDisposition.toString())
                .contentType(MediaType.parseMediaType("audio/mpeg"))
                .contentLength(download.getContentLength())
                .body(download.getResource());
    }

    @GetMapping("/admin/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<JSendResponse<SongAdminDetailResponse>> getSongAdminDetail(
            @PathVariable UUID id) {
        return ResponseEntity.ok(JSendResponse.success(
                songService.getSongAdminDetail(id)));
    }

    @GetMapping("/admin/album/{albumId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<JSendResponse<List<SongAdminItemResponse>>> getSongsByAlbumAdmin(
            @PathVariable UUID albumId) {
        return ResponseEntity.ok(JSendResponse.success(
                songService.getSongsByAlbumAdmin(albumId)));
    }

    @GetMapping("/admin/artist/{artistId}/singles")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<JSendResponse<Page<SongAdminItemResponse>>> getSinglesByArtistAdmin(
            @PathVariable UUID artistId,
            @ModelAttribute SongArtistFilterRequest filter) {
        return ResponseEntity.ok(JSendResponse.success(
                songService.getSinglesByArtistAdmin(artistId, filter)));
    }

    @PostMapping(value = "/admin", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('ADMIN')")
    @Auditar(action = AuditAction.CREATE, entity = AuditEntity.SONG, detail = "Canción subida")
    public ResponseEntity<JSendResponse<SongAdminDetailResponse>> createSong(
            @Valid @ModelAttribute SongRequest request) {
        SongAdminDetailResponse created = songService.createSong(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(JSendResponse.success(created));
    }

    @PutMapping(value = "/admin/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('ADMIN')")
    @Auditar(action = AuditAction.UPDATE, entity = AuditEntity.SONG, detail = "Canción actualizada")
    public ResponseEntity<JSendResponse<SongAdminDetailResponse>> updateSong(
            @PathVariable UUID id,
            @Valid @ModelAttribute SongUpdateRequest request) {
        return ResponseEntity.ok(JSendResponse.success(
                songService.updateSong(id, request)));
    }

    @PatchMapping("/admin/{id}/toggle-status")
    @PreAuthorize("hasRole('ADMIN')")
    @Auditar(action = AuditAction.UPDATE, entity = AuditEntity.SONG, detail = "Estado de canción cambiado")
    public ResponseEntity<JSendResponse<String>> toggleSongStatus(@PathVariable UUID id) {
        songService.toggleSongStatus(id);
        return ResponseEntity.ok(JSendResponse.success(
                "Estado de la canción actualizado correctamente."));
    }

    @DeleteMapping("/admin/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Auditar(action = AuditAction.DELETE, entity = AuditEntity.SONG, detail = "Canción eliminada definitivamente")
    public ResponseEntity<JSendResponse<String>> deleteSong(@PathVariable UUID id) {
        songService.deleteSong(id);
        return ResponseEntity.ok(JSendResponse.success(
                "Canción eliminada definitivamente del sistema."));
    }

    @PatchMapping("/admin/{songId}/assign-album/{albumId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Auditar(action = AuditAction.UPDATE, entity = AuditEntity.SONG, detail = "Canción vinculada a álbum")
    public ResponseEntity<JSendResponse<String>> assignSongToAlbum(
            @PathVariable UUID songId,
            @PathVariable UUID albumId) {
        songService.assignSongToAlbum(songId, albumId);
        return ResponseEntity.ok(JSendResponse.success(
                "Canción vinculada al álbum correctamente."));
    }

    @PatchMapping("/admin/{songId}/remove-album")
    @PreAuthorize("hasRole('ADMIN')")
    @Auditar(action = AuditAction.UPDATE, entity = AuditEntity.SONG, detail = "Canción desvinculada de álbum")
    public ResponseEntity<JSendResponse<String>> removeSongFromAlbum(@PathVariable UUID songId) {
        songService.removeSongFromAlbum(songId);
        return ResponseEntity.ok(JSendResponse.success(
                "Canción desvinculada del álbum (ahora es Single)."));
    }

    private ResourceRegion buildResourceRegion(Resource resource, HttpHeaders headers) throws IOException {
        long contentLength = resource.contentLength();
        List<HttpRange> ranges = headers.getRange();

        if (!ranges.isEmpty()) {
            HttpRange range = ranges.get(0);
            long start = range.getRangeStart(contentLength);
            long end = range.getRangeEnd(contentLength);
            long rangeLength = Math.min(CHUNK_SIZE, end - start + 1);
            return new ResourceRegion(resource, start, rangeLength);
        }

        long rangeLength = Math.min(CHUNK_SIZE, contentLength);
        return new ResourceRegion(resource, 0, rangeLength);
    }
}
