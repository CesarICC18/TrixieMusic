package com.trixie.trixie_music_api.service.imlp;

import com.trixie.trixie_music_api.dto.response.RecentlyPlayedResponse;
import com.trixie.trixie_music_api.model.PlaybackHistory;
import com.trixie.trixie_music_api.model.Song;
import com.trixie.trixie_music_api.model.User;
import com.trixie.trixie_music_api.repository.PlaybackHistoryRepository;
import com.trixie.trixie_music_api.repository.SongRepository;
import com.trixie.trixie_music_api.service.PlaybackHistoryService;
import com.trixie.trixie_music_api.util.SecurityUtil;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PlaybackHistoryServiceImpl implements PlaybackHistoryService {

    private final PlaybackHistoryRepository playbackHistoryRepository;
    private final SongRepository songRepository;
    private final SecurityUtil securityUtil;

    @Override
    @Transactional
    public void registerPlay(UUID songId) {
        Song song = songRepository.findActiveByIdWithDetails(songId)
                .orElseThrow(() -> new EntityNotFoundException("Canción no encontrada"));

        User currentUser = securityUtil.getAuthenticatedUser();

        songRepository.incrementPlayCount(song.getId());

        PlaybackHistory history = playbackHistoryRepository
                .findByUserIdAndSongId(currentUser.getId(), song.getId())
                .map(existing -> {
                    long currentCount = (existing.getPlayCount() != null) ? existing.getPlayCount() : 0L;
                    existing.setPlayCount(currentCount + 1L);
                    existing.setLastPlayedAt(LocalDateTime.now());
                    return existing;
                })
                .orElseGet(() -> PlaybackHistory.builder()
                        .user(currentUser)
                        .song(song)
                        .playCount(1L)
                        .lastPlayedAt(LocalDateTime.now())
                        .build());

        playbackHistoryRepository.save(history);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RecentlyPlayedResponse> getRecentlyPlayed() {
        User currentUser = securityUtil.getAuthenticatedUser();
        Set<UUID> likedSongIds = songRepository.findLikedSongIdsByUserId(currentUser.getId());

        return playbackHistoryRepository
                .findRecentlyPlayedByUserId(currentUser.getId(), PageRequest.of(0, 5))
                .stream()
                .map(ph -> mapToRecentlyPlayed(ph, likedSongIds))
                .toList();
    }
    
    private RecentlyPlayedResponse mapToRecentlyPlayed(PlaybackHistory ph, Set<UUID> likedSongIds) {
        Song song = ph.getSong();

        return RecentlyPlayedResponse.builder()
                .songId(song.getId())
                .name(song.getName())
                .coverRoute(resolveEffectiveCover(song))
                .durationSeconds(song.getDurationInSeconds())
                .artistId(song.getArtist().getId())
                .artistName(song.getArtist().getName())
                .albumId(song.getAlbum() != null ? song.getAlbum().getId() : null)
                .albumName(song.getAlbum() != null ? song.getAlbum().getName() : null)
                .userPlayCount(ph.getPlayCount())
                .lastPlayedAt(ph.getLastPlayedAt())
                .isLiked(likedSongIds.contains(song.getId()))
                .build();
    }

    private String resolveEffectiveCover(Song song) {
        if (song.getCoverRoute() != null && !song.getCoverRoute().isBlank()) {
            return song.getCoverRoute();
        }
        return (song.getAlbum() != null) ? song.getAlbum().getCoverRoute() : null;
    }
}
