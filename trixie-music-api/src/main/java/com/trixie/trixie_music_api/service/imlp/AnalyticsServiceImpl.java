package com.trixie.trixie_music_api.service.imlp;

import com.trixie.trixie_music_api.dto.response.AdminDashboardStatsResponse;
import com.trixie.trixie_music_api.dto.response.UserPersonalStatsResponse;
import com.trixie.trixie_music_api.model.Song;
import com.trixie.trixie_music_api.model.User;
import com.trixie.trixie_music_api.repository.AlbumRepository;
import com.trixie.trixie_music_api.repository.ArtistRepository;
import com.trixie.trixie_music_api.repository.CategoryRepository;
import com.trixie.trixie_music_api.repository.PlayListRepository;
import com.trixie.trixie_music_api.repository.PlaybackHistoryRepository;
import com.trixie.trixie_music_api.repository.SongRepository;
import com.trixie.trixie_music_api.repository.UserRepository;
import com.trixie.trixie_music_api.service.AnalyticsService;
import com.trixie.trixie_music_api.util.SecurityUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.trixie.trixie_music_api.dto.response.AdminUserStatsResponse;
import com.trixie.trixie_music_api.dto.response.ZeroPlaySongResponse;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.io.File;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AnalyticsServiceImpl implements AnalyticsService {

    private final PlaybackHistoryRepository playbackHistoryRepository;
    private final SongRepository songRepository;
    private final UserRepository userRepository;
    private final ArtistRepository artistRepository;
    private final AlbumRepository albumRepository;
    private final CategoryRepository categoryRepository;
    private final PlayListRepository playListRepository;
    private final SecurityUtil securityUtil;

    @Value("${app.storage.audio-dir}")
    private String audioDir;

    @Override
    @Transactional(readOnly = true)
    public UserPersonalStatsResponse getMyPersonalStats() {
        User currentUser = securityUtil.getAuthenticatedUser();
        UUID userId = currentUser.getId();

        long totalPlays = playbackHistoryRepository.sumTotalPlaysByUserId(userId);
        long uniqueSongsPlayed = playbackHistoryRepository.countByUserId(userId);
        long likedSongsCount = songRepository.findLikedSongIdsByUserId(userId).size();

        List<UserPersonalStatsResponse.TopSongStat> topSongs = buildUserTopSongs(userId, 5);
        List<UserPersonalStatsResponse.TopCategoryStat> topCategories = buildUserTopCategories(userId, 5);

        List<UserPersonalStatsResponse.TopArtistStat> topArtists = playbackHistoryRepository
                .findTopArtistsByUserId(userId, PageRequest.of(0, 5))
                .stream()
                .map(row -> UserPersonalStatsResponse.TopArtistStat.builder()
                        .artistId((UUID) row[0])
                        .name((String) row[1])
                        .imageRoute((String) row[2])
                        .totalPlays(((Number) row[3]).longValue())
                        .build())
                .toList();

        return UserPersonalStatsResponse.builder()
                .totalPlays(totalPlays)
                .uniqueSongsPlayed(uniqueSongsPlayed)
                .likedSongsCount(likedSongsCount)
                .topSongs(topSongs)
                .topArtists(topArtists)
                .topCategories(topCategories)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public AdminDashboardStatsResponse getSystemDashboardStats() {
        // 1. Conteos de entidades activas
        long activeUsers = userRepository.countByActiveTrue();
        long activeArtists = artistRepository.countByActiveTrue();
        long activeAlbums = albumRepository.countByActiveTrue();
        long activeSongs = songRepository.countByActiveTrue();

        // 2. Tamaño del catálogo en MB y espacio físico real del disco configurado
        double catalogMb = roundTwoDecimals(songRepository.sumTotalCatalogFileSizeMb());
        File storageDisk = Paths.get(audioDir).toFile();
        double totalGb = bytesToGb(storageDisk.getTotalSpace());
        double freeGb = bytesToGb(storageDisk.getUsableSpace());
        double usedGb = roundTwoDecimals(Math.max(totalGb - freeGb, 0.0));

        // 3. Top 10 canciones globales más escuchadas
        List<AdminDashboardStatsResponse.GlobalTopSongItem> top10Songs = songRepository
                .findTopGlobalSongs(PageRequest.of(0, 10))
                .stream()
                .map(song -> AdminDashboardStatsResponse.GlobalTopSongItem.builder()
                        .songId(song.getId())
                        .name(song.getName())
                        .artistName(song.getArtist().getName())
                        .coverRoute(resolveEffectiveCover(song))
                        .playCount(song.getPlayCount())
                        .build())
                .toList();

        // 4. Distribución de canciones y reproducciones por género
        List<AdminDashboardStatsResponse.CategoryDistributionItem> categoryDistribution = categoryRepository
                .findCategoryStatsDistribution()
                .stream()
                .map(row -> AdminDashboardStatsResponse.CategoryDistributionItem.builder()
                        .categoryId((UUID) row[0])
                        .categoryName((String) row[1])
                        .songCount(((Number) row[2]).longValue())
                        .totalPlays(((Number) row[3]).longValue())
                        .build())
                .toList();

        return AdminDashboardStatsResponse.builder()
                .totalActiveUsers(activeUsers)
                .totalActiveArtists(activeArtists)
                .totalActiveAlbums(activeAlbums)
                .totalActiveSongs(activeSongs)
                .catalogAudioSizeMb(catalogMb)
                .diskTotalGb(totalGb)
                .diskUsedGb(usedGb)
                .diskFreeGb(freeGb)
                .top10Songs(top10Songs)
                .categoryDistribution(categoryDistribution)
                .build();
    }

        @Override
    @Transactional(readOnly = true)
    public Page<ZeroPlaySongResponse> getZeroPlaySongs(int page) {
        // Paginación fija de 5 en 5
        Pageable pageable = PageRequest.of(Math.max(page, 0), 5);

        return songRepository.findZeroPlaySongs(pageable)
                .map(song -> ZeroPlaySongResponse.builder()
                        .songId(song.getId())
                        .name(song.getName())
                        .artistName(song.getArtist().getName())
                        .albumName(song.getAlbum() != null ? song.getAlbum().getName() : null)
                        .fileSizeMb(song.getFileSize())
                        .active(song.getActive())
                        .build());
    }

    @Override
    @Transactional(readOnly = true)
    public AdminUserStatsResponse getUserConsumptionDetail(UUID userId) {
        User targetUser = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("Usuario no encontrado"));

        long totalPlays = playbackHistoryRepository.sumTotalPlaysByUserId(userId);
        long customPlayListsCount = playListRepository.countByUserIdAndIsFavoritesFalse(userId);
        long likedSongsCount = songRepository.findLikedSongIdsByUserId(userId).size();

        List<UserPersonalStatsResponse.TopSongStat> topSongs = buildUserTopSongs(userId, 5);
        List<UserPersonalStatsResponse.TopCategoryStat> topCategories = buildUserTopCategories(userId, 3);

        return AdminUserStatsResponse.builder()
                .userId(targetUser.getId())
                .username(targetUser.getUsername())
                .email(targetUser.getEmail())
                .totalPlays(totalPlays)
                .customPlayListsCount(customPlayListsCount)
                .likedSongsCount(likedSongsCount)
                .topSongs(topSongs)
                .topCategories(topCategories)
                .build();
    }

    private List<UserPersonalStatsResponse.TopSongStat> buildUserTopSongs(UUID userId, int limit) {
        return playbackHistoryRepository
                .findTopSongsByUserId(userId, PageRequest.of(0, limit))
                .stream()
                .map(ph -> {
                    Song song = ph.getSong();
                    return UserPersonalStatsResponse.TopSongStat.builder()
                            .songId(song.getId())
                            .name(song.getName())
                            .artistName(song.getArtist().getName())
                            .coverRoute(resolveEffectiveCover(song))
                            .playCount(ph.getPlayCount())
                            .build();
                })
                .toList();
    }

    private List<UserPersonalStatsResponse.TopCategoryStat> buildUserTopCategories(UUID userId, int limit) {
        return playbackHistoryRepository
                .findTopCategoriesByUserId(userId, PageRequest.of(0, limit))
                .stream()
                .map(row -> UserPersonalStatsResponse.TopCategoryStat.builder()
                        .categoryId((UUID) row[0])
                        .name((String) row[1])
                        .totalPlays(((Number) row[2]).longValue())
                        .build())
                .toList();
    }

    private String resolveEffectiveCover(Song song) {
        if (song.getCoverRoute() != null && !song.getCoverRoute().isBlank()) {
            return song.getCoverRoute();
        }
        return (song.getAlbum() != null) ? song.getAlbum().getCoverRoute() : null;
    }

    private double bytesToGb(long bytes) {
        double gb = bytes / (1024.0 * 1024.0 * 1024.0);
        return roundTwoDecimals(gb);
    }

    private double roundTwoDecimals(double value) {
        return BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP).doubleValue();
    }
}
