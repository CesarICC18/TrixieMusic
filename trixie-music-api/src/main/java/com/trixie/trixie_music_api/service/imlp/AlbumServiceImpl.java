package com.trixie.trixie_music_api.service.imlp;

import com.trixie.trixie_music_api.dto.request.AlbumArtistFilterRequest;
import com.trixie.trixie_music_api.dto.request.AlbumRequest;
import com.trixie.trixie_music_api.dto.response.AlbumAdminResponse;
import com.trixie.trixie_music_api.dto.response.AlbumCardResponse;
import com.trixie.trixie_music_api.dto.response.AlbumSelectResponse;
import com.trixie.trixie_music_api.model.Album;
import com.trixie.trixie_music_api.model.Artist;
import com.trixie.trixie_music_api.model.Category;
import com.trixie.trixie_music_api.annotation.Auditar;
import com.trixie.trixie_music_api.model.enums.AuditAction;
import com.trixie.trixie_music_api.model.enums.AuditEntity;
import com.trixie.trixie_music_api.model.User;
import com.trixie.trixie_music_api.repository.AlbumRepository;
import com.trixie.trixie_music_api.repository.ArtistRepository;
import com.trixie.trixie_music_api.repository.CategoryRepository;
import com.trixie.trixie_music_api.service.AlbumService;
import com.trixie.trixie_music_api.util.FileStorageUtil;
import com.trixie.trixie_music_api.util.SecurityUtil;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.trixie.trixie_music_api.repository.UserRepository;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AlbumServiceImpl implements AlbumService {

    private final AlbumRepository albumRepository;
    private final ArtistRepository artistRepository;
    private final CategoryRepository categoryRepository;
    private final FileStorageUtil fileStorageUtil;
    private final SecurityUtil securityUtil;
    private final UserRepository userRepository;

    @Override
    @Transactional
    @Auditar(action = AuditAction.CREATE, entity = AuditEntity.ALBUM, detail = "Creación de álbum")
    public AlbumAdminResponse createAlbum(AlbumRequest request) {
        if (request.getCover() == null || request.getCover().isEmpty()) {
            throw new IllegalArgumentException("La carátula del álbum es obligatoria");
        }

        String cleanName = request.getName().trim();

        Artist artist = artistRepository.findById(request.getArtistId())
                .orElseThrow(() -> new EntityNotFoundException("Artista no encontrado"));

        if (albumRepository.existsByNameIgnoreCaseAndArtistId(cleanName, artist.getId())) {
            throw new IllegalArgumentException("Este artista ya tiene un álbum con ese nombre");
        }

        Set<Category> categories = resolveCategories(request.getCategoryIds());

        String coverRoute = fileStorageUtil.saveImage(request.getCover(), FileStorageUtil.ImageFolder.ALBUMS);

        Album album = Album.builder()
                .name(cleanName)
                .coverRoute(coverRoute)
                .artist(artist)
                .categories(categories)
                .active(true)
                .build();

        return mapToAdminResponse(albumRepository.save(album));
    }

    @Override
    @Transactional
    @Auditar(action = AuditAction.UPDATE, entity = AuditEntity.ALBUM, detail = "Actualización de álbum")
    public AlbumAdminResponse updateAlbum(UUID id, AlbumRequest request) {
        Album album = albumRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Álbum no encontrado"));

        String cleanName = request.getName().trim();

        Artist artist = artistRepository.findById(request.getArtistId())
                .orElseThrow(() -> new EntityNotFoundException("Artista no encontrado"));

        if (albumRepository.existsByNameIgnoreCaseAndArtistIdAndIdNot(cleanName, artist.getId(), id)) {
            throw new IllegalArgumentException("Este artista ya tiene otro álbum con ese nombre");
        }

        Set<Category> categories = resolveCategories(request.getCategoryIds());

        album.setName(cleanName);
        album.setArtist(artist);
        album.setCategories(categories);

        // Si envió una carátula nueva, eliminar la anterior del disco y guardar la nueva
        if (request.getCover() != null && !request.getCover().isEmpty()) {
            fileStorageUtil.deleteImage(album.getCoverRoute());
            String newCoverRoute = fileStorageUtil.saveImage(request.getCover(), FileStorageUtil.ImageFolder.ALBUMS);
            album.setCoverRoute(newCoverRoute);
        }

        return mapToAdminResponse(albumRepository.save(album));
    }

    @Override
    @Transactional
    @Auditar(action = AuditAction.UPDATE, entity = AuditEntity.ALBUM, detail = "Cambio de estado (activo/inactivo) de álbum")
    public void toggleAlbumStatus(UUID id) {
        Album album = albumRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Álbum no encontrado"));

        album.setActive(!Boolean.TRUE.equals(album.getActive()));
        albumRepository.save(album);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AlbumAdminResponse> getAlbumsByArtistAdmin(UUID artistId, AlbumArtistFilterRequest filter) {
        if (!artistRepository.existsById(artistId)) {
            throw new EntityNotFoundException("Artista no encontrado");
        }

        AlbumArtistFilterRequest f = (filter != null) ? filter : new AlbumArtistFilterRequest();
        Pageable pageable = PageRequest.of(Math.max(f.getPage(), 0), 5);
        String cleanSearch = (f.getSearch() != null && !f.getSearch().isBlank()) ? f.getSearch().trim() : null;

        boolean hasCategories = f.getCategoryIds() != null && !f.getCategoryIds().isEmpty();
        List<UUID> categoryIds = hasCategories ? f.getCategoryIds() : List.of(UUID.randomUUID());

        return albumRepository.findAdminAlbumsByArtistWithFilters(
                        artistId, f.getActive(), cleanSearch, hasCategories, categoryIds, pageable)
                .map(this::mapToAdminResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AlbumCardResponse> getAlbumsByArtistPublic(UUID artistId, AlbumArtistFilterRequest filter) {
        if (!artistRepository.existsById(artistId)) {
            throw new EntityNotFoundException("Artista no encontrado");
        }

        AlbumArtistFilterRequest f = (filter != null) ? filter : new AlbumArtistFilterRequest();
        Pageable pageable = PageRequest.of(Math.max(f.getPage(), 0), 5);
        String cleanSearch = (f.getSearch() != null && !f.getSearch().isBlank()) ? f.getSearch().trim() : null;

        boolean hasCategories = f.getCategoryIds() != null && !f.getCategoryIds().isEmpty();
        List<UUID> categoryIds = hasCategories ? f.getCategoryIds() : List.of(UUID.randomUUID());

        Set<UUID> favoriteAlbumIds = securityUtil.getAuthenticatedUserOptional()
                .map(user -> user.getFavouriteAlbums().stream().map(album -> album.getId()).collect(Collectors.toSet()))
                .orElse(Set.of());

        return albumRepository.findPublicAlbumsByArtistWithFilters(
                        artistId, cleanSearch, hasCategories, categoryIds, pageable)
                .map(album -> mapToCardResponse(album, favoriteAlbumIds));
    }

    @Override
    @Transactional
    public boolean toggleFavoriteAlbum(UUID id) {
        Album album = albumRepository.findByIdAndActiveTrue(id)
                .orElseThrow(() -> new EntityNotFoundException("Álbum no encontrado"));

        User currentUser = securityUtil.getAuthenticatedUser();

        boolean removed = currentUser.getFavouriteAlbums()
                .removeIf(fav -> fav.getId().equals(id));

        if (removed) {
            userRepository.save(currentUser);
            return false;
        }

        currentUser.getFavouriteAlbums().add(album);
        userRepository.save(currentUser);
        return true;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AlbumCardResponse> searchPublicAlbums(String query, int page) {
        Pageable pageable = PageRequest.of(Math.max(page, 0), 5);
        String cleanSearch = (query != null && !query.isBlank()) ? query.trim() : null;

        Set<UUID> favoriteAlbumIds = securityUtil.getAuthenticatedUserOptional()
                .map(user -> user.getFavouriteAlbums().stream().map(album -> album.getId()).collect(Collectors.toSet()))
                .orElse(Set.of());

        return albumRepository.searchActiveAlbums(cleanSearch, pageable)
                .map(album -> mapToCardResponse(album, favoriteAlbumIds));
    }

    @Override
    @Transactional(readOnly = true)
    public List<AlbumSelectResponse> autocompleteAlbumsByArtist(UUID artistId, String query) {
        String cleanSearch = (query != null && !query.isBlank()) ? query.trim() : null;
        
        return albumRepository.findActiveByArtistForAutocomplete(artistId, cleanSearch, PageRequest.of(0, 10));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AlbumCardResponse> getMyFavoriteAlbums(int page) {
        User currentUser = securityUtil.getAuthenticatedUser();

        Pageable pageable = PageRequest.of(Math.max(page, 0), 3);

        return albumRepository.findFavoriteAlbumsByUserId(currentUser.getId(), pageable)
                .map(album -> mapToCardResponse(album, Set.of(album.getId())));
    }

    private Set<Category> resolveCategories(Set<UUID> categoryIds) {
        List<Category> foundCategories = categoryRepository.findAllById(categoryIds);
        if (foundCategories.size() != categoryIds.size()) {
            throw new IllegalArgumentException("Una o más categorías seleccionadas no existen");
        }
        return new HashSet<>(foundCategories);
    }

    private AlbumAdminResponse mapToAdminResponse(Album album) {
        List<AlbumAdminResponse.CategoryItem> categoryItems = album.getCategories().stream()
                .map(cat -> AlbumAdminResponse.CategoryItem.builder()
                        .id(cat.getId())
                        .name(cat.getName())
                        .build())
                .toList();

        return AlbumAdminResponse.builder()
                .id(album.getId())
                .name(album.getName())
                .coverRoute(album.getCoverRoute())
                .active(album.getActive())
                .categories(categoryItems)
                .build();
    }

    private AlbumCardResponse mapToCardResponse(Album album, Set<UUID> favoriteAlbumIds) {
        List<String> categoryNames = album.getCategories().stream()
                .map(cat -> cat.getName())
                .toList();

        return AlbumCardResponse.builder()
                .id(album.getId())
                .name(album.getName())
                .coverRoute(album.getCoverRoute())
                .artistId(album.getArtist().getId())
                .artistName(album.getArtist().getName())
                .isFavorite(favoriteAlbumIds.contains(album.getId()))
                .categories(categoryNames)
                .build();
    }
}