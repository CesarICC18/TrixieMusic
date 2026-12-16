package com.trixie.trixie_music_api.controller;

import com.trixie.trixie_music_api.annotation.Auditar;
import com.trixie.trixie_music_api.dto.request.ArtistFilterRequest;
import com.trixie.trixie_music_api.dto.request.ArtistRequest;
import com.trixie.trixie_music_api.dto.response.ArtistAdminResponse;
import com.trixie.trixie_music_api.dto.response.ArtistCardResponse;
import com.trixie.trixie_music_api.dto.response.ArtistPublicHeaderResponse;
import com.trixie.trixie_music_api.dto.response.ArtistSelectResponse;
import com.trixie.trixie_music_api.model.enums.AuditAction;
import com.trixie.trixie_music_api.model.enums.AuditEntity;
import com.trixie.trixie_music_api.service.ArtistService;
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
@RequestMapping("/api/artists")
@RequiredArgsConstructor
public class ArtistController {

    private final ArtistService artistService;

    @GetMapping("/search")
    public ResponseEntity<JSendResponse<Page<ArtistCardResponse>>> searchPublicArtists(
            @RequestParam(required = false) String query,
            @RequestParam(defaultValue = "0") int page) {
        return ResponseEntity.ok(JSendResponse.success(
                artistService.searchPublicArtists(query, page)));
    }

    @GetMapping("/autocomplete")
    public ResponseEntity<JSendResponse<List<ArtistSelectResponse>>> autocompleteArtists(
            @RequestParam(required = false) String query) {
        return ResponseEntity.ok(JSendResponse.success(
                artistService.autocompleteArtists(query)));
    }

    @GetMapping("/favorites")
    public ResponseEntity<JSendResponse<Page<ArtistCardResponse>>> getMyFavoriteArtists(
            @RequestParam(defaultValue = "0") int page) {
        return ResponseEntity.ok(JSendResponse.success(
                artistService.getMyFavoriteArtists(page)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<JSendResponse<ArtistPublicHeaderResponse>> getArtistPublicHeader(
            @PathVariable UUID id) {
        return ResponseEntity.ok(JSendResponse.success(
                artistService.getArtistPublicHeader(id)));
    }

    @PostMapping("/{id}/favorite")
    public ResponseEntity<JSendResponse<Boolean>> toggleFavoriteArtist(@PathVariable UUID id) {
        boolean isFavorite = artistService.toggleFavoriteArtist(id);
        return ResponseEntity.ok(JSendResponse.success(isFavorite));
    }

    @GetMapping("/admin")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<JSendResponse<Page<ArtistAdminResponse>>> getAllArtistsAdmin(
            @ModelAttribute ArtistFilterRequest filter) {
        return ResponseEntity.ok(JSendResponse.success(
                artistService.getAllArtistsAdmin(filter)));
    }

    @GetMapping("/admin/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<JSendResponse<ArtistAdminResponse>> getArtistAdminHeader(
            @PathVariable UUID id) {
        return ResponseEntity.ok(JSendResponse.success(
                artistService.getArtistAdminHeader(id)));
    }

    @PostMapping(value = "/admin", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('ADMIN')")
    @Auditar(action = AuditAction.CREATE, entity = AuditEntity.ARTIST, detail = "Artista creado")
    public ResponseEntity<JSendResponse<ArtistAdminResponse>> createArtist(
            @Valid @ModelAttribute ArtistRequest request) {
        ArtistAdminResponse created = artistService.createArtist(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(JSendResponse.success(created));
    }

    @PutMapping(value = "/admin/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('ADMIN')")
    @Auditar(action = AuditAction.UPDATE, entity = AuditEntity.ARTIST, detail = "Artista actualizado")
    public ResponseEntity<JSendResponse<ArtistAdminResponse>> updateArtist(
            @PathVariable UUID id,
            @Valid @ModelAttribute ArtistRequest request) {
        return ResponseEntity.ok(JSendResponse.success(
                artistService.updateArtist(id, request)));
    }

    @PatchMapping("/admin/{id}/toggle-status")
    @PreAuthorize("hasRole('ADMIN')")
    @Auditar(action = AuditAction.UPDATE, entity = AuditEntity.ARTIST, detail = "Estado de artista cambiado")
    public ResponseEntity<JSendResponse<String>> toggleArtistStatus(@PathVariable UUID id) {
        artistService.toggleArtistStatus(id);
        return ResponseEntity.ok(JSendResponse.success(
                "Estado del artista actualizado correctamente."));
    }
}
