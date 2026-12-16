package com.trixie.trixie_music_api.controller;

import com.trixie.trixie_music_api.annotation.Auditar;
import com.trixie.trixie_music_api.dto.request.AlbumArtistFilterRequest;
import com.trixie.trixie_music_api.dto.request.AlbumRequest;
import com.trixie.trixie_music_api.dto.response.AlbumAdminResponse;
import com.trixie.trixie_music_api.dto.response.AlbumCardResponse;
import com.trixie.trixie_music_api.dto.response.AlbumSelectResponse;
import com.trixie.trixie_music_api.model.enums.AuditAction;
import com.trixie.trixie_music_api.model.enums.AuditEntity;
import com.trixie.trixie_music_api.service.AlbumService;
import com.trixie.trixie_music_api.util.JSendResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/albums")
@RequiredArgsConstructor
public class AlbumController {

    private final AlbumService albumService;

    @GetMapping("/search")
    public ResponseEntity<JSendResponse<Page<AlbumCardResponse>>> searchPublicAlbums(
            @RequestParam(required = false) String query,
            @RequestParam(defaultValue = "0") int page) {
        return ResponseEntity.ok(JSendResponse.success(
                albumService.searchPublicAlbums(query, page)));
    }

    @GetMapping("/favorites")
    public ResponseEntity<JSendResponse<Page<AlbumCardResponse>>> getMyFavoriteAlbums(
            @RequestParam(defaultValue = "0") int page) {
        return ResponseEntity.ok(JSendResponse.success(
                albumService.getMyFavoriteAlbums(page)));
    }

    @GetMapping("/artist/{artistId}")
    public ResponseEntity<JSendResponse<Page<AlbumCardResponse>>> getAlbumsByArtistPublic(
            @PathVariable UUID artistId,
            @ModelAttribute AlbumArtistFilterRequest filter) {
        return ResponseEntity.ok(JSendResponse.success(
                albumService.getAlbumsByArtistPublic(artistId, filter)));
    }

    @GetMapping("/artist/{artistId}/autocomplete")
    public ResponseEntity<JSendResponse<List<AlbumSelectResponse>>> autocompleteAlbumsByArtist(
            @PathVariable UUID artistId,
            @RequestParam(required = false) String query) {
        return ResponseEntity.ok(JSendResponse.success(
                albumService.autocompleteAlbumsByArtist(artistId, query)));
    }

    @PostMapping("/{id}/favorite")
    public ResponseEntity<JSendResponse<Boolean>> toggleFavoriteAlbum(@PathVariable UUID id) {
        boolean isFavorite = albumService.toggleFavoriteAlbum(id);
        return ResponseEntity.ok(JSendResponse.success(isFavorite));
    }

    @GetMapping("/admin/artist/{artistId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<JSendResponse<Page<AlbumAdminResponse>>> getAlbumsByArtistAdmin(
            @PathVariable UUID artistId,
            @ModelAttribute AlbumArtistFilterRequest filter) {
        return ResponseEntity.ok(JSendResponse.success(
                albumService.getAlbumsByArtistAdmin(artistId, filter)));
    }

    @PostMapping(value = "/admin", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('ADMIN')")
    @Auditar(action = AuditAction.CREATE, entity = AuditEntity.ALBUM, detail = "Álbum creado")
    public ResponseEntity<JSendResponse<AlbumAdminResponse>> createAlbum(
            @Valid @ModelAttribute AlbumRequest request) {
        AlbumAdminResponse created = albumService.createAlbum(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(JSendResponse.success(created));
    }

    @PutMapping(value = "/admin/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('ADMIN')")
    @Auditar(action = AuditAction.UPDATE, entity = AuditEntity.ALBUM, detail = "Álbum actualizado")
    public ResponseEntity<JSendResponse<AlbumAdminResponse>> updateAlbum(
            @PathVariable UUID id,
            @Valid @ModelAttribute AlbumRequest request) {
        return ResponseEntity.ok(JSendResponse.success(
                albumService.updateAlbum(id, request)));
    }

    @PatchMapping("/admin/{id}/toggle-status")
    @PreAuthorize("hasRole('ADMIN')")
    @Auditar(action = AuditAction.UPDATE, entity = AuditEntity.ALBUM, detail = "Estado de álbum cambiado")
    public ResponseEntity<JSendResponse<String>> toggleAlbumStatus(@PathVariable UUID id) {
        albumService.toggleAlbumStatus(id);
        return ResponseEntity.ok(JSendResponse.success(
                "Estado del álbum actualizado correctamente."));
    }
}
