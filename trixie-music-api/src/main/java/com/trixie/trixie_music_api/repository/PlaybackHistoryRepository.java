package com.trixie.trixie_music_api.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Pageable;
import java.util.UUID;
import java.util.List;
import java.util.Optional;
import com.trixie.trixie_music_api.model.PlaybackHistory;

public interface PlaybackHistoryRepository extends JpaRepository<PlaybackHistory, UUID> {
    Optional<PlaybackHistory> findByUserIdAndSongId(UUID userId, UUID songId);
    List<PlaybackHistory> findTop15ByUserIdOrderByLastPlayedAtDesc(UUID userId);
    List<PlaybackHistory> findTop10ByUserIdOrderByPlayCountDesc(UUID userId);
    @Modifying
    @Query("DELETE FROM PlaybackHistory ph WHERE ph.song.id = :songId")
    void deleteAllBySongId(@Param("songId") UUID songId);

    @Query("""
        SELECT ph FROM PlaybackHistory ph
        JOIN FETCH ph.song s
        JOIN FETCH s.artist a
        LEFT JOIN FETCH s.album al
        WHERE ph.user.id = :userId
        AND s.active = true
        AND a.active = true
        ORDER BY ph.lastPlayedAt DESC
    """)
    List<PlaybackHistory> findRecentlyPlayedByUserId(@Param("userId") UUID userId, Pageable pageable);

    @Query("SELECT COALESCE(SUM(ph.playCount), 0) FROM PlaybackHistory ph WHERE ph.user.id = :userId")
    long sumTotalPlaysByUserId(@Param("userId") UUID userId);

    long countByUserId(UUID userId);

    @Query("""
        SELECT ph FROM PlaybackHistory ph
        JOIN FETCH ph.song s
        JOIN FETCH s.artist a
        LEFT JOIN FETCH s.album al
        WHERE ph.user.id = :userId
        AND s.active = true
        AND a.active = true
        ORDER BY ph.playCount DESC, ph.lastPlayedAt DESC
    """)
    List<PlaybackHistory> findTopSongsByUserId(@Param("userId") UUID userId, Pageable pageable);

    @Query("""
        SELECT a.id, a.name, a.pfpRoute, COALESCE(SUM(ph.playCount), 0) as totalPlays
        FROM PlaybackHistory ph
        JOIN ph.song s
        JOIN s.artist a
        WHERE ph.user.id = :userId
        AND a.active = true
        GROUP BY a.id, a.name, a.pfpRoute
        ORDER BY totalPlays DESC, a.name ASC
    """)
    List<Object[]> findTopArtistsByUserId(@Param("userId") UUID userId, Pageable pageable);

    @Query("""
        SELECT c.id, c.name, COALESCE(SUM(ph.playCount), 0) as totalPlays
        FROM PlaybackHistory ph
        JOIN ph.song s
        JOIN s.categories c
        WHERE ph.user.id = :userId
        AND c.active = true
        GROUP BY c.id, c.name
        ORDER BY totalPlays DESC, c.name ASC
    """)
    List<Object[]> findTopCategoriesByUserId(@Param("userId") UUID userId, Pageable pageable);
}