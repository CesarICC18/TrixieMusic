package com.trixie.trixie_music_api.service.imlp;

import com.trixie.trixie_music_api.dto.request.ArtistFilterRequest;
import com.trixie.trixie_music_api.dto.request.ArtistRequest;
import com.trixie.trixie_music_api.dto.response.ArtistAdminResponse;
import com.trixie.trixie_music_api.dto.response.ArtistCardResponse;
import com.trixie.trixie_music_api.dto.response.ArtistPublicHeaderResponse;
import com.trixie.trixie_music_api.dto.response.ArtistSelectResponse;
import com.trixie.trixie_music_api.model.Album;
import com.trixie.trixie_music_api.model.Artist;
import com.trixie.trixie_music_api.repository.AlbumRepository;
import com.trixie.trixie_music_api.repository.ArtistRepository;
import com.trixie.trixie_music_api.repository.SongRepository;
import com.trixie.trixie_music_api.repository.UserRepository;
import com.trixie.trixie_music_api.service.ArtistService;
import com.trixie.trixie_music_api.util.FileStorageUtil;
import com.trixie.trixie_music_api.util.SecurityUtil;
import com.trixie.trixie_music_api.model.User;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import com.trixie.trixie_music_api.annotation.Auditar;
import com.trixie.trixie_music_api.model.enums.AuditAction;
import com.trixie.trixie_music_api.model.enums.AuditEntity;
import java.util.stream.Collectors;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ArtistServiceImpl implements ArtistService {

    private final ArtistRepository artistRepository;
    private final FileStorageUtil fileStorageUtil;
    private final SongRepository songRepository;
    private final AlbumRepository albumRepository;
    private final UserRepository userRepository;
    private final SecurityUtil securityUtil;

    @Override
    @Transactional
    @Auditar(action = AuditAction.CREATE, entity = AuditEntity.ARTIST, detail = "Creación de artista")
    public ArtistAdminResponse createArtist(ArtistRequest request) {
        String cleanName = request.getName().trim();

        if (artistRepository.existsByNameIgnoreCase(cleanName)) {
            throw new IllegalArgumentException("Ya existe un artista con ese nombre");
        }

        String imageRoute = fileStorageUtil.saveImage(request.getImage(), FileStorageUtil.ImageFolder.ARTISTS);

        Artist artist = Artist.builder()
                .name(cleanName)
                .pfpRoute(imageRoute)
                .active(true)
                .build();

        return mapToAdminResponse(artistRepository.save(artist));
    }

    @Override
    @Transactional
    @Auditar(action = AuditAction.UPDATE, entity = AuditEntity.ARTIST, detail = "Actualización de artista")
    public ArtistAdminResponse updateArtist(UUID id, ArtistRequest request) {
        Artist artist = artistRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Artista no encontrado"));

        String cleanName = request.getName().trim();

        if (artistRepository.existsByNameIgnoreCaseAndIdNot(cleanName, id)) {
            throw new IllegalArgumentException("Ya existe otro artista con ese nombre");
        }

        artist.setName(cleanName);

        if (request.getImage() != null && !request.getImage().isEmpty()) {
            fileStorageUtil.deleteImage(artist.getPfpRoute());
            String newImageRoute = fileStorageUtil.saveImage(request.getImage(), FileStorageUtil.ImageFolder.ARTISTS);
            artist.setPfpRoute(newImageRoute);
        }

        return mapToAdminResponse(artistRepository.save(artist));
    }

    @Override
    @Transactional
    @Auditar(action = AuditAction.UPDATE, entity = AuditEntity.ARTIST, detail = "Cambio de estado (activo/inactivo) de artista")
    public void toggleArtistStatus(UUID id) {
        Artist artist = artistRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Artista no encontrado"));

        artist.setActive(!Boolean.TRUE.equals(artist.getActive()));
        artistRepository.save(artist);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ArtistAdminResponse> getAllArtistsAdmin(ArtistFilterRequest filter) {
        ArtistFilterRequest f = (filter != null) ? filter : new ArtistFilterRequest();

        Pageable pageable = PageRequest.of(Math.max(f.getPage(), 0), 5);
        String cleanSearch = (f.getSearch() != null && !f.getSearch().isBlank()) ? f.getSearch().trim() : null;

        return artistRepository.findArtistsWithFilters(cleanSearch, f.getActive(), pageable)
                .map(this::mapToAdminResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public ArtistAdminResponse getArtistAdminHeader(UUID id) {
        Artist artist = artistRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Artista no encontrado"));

        return mapToAdminResponse(artist);
    }

    @Override
    @Transactional(readOnly = true)
    public ArtistPublicHeaderResponse getArtistPublicHeader(UUID id) {
        Artist artist = artistRepository.findByIdAndActiveTrue(id)
                .orElseThrow(() -> new EntityNotFoundException("Artista no encontrado"));

        Optional<User> currentUserOpt = securityUtil.getAuthenticatedUserOptional();

        boolean isFavoriteArtist = currentUserOpt
                .map(user -> user.getFavoriteArtists().stream().anyMatch(fav -> fav.getId().equals(id)))
                .orElse(false);

        Set<UUID> favoriteAlbumIds = currentUserOpt
                .map(user -> user.getFavouriteAlbums().stream().map(album -> album.getId()).collect(Collectors.toSet()))
                .orElse(Set.of());

        Set<UUID> likedSongIds = currentUserOpt
                .map(user -> songRepository.findLikedSongIdsByUserId(user.getId()))
                .orElse(Set.of());

        List<ArtistPublicHeaderResponse.TopSongItem> topSongs = songRepository
                .findTopSongsByArtist(id, PageRequest.of(0, 5))
                .stream()
                .map(song -> {
                    String effectiveCover = (song.getCoverRoute() != null && !song.getCoverRoute().isBlank())
                            ? song.getCoverRoute()
                            : (song.getAlbum() != null ? song.getAlbum().getCoverRoute() : null);

                    return ArtistPublicHeaderResponse.TopSongItem.builder()
                            .id(song.getId())
                            .name(song.getName())
                            .coverRoute(effectiveCover)
                            .durationSeconds(song.getDurationInSeconds())
                            .playCount(song.getPlayCount())
                            .isLiked(likedSongIds.contains(song.getId()))
                            .build();
                })
                .toList();

        List<ArtistPublicHeaderResponse.TopAlbumItem> topAlbums = albumRepository
                .findTopAlbumsWithPlayCountByArtist(id, PageRequest.of(0, 5))
                .stream()
                .map(row -> {
                    Album album = (Album) row[0];
                    Long totalPlays = ((Number) row[1]).longValue();

                    return ArtistPublicHeaderResponse.TopAlbumItem.builder()
                            .id(album.getId())
                            .name(album.getName())
                            .coverRoute(album.getCoverRoute())
                            .totalPlays(totalPlays)
                            .isFavorite(favoriteAlbumIds.contains(album.getId()))
                            .build();
                })
                .toList();

        return ArtistPublicHeaderResponse.builder()
                .id(artist.getId())
                .name(artist.getName())
                .imageRoute(artist.getPfpRoute())
                .isFavorite(isFavoriteArtist)
                .topSongs(topSongs)
                .topAlbums(topAlbums)
                .build();
    }

    @Override
    @Transactional
    public boolean toggleFavoriteArtist(UUID id) {
        Artist artist = artistRepository.findByIdAndActiveTrue(id)
                .orElseThrow(() -> new EntityNotFoundException("Artista no encontrado"));

        User currentUser = securityUtil.getAuthenticatedUser();

        boolean removed = currentUser.getFavoriteArtists()
                .removeIf(fav -> fav.getId().equals(id));

        if (removed) {
            userRepository.save(currentUser);
            return false;
        }

        currentUser.getFavoriteArtists().add(artist);
        userRepository.save(currentUser);
        return true;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ArtistCardResponse> searchPublicArtists(String query, int page) {
        Pageable pageable = PageRequest.of(Math.max(page, 0), 5);
        String cleanSearch = (query != null && !query.isBlank()) ? query.trim() : null;

        Set<UUID> favoriteArtistIds = securityUtil.getAuthenticatedUserOptional()
                .map(user -> user.getFavoriteArtists().stream().map(artist -> artist.getId()).collect(Collectors.toSet()))
                .orElse(Set.of());

        return artistRepository.searchActiveArtists(cleanSearch, pageable)
                .map(artist -> ArtistCardResponse.builder()
                        .id(artist.getId())
                        .name(artist.getName())
                        .imageRoute(artist.getPfpRoute())
                        .isFavorite(favoriteArtistIds.contains(artist.getId()))
                        .build());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ArtistSelectResponse> autocompleteArtists(String query) {
        String cleanSearch = (query != null && !query.isBlank()) ? query.trim() : null;
        
        return artistRepository.findActiveForAutocomplete(cleanSearch, PageRequest.of(0, 10));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ArtistCardResponse> getMyFavoriteArtists(int page) {
    User currentUser = securityUtil.getAuthenticatedUser();
        Pageable pageable = PageRequest.of(Math.max(page, 0), 3);

        return artistRepository.findFavoriteArtistsByUserId(currentUser.getId(), pageable)
                .map(artist -> ArtistCardResponse.builder()
                        .id(artist.getId())
                        .name(artist.getName())
                        .imageRoute(artist.getPfpRoute())
                        .isFavorite(true)
                        .build());
    }

    private ArtistAdminResponse mapToAdminResponse(Artist artist) {
        return ArtistAdminResponse.builder()
                .id(artist.getId())
                .name(artist.getName())
                .imageRoute(artist.getPfpRoute())
                .active(artist.getActive())
                .build();
    }
}
