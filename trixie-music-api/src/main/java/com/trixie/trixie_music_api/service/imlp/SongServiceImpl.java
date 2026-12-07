package com.trixie.trixie_music_api.service.imlp;

import com.mpatric.mp3agic.Mp3File;
import com.trixie.trixie_music_api.dto.request.SongRequest;
import com.trixie.trixie_music_api.dto.request.SongUpdateRequest;
import com.trixie.trixie_music_api.dto.response.SongAdminDetailResponse;
import com.trixie.trixie_music_api.model.Album;
import com.trixie.trixie_music_api.model.Artist;
import com.trixie.trixie_music_api.model.Category;
import com.trixie.trixie_music_api.model.Song;
import com.trixie.trixie_music_api.repository.AlbumRepository;
import com.trixie.trixie_music_api.repository.ArtistRepository;
import com.trixie.trixie_music_api.repository.CategoryRepository;
import com.trixie.trixie_music_api.repository.PlayListRepository;
import com.trixie.trixie_music_api.repository.PlayListSongRepository;
import com.trixie.trixie_music_api.repository.PlaybackHistoryRepository;
import com.trixie.trixie_music_api.repository.SongRepository;
import com.trixie.trixie_music_api.service.SongService;
import com.trixie.trixie_music_api.util.FileStorageUtil;
import com.trixie.trixie_music_api.util.SecurityUtil;
import jakarta.persistence.EntityNotFoundException;
import com.trixie.trixie_music_api.dto.response.SongCardResponse;
import com.trixie.trixie_music_api.dto.response.SongDownloadResponse;
import com.trixie.trixie_music_api.dto.response.SongSelectResponse;
import com.trixie.trixie_music_api.model.PlayList;
import com.trixie.trixie_music_api.model.PlayListSong;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import java.net.MalformedURLException;
import com.trixie.trixie_music_api.annotation.Auditar;
import com.trixie.trixie_music_api.model.enums.AuditAction;
import com.trixie.trixie_music_api.model.enums.AuditEntity;
import java.nio.file.Files;
import java.util.Optional;
import com.trixie.trixie_music_api.model.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import com.trixie.trixie_music_api.dto.request.SongArtistFilterRequest;
import com.trixie.trixie_music_api.dto.response.SongAdminItemResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import java.io.InputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SongServiceImpl implements SongService {

    private final SongRepository songRepository;
    private final ArtistRepository artistRepository;
    private final AlbumRepository albumRepository;
    private final CategoryRepository categoryRepository;
    private final PlayListRepository playListRepository;
    private final PlayListSongRepository playListSongRepository;
    private final PlaybackHistoryRepository playbackHistoryRepository;
    private final FileStorageUtil fileStorageUtil;
    private final SecurityUtil securityUtil;

    @Override
    @Transactional
    @Auditar(action = AuditAction.CREATE, entity = AuditEntity.SONG, detail = "Creación de canción")
    public SongAdminDetailResponse createSong(SongRequest request) {
        if (request.getAudioFile() == null || request.getAudioFile().isEmpty()) {
            throw new IllegalArgumentException("El archivo de audio MP3 es obligatorio");
        }

        validateMp3MagicNumbers(request.getAudioFile());

        String cleanName = request.getName().trim();

        Artist artist = artistRepository.findById(request.getArtistId())
                .orElseThrow(() -> new EntityNotFoundException("Artista no encontrado"));

        if (songRepository.existsByNameIgnoreCaseAndArtistId(cleanName, artist.getId())) {
            throw new IllegalArgumentException("Este artista ya tiene una canción con ese nombre");
        }

        Album album = resolveOptionalAlbum(request.getAlbumId(), artist.getId());
        Set<Category> categories = resolveCategories(request.getCategoryIds());

        String audioRoute = fileStorageUtil.saveAudio(request.getAudioFile(), artist.getId());
        int durationSeconds = extractMp3DurationSeconds(audioRoute);
        double fileSizeMb = calculateFileSizeMb(request.getAudioFile().getSize());

        String coverRoute = fileStorageUtil.saveImage(
                request.getCover(), FileStorageUtil.ImageFolder.SONGS, artist.getId());

        Song song = Song.builder()
                .name(cleanName)
                .artist(artist)
                .album(album)
                .categories(categories)
                .songRoute(audioRoute)
                .coverRoute(coverRoute)
                .durationInSeconds(durationSeconds)
                .fileSize(fileSizeMb)
                .playCount(0L)
                .active(true)
                .build();

        return mapToAdminDetail(songRepository.save(song));
    }

    @Override
    @Transactional
    @Auditar(action = AuditAction.UPDATE, entity = AuditEntity.SONG, detail = "Actualización de canción")
    public SongAdminDetailResponse updateSong(UUID id, SongUpdateRequest request) {
        Song song = songRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Canción no encontrada"));

        if (!song.getArtist().getId().equals(request.getArtistId())) {
            throw new IllegalArgumentException("No se puede cambiar el artista de una canción existente");
        }

        String cleanName = request.getName().trim();
        UUID artistId = song.getArtist().getId();

        if (songRepository.existsByNameIgnoreCaseAndArtistIdAndIdNot(cleanName, artistId, id)) {
            throw new IllegalArgumentException("Este artista ya tiene otra canción con ese nombre");
        }

        Album album = resolveOptionalAlbum(request.getAlbumId(), artistId);
        Set<Category> categories = resolveCategories(request.getCategoryIds());

        song.setName(cleanName);
        song.setAlbum(album);
        song.setCategories(categories);

        if (request.getAudioFile() != null && !request.getAudioFile().isEmpty()) {
            validateMp3MagicNumbers(request.getAudioFile());
            fileStorageUtil.deleteAudio(song.getSongRoute());

            String newAudioRoute = fileStorageUtil.saveAudio(request.getAudioFile(), artistId);
            song.setSongRoute(newAudioRoute);
            song.setDurationInSeconds(extractMp3DurationSeconds(newAudioRoute));
            song.setFileSize(calculateFileSizeMb(request.getAudioFile().getSize()));
        }

        if (request.getCover() != null && !request.getCover().isEmpty()) {
            fileStorageUtil.deleteImage(song.getCoverRoute());
            String newCoverRoute = fileStorageUtil.saveImage(
                    request.getCover(), FileStorageUtil.ImageFolder.SONGS, artistId);
            song.setCoverRoute(newCoverRoute);
        }

        return mapToAdminDetail(songRepository.save(song));
    }

    @Override
    @Transactional(readOnly = true)
    public SongAdminDetailResponse getSongAdminDetail(UUID id) {
        Song song = songRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Canción no encontrada"));

        return mapToAdminDetail(song);
    }

    @Override
    @Transactional
    @Auditar(action = AuditAction.UPDATE, entity = AuditEntity.SONG, detail = "Cambio de estado (activo/inactivo) de canción")
    public void toggleSongStatus(UUID id) {
        Song song = songRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Canción no encontrada"));

        song.setActive(!Boolean.TRUE.equals(song.getActive()));
        songRepository.save(song);
    }

    @Override
    @Transactional
    @Auditar(action = AuditAction.DELETE, entity = AuditEntity.SONG, detail = "Eliminación definitiva de canción en cascada")
    public void deleteSong(UUID id) {
        Song song = songRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Canción no encontrada"));

        playListSongRepository.deleteAllBySongId(id);
        playbackHistoryRepository.deleteAllBySongId(id);

        String audioRoute = song.getSongRoute();
        String coverRoute = song.getCoverRoute();

        songRepository.delete(song);

        fileStorageUtil.deleteAudio(audioRoute);
        fileStorageUtil.deleteImage(coverRoute);
    }

    @Override
    @Transactional
    @Auditar(action = AuditAction.UPDATE, entity = AuditEntity.SONG, detail = "Asignación de canción a álbum")
    public void assignSongToAlbum(UUID songId, UUID albumId) {
        Song song = songRepository.findById(songId)
                .orElseThrow(() -> new EntityNotFoundException("Canción no encontrada"));

        Album album = albumRepository.findById(albumId)
                .orElseThrow(() -> new EntityNotFoundException("Álbum no encontrado"));

        if (!album.getArtist().getId().equals(song.getArtist().getId())) {
            throw new IllegalArgumentException("El álbum no pertenece al artista de esta canción");
        }

        song.setAlbum(album);
        songRepository.save(song);
    }

    @Override
    @Transactional
    @Auditar(action = AuditAction.UPDATE, entity = AuditEntity.SONG, detail = "Desvinculación de canción de álbum (paso a Single)")
    public void removeSongFromAlbum(UUID songId) {
        Song song = songRepository.findById(songId)
                .orElseThrow(() -> new EntityNotFoundException("Canción no encontrada"));

        song.setAlbum(null);
        songRepository.save(song);
    }

        @Override
    @Transactional(readOnly = true)
    public List<SongAdminItemResponse> getSongsByAlbumAdmin(UUID albumId) {
        if (!albumRepository.existsById(albumId)) {
            throw new EntityNotFoundException("Álbum no encontrado");
        }

        return songRepository.findAllByAlbumIdAdmin(albumId).stream()
                .map(this::mapToAdminItem)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<SongAdminItemResponse> getSinglesByArtistAdmin(UUID artistId, SongArtistFilterRequest filter) {
        if (!artistRepository.existsById(artistId)) {
            throw new EntityNotFoundException("Artista no encontrado");
        }

        SongArtistFilterRequest f = (filter != null) ? filter : new SongArtistFilterRequest();

        Pageable pageable = PageRequest.of(Math.max(f.getPage(), 0), 5);
        String cleanSearch = (f.getSearch() != null && !f.getSearch().isBlank()) ? f.getSearch().trim() : null;

        boolean hasCategories = f.getCategoryIds() != null && !f.getCategoryIds().isEmpty();
        List<UUID> categoryIds = hasCategories ? f.getCategoryIds() : List.of(UUID.randomUUID());

        return songRepository.findAdminSinglesByArtist(
                        artistId, f.getActive(), cleanSearch, hasCategories, categoryIds, pageable)
                .map(this::mapToAdminItem);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SongCardResponse> getSongsByAlbumPublic(UUID albumId) {
        Album album = albumRepository.findByIdAndActiveTrue(albumId)
                .orElseThrow(() -> new EntityNotFoundException("Álbum no encontrado"));

        if (!Boolean.TRUE.equals(album.getArtist().getActive())) {
            throw new EntityNotFoundException("Álbum no disponible");
        }

        Set<UUID> likedSongIds = securityUtil.getAuthenticatedUserOptional()
            .map(user -> songRepository.findLikedSongIdsByUserId(user.getId()))
            .orElse(Set.of());

        return songRepository.findAllByAlbumIdPublic(albumId).stream()
                .map(song -> mapToSongCard(song, likedSongIds))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<SongCardResponse> getSinglesByArtistPublic(UUID artistId, SongArtistFilterRequest filter) {
        if (artistRepository.findByIdAndActiveTrue(artistId).isEmpty()) {
            throw new EntityNotFoundException("Artista no encontrado");
        }

        SongArtistFilterRequest f = (filter != null) ? filter : new SongArtistFilterRequest();

        Pageable pageable = PageRequest.of(Math.max(f.getPage(), 0), 5);
        String cleanSearch = (f.getSearch() != null && !f.getSearch().isBlank()) ? f.getSearch().trim() : null;

        boolean hasCategories = f.getCategoryIds() != null && !f.getCategoryIds().isEmpty();
        List<UUID> categoryIds = hasCategories ? f.getCategoryIds() : List.of(UUID.randomUUID());

        Set<UUID> likedSongIds = securityUtil.getAuthenticatedUserOptional()
            .map(user -> songRepository.findLikedSongIdsByUserId(user.getId()))
            .orElse(Set.of());

        return songRepository.findPublicSinglesByArtist(
                        artistId, cleanSearch, hasCategories, categoryIds, pageable)
                .map(song -> mapToSongCard(song, likedSongIds));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<SongCardResponse> searchPublicSongs(String query, int page) {
        Pageable pageable = PageRequest.of(Math.max(page, 0), 5);
        String cleanSearch = (query != null && !query.isBlank()) ? query.trim() : null;

        Set<UUID> likedSongIds = securityUtil.getAuthenticatedUserOptional()
                .map(user -> songRepository.findLikedSongIdsByUserId(user.getId()))
                .orElse(Set.of());

        return songRepository.searchActiveSongs(cleanSearch, pageable)
                .map(song -> mapToSongCard(song, likedSongIds));
    }

    @Override
    @Transactional(readOnly = true)
    public List<SongSelectResponse> autocompleteSongs(String query) {
        String cleanSearch = (query != null && !query.isBlank()) ? query.trim() : null;

        return songRepository.findActiveForAutocomplete(cleanSearch, PageRequest.of(0, 10)).stream()
                .map(song -> SongSelectResponse.builder()
                        .id(song.getId())
                        .name(song.getName())
                        .artistName(song.getArtist().getName())
                        .coverRoute(resolveEffectiveCover(song))
                        .build())
                .toList();
    }

    @Override
    @Transactional
    public boolean toggleLikeSong(UUID id) {
        Song song = songRepository.findActiveByIdWithDetails(id)
                .orElseThrow(() -> new EntityNotFoundException("Canción no encontrada"));

        User currentUser = securityUtil.getAuthenticatedUser();

        PlayList favoritesPlaylist = playListRepository.findByUserIdAndIsFavoritesTrue(currentUser.getId())
                .orElseThrow(() -> new EntityNotFoundException("Playlist de favoritos no encontrada para el usuario"));

        Optional<PlayListSong> existingEntry = playListSongRepository
                .findByPlayListIdAndSongId(favoritesPlaylist.getId(), song.getId());

        if (existingEntry.isPresent()) {
            int removedPosition = existingEntry.get().getPosition();
            playListSongRepository.delete(existingEntry.get());
            playListSongRepository.decrementPositionsAfter(favoritesPlaylist.getId(), removedPosition);
            return false;
        }

        int nextPosition = playListSongRepository.countByPlayListId(favoritesPlaylist.getId()) + 1;

        PlayListSong newEntry = PlayListSong.builder()
                .playList(favoritesPlaylist)
                .song(song)
                .position(nextPosition)
                .build();

        playListSongRepository.save(newEntry);
        return true;
    }

    @Override
    @Transactional(readOnly = true)
    public Resource getSongResourceForStreaming(UUID id) {
        Song song = songRepository.findActiveByIdWithDetails(id)
                .orElseThrow(() -> new EntityNotFoundException("Canción no encontrada"));

        return loadAudioAsResource(song.getSongRoute());
    }

    @Override
    @Transactional(readOnly = true)
    public SongDownloadResponse getSongForDownload(UUID id) {
        Song song = songRepository.findActiveByIdWithDetails(id)
                .orElseThrow(() -> new EntityNotFoundException("Canción no encontrada"));

        Resource resource = loadAudioAsResource(song.getSongRoute());

        String rawFileName = song.getArtist().getName() + " - " + song.getName() + ".mp3";
        String safeFileName = rawFileName.replaceAll("[\\\\/:*?\"<>|]", "_");

        long contentLength;
        try {
            contentLength = Files.size(fileStorageUtil.resolveAudioPath(song.getSongRoute()));
        } catch (Exception e) {
            contentLength = 0L;
        }

        return SongDownloadResponse.builder()
                .resource(resource)
                .fileName(safeFileName)
                .contentLength(contentLength)
                .build();
    }

    private Resource loadAudioAsResource(String relativeSongRoute) {
        try {
            Path audioPath = fileStorageUtil.resolveAudioPath(relativeSongRoute);
            Resource resource = new UrlResource(audioPath.toUri());
            if (!resource.exists() || !resource.isReadable()) {
                throw new EntityNotFoundException("El archivo de audio físico no está disponible en el servidor");
            }
            return resource;
        } catch (MalformedURLException e) {
            throw new RuntimeException("Ruta de archivo de audio inválida", e);
        }
    }

    private SongCardResponse mapToSongCard(Song song, Set<UUID> likedSongIds) {
        List<String> categoryNames = song.getCategories().stream()
                .map(cat -> cat.getName())
                .toList();

        return SongCardResponse.builder()
                .id(song.getId())
                .name(song.getName())
                .coverRoute(resolveEffectiveCover(song))
                .durationSeconds(song.getDurationInSeconds())
                .playCount(song.getPlayCount())
                .artistId(song.getArtist().getId())
                .artistName(song.getArtist().getName())
                .albumId(song.getAlbum() != null ? song.getAlbum().getId() : null)
                .albumName(song.getAlbum() != null ? song.getAlbum().getName() : null)
                .isLiked(likedSongIds.contains(song.getId()))
                .categories(categoryNames)
                .build();
    }

    private SongAdminItemResponse mapToAdminItem(Song song) {
        List<String> categoryNames = song.getCategories().stream()
                .map(cat -> cat.getName())
                .toList();

        return SongAdminItemResponse.builder()
                .id(song.getId())
                .name(song.getName())
                .coverRoute(resolveEffectiveCover(song))
                .durationSeconds(song.getDurationInSeconds())
                .fileSizeMb(song.getFileSize())
                .playCount(song.getPlayCount())
                .active(song.getActive())
                .categories(categoryNames)
                .build();
    }

    private String resolveEffectiveCover(Song song) {
        if (song.getCoverRoute() != null && !song.getCoverRoute().isBlank()) {
            return song.getCoverRoute();
        }
        return (song.getAlbum() != null) ? song.getAlbum().getCoverRoute() : null;
    }

    private void validateMp3MagicNumbers(MultipartFile file) {
        try (InputStream is = file.getInputStream()) {
            byte[] header = new byte[3];
            if (is.read(header) < 3) {
                throw new IllegalArgumentException("El archivo de audio está corrupto o vacío");
            }
            
            boolean isId3 = (header[0] == 0x49 && header[1] == 0x44 && header[2] == 0x33);
            boolean isMpegSync = ((header[0] & 0xFF) == 0xFF) && ((header[1] & 0xE0) == 0xE0);

            if (!isId3 && !isMpegSync) {
                throw new IllegalArgumentException("El archivo subido no corresponde a un formato MP3 válido");
            }
        } catch (IllegalArgumentException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("Error al verificar el archivo MP3", e);
        }
    }

    private int extractMp3DurationSeconds(String relativeAudioRoute) {
        try {
            Path audioPath = fileStorageUtil.resolveAudioPath(relativeAudioRoute);
            Mp3File mp3File = new Mp3File(audioPath.toFile());
            return (int) mp3File.getLengthInSeconds();
        } catch (Exception e) {
            throw new IllegalArgumentException("No se pudo leer la duración del archivo MP3");
        }
    }

    private double calculateFileSizeMb(long bytes) {
        double mb = bytes / (1024.0 * 1024.0);
        return BigDecimal.valueOf(mb).setScale(2, RoundingMode.HALF_UP).doubleValue();
    }

    private Album resolveOptionalAlbum(UUID albumId, UUID artistId) {
        if (albumId == null) {
            return null;
        }
        Album album = albumRepository.findById(albumId)
                .orElseThrow(() -> new EntityNotFoundException("Álbum no encontrado"));
        if (!album.getArtist().getId().equals(artistId)) {
            throw new IllegalArgumentException("El álbum seleccionado no pertenece a este artista");
        }
        return album;
    }

    private Set<Category> resolveCategories(Set<UUID> categoryIds) {
        List<Category> found = categoryRepository.findAllById(categoryIds);
        if (found.size() != categoryIds.size()) {
            throw new IllegalArgumentException("Una o más categorías seleccionadas no existen");
        }
        return new HashSet<>(found);
    }

    private SongAdminDetailResponse mapToAdminDetail(Song song) {
        Set<UUID> catIds = song.getCategories().stream()
                .map(cat -> cat.getId())
                .collect(Collectors.toSet());

        return SongAdminDetailResponse.builder()
                .id(song.getId())
                .name(song.getName())
                .artistId(song.getArtist().getId())
                .albumId(song.getAlbum() != null ? song.getAlbum().getId() : null)
                .categoryIds(catIds)
                .coverRoute(song.getCoverRoute())
                .durationSeconds(song.getDurationInSeconds())
                .fileSizeMb(song.getFileSize())
                .active(song.getActive())
                .build();
    }
}
