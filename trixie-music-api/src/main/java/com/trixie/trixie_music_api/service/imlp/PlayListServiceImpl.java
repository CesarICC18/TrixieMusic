package com.trixie.trixie_music_api.service.imlp;

import com.trixie.trixie_music_api.dto.request.PlayListRequest;
import com.trixie.trixie_music_api.dto.response.PlayListCardResponse;
import com.trixie.trixie_music_api.model.PlayList;
import com.trixie.trixie_music_api.model.Song;
import com.trixie.trixie_music_api.model.User;
import com.trixie.trixie_music_api.repository.PlayListRepository;
import com.trixie.trixie_music_api.repository.PlayListSongRepository;
import com.trixie.trixie_music_api.repository.SongRepository;
import com.trixie.trixie_music_api.service.PlayListService;
import com.trixie.trixie_music_api.util.FileStorageUtil;
import com.trixie.trixie_music_api.util.SecurityUtil;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.trixie.trixie_music_api.dto.response.PlayListDetailResponse;
import com.trixie.trixie_music_api.model.PlayListSong;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import com.trixie.trixie_music_api.dto.request.PlayListReorderRequest;
import com.trixie.trixie_music_api.dto.response.PlayListZipDownloadResponse;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import java.util.Set;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PlayListServiceImpl implements PlayListService {

    private final PlayListRepository playListRepository;
    private final PlayListSongRepository playListSongRepository;
    private final SongRepository songRepository;
    private final FileStorageUtil fileStorageUtil;
    private final SecurityUtil securityUtil;

    @Override
    @Transactional
    public PlayListCardResponse createPlayList(PlayListRequest request) {
        User currentUser = securityUtil.getAuthenticatedUser();
        String cleanName = request.getName().trim();

        if (playListRepository.existsByNameIgnoreCaseAndUserId(cleanName, currentUser.getId())) {
            throw new IllegalArgumentException("Ya tienes una playlist con ese nombre");
        }

        PlayList playList = PlayList.builder()
                .name(cleanName)
                .isFavorites(false)
                .user(currentUser)
                .build();

        return mapToCardResponse(playListRepository.save(playList));
    }

    @Override
    @Transactional
    public PlayListCardResponse updatePlayList(UUID id, PlayListRequest request) {
        User currentUser = securityUtil.getAuthenticatedUser();
        PlayList playList = getOwnedPlayList(id, currentUser.getId());

        if (Boolean.TRUE.equals(playList.getIsFavorites())) {
            throw new IllegalArgumentException("No puedes modificar el nombre de tu playlist de favoritos");
        }

        String cleanName = request.getName().trim();

        if (playListRepository.existsByNameIgnoreCaseAndUserIdAndIdNot(cleanName, currentUser.getId(), id)) {
            throw new IllegalArgumentException("Ya tienes otra playlist con ese nombre");
        }

        playList.setName(cleanName);
        return mapToCardResponse(playListRepository.save(playList));
    }

    @Override
    @Transactional
    public void deletePlayList(UUID id) {
        User currentUser = securityUtil.getAuthenticatedUser();
        PlayList playList = getOwnedPlayList(id, currentUser.getId());

        if (Boolean.TRUE.equals(playList.getIsFavorites())) {
            throw new IllegalArgumentException("No puedes eliminar tu playlist de favoritos");
        }

        playListSongRepository.deleteAllByPlayListId(id);
        playListRepository.delete(playList);
    }

        @Override
    @Transactional(readOnly = true)
    public PlayListCardResponse getMyFavoritesPlayListCard() {
        User currentUser = securityUtil.getAuthenticatedUser();

        PlayList favorites = playListRepository.findByUserIdAndIsFavoritesTrue(currentUser.getId())
                .orElseThrow(() -> new EntityNotFoundException("Playlist de favoritos no encontrada"));

        return mapToCardResponse(favorites);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PlayListCardResponse> getMyCustomPlayLists(String search, int page) {
        User currentUser = securityUtil.getAuthenticatedUser();

        Pageable pageable = PageRequest.of(Math.max(page, 0), 3);
        String cleanSearch = (search != null && !search.isBlank()) ? search.trim() : null;

        return playListRepository.findCustomPlayListsByUserId(currentUser.getId(), cleanSearch, pageable)
                .map(this::mapToCardResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public PlayListDetailResponse getPlayListDetail(UUID id) {
        User currentUser = securityUtil.getAuthenticatedUser();

        PlayList playList = getOwnedPlayList(id, currentUser.getId());

        Set<UUID> likedSongIds = songRepository.findLikedSongIdsByUserId(currentUser.getId());

        List<PlayListDetailResponse.PlayListSongItem> songItems = playListSongRepository
                .findActiveSongsOrderedByPosition(playList.getId())
                .stream()
                .map(pls -> mapToPlayListSongItem(pls, likedSongIds))
                .toList();

        return PlayListDetailResponse.builder()
                .id(playList.getId())
                .name(playList.getName())
                .isFavorites(playList.getIsFavorites())
                .songs(songItems)
                .build();
    }

        @Override
    @Transactional
    public void addSongToPlayList(UUID playListId, UUID songId) {
        User currentUser = securityUtil.getAuthenticatedUser();
        PlayList playList = getOwnedPlayList(playListId, currentUser.getId());

        Song song = songRepository.findActiveByIdWithDetails(songId)
                .orElseThrow(() -> new EntityNotFoundException("Canción no encontrada"));

        if (playListSongRepository.existsByPlayListIdAndSongId(playList.getId(), song.getId())) {
            throw new IllegalArgumentException("La canción ya se encuentra en esta playlist");
        }

        int nextPosition = playListSongRepository.countByPlayListId(playList.getId()) + 1;

        PlayListSong entry = PlayListSong.builder()
                .playList(playList)
                .song(song)
                .position(nextPosition)
                .build();

        playListSongRepository.save(entry);
    }

    @Override
    @Transactional
    public void removeSongFromPlayList(UUID playListId, UUID songId) {
        User currentUser = securityUtil.getAuthenticatedUser();
        PlayList playList = getOwnedPlayList(playListId, currentUser.getId());

        PlayListSong entry = playListSongRepository.findByPlayListIdAndSongId(playList.getId(), songId)
                .orElseThrow(() -> new EntityNotFoundException("La canción no pertenece a esta playlist"));

        int removedPosition = entry.getPosition();
        playListSongRepository.delete(entry);

        playListSongRepository.decrementPositionsAfter(playList.getId(), removedPosition);
    }

    @Override
    @Transactional
    public void reorderPlayListSongs(UUID playListId, PlayListReorderRequest request) {
        User currentUser = securityUtil.getAuthenticatedUser();
        PlayList playList = getOwnedPlayList(playListId, currentUser.getId());

        List<PlayListSong> currentEntries = playListSongRepository.findActiveSongsOrderedByPosition(playList.getId());
        List<UUID> orderedSongIds = request.getOrderedSongIds();

        Set<UUID> uniqueIncomingIds = new HashSet<>(orderedSongIds);
        if (uniqueIncomingIds.size() != orderedSongIds.size() || orderedSongIds.size() != currentEntries.size()) {
            throw new IllegalArgumentException("La lista de ordenamiento no coincide con las canciones de la playlist");
        }

        Map<UUID, PlayListSong> entryBySongId = currentEntries.stream()
                .collect(Collectors.toMap(pls -> pls.getSong().getId(), Function.identity()));

        for (int i = 0; i < orderedSongIds.size(); i++) {
            PlayListSong entry = entryBySongId.get(orderedSongIds.get(i));
            if (entry == null) {
                throw new IllegalArgumentException("Una o más canciones no pertenecen a esta playlist");
            }
            entry.setPosition(i + 1);
        }

        playListSongRepository.saveAll(currentEntries);
    }

    @Override
    @Transactional(readOnly = true)
    public PlayListZipDownloadResponse downloadPlayListAsZip(UUID id) {
        User currentUser = securityUtil.getAuthenticatedUser();
        PlayList playList = getOwnedPlayList(id, currentUser.getId());

        List<PlayListSong> entries = playListSongRepository.findActiveSongsOrderedByPosition(playList.getId());
        if (entries.isEmpty()) {
            throw new IllegalArgumentException("La playlist no tiene canciones disponibles para descargar");
        }

        List<ZipSongItem> itemsToZip = entries.stream()
                .map(pls -> {
                    Song song = pls.getSong();
                    String rawName = String.format("%02d - %s - %s.mp3",
                            pls.getPosition(), song.getArtist().getName(), song.getName());
                    String safeName = rawName.replaceAll("[\\\\/:*?\"<>|]", "_");
                    return new ZipSongItem(song.getSongRoute(), safeName);
                })
                .toList();

        String safeZipName = playList.getName().replaceAll("[\\\\/:*?\"<>|]", "_") + ".zip";

        StreamingResponseBody streamBody = outputStream -> {
            Set<String> usedEntryNames = new HashSet<>();
            try (ZipOutputStream zipOut = new ZipOutputStream(outputStream)) {
                for (ZipSongItem item : itemsToZip) {
                    Path audioPath = fileStorageUtil.resolveAudioPath(item.songRoute());
                    if (!Files.exists(audioPath)) {
                        continue;
                    }

                    String entryName = item.fileName();
                    int duplicateCounter = 1;
                    while (!usedEntryNames.add(entryName)) {
                        entryName = item.fileName().replace(".mp3", " (" + duplicateCounter++ + ").mp3");
                    }

                    zipOut.putNextEntry(new ZipEntry(entryName));
                    try (InputStream fileIn = Files.newInputStream(audioPath)) {
                        fileIn.transferTo(zipOut);
                    }
                    zipOut.closeEntry();
                }
                zipOut.finish();
            }
        };

        return PlayListZipDownloadResponse.builder()
                .fileName(safeZipName)
                .streamBody(streamBody)
                .build();
    }

    private record ZipSongItem(String songRoute, String fileName) {}

    private PlayListDetailResponse.PlayListSongItem mapToPlayListSongItem(
            PlayListSong pls, Set<UUID> likedSongIds) {
        Song song = pls.getSong();

        return PlayListDetailResponse.PlayListSongItem.builder()
                .songId(song.getId())
                .name(song.getName())
                .coverRoute(resolveEffectiveCover(song))
                .durationSeconds(song.getDurationInSeconds())
                .position(pls.getPosition())
                .artistId(song.getArtist().getId())
                .artistName(song.getArtist().getName())
                .albumId(song.getAlbum() != null ? song.getAlbum().getId() : null)
                .albumName(song.getAlbum() != null ? song.getAlbum().getName() : null)
                .isLiked(likedSongIds.contains(song.getId()))
                .build();
    }

    private PlayList getOwnedPlayList(UUID playListId, UUID userId) {
        return playListRepository.findByIdAndUserId(playListId, userId)
                .orElseThrow(() -> new EntityNotFoundException("Playlist no encontrada"));
    }

    private PlayListCardResponse mapToCardResponse(PlayList playList) {
        long songCount = playListSongRepository.countActiveSongsByPlayListId(playList.getId());

        List<String> mosaicCovers = playListSongRepository
                .findTopSongsForMosaic(playList.getId(), PageRequest.of(0, 4))
                .stream()
                .map(pls -> resolveEffectiveCover(pls.getSong()))
                .filter(Objects::nonNull)
                .toList();

        return PlayListCardResponse.builder()
                .id(playList.getId())
                .name(playList.getName())
                .isFavorites(playList.getIsFavorites())
                .songCount(songCount)
                .mosaicCovers(mosaicCovers)
                .build();
    }

    private String resolveEffectiveCover(Song song) {
        if (song.getCoverRoute() != null && !song.getCoverRoute().isBlank()) {
            return song.getCoverRoute();
        }
        return (song.getAlbum() != null) ? song.getAlbum().getCoverRoute() : null;
    }
}
