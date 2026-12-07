package com.trixie.trixie_music_api.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Pageable;
import java.util.UUID;
import java.util.List;
import java.util.Optional;
import com.trixie.trixie_music_api.model.PlayListSong;

public interface PlayListSongRepository extends JpaRepository<PlayListSong, UUID> {
    List<PlayListSong> findByPlayListIdOrderByPositionAsc(UUID playListId);
    void deleteByPlayListIdAndSongId(UUID playListId, UUID songId);
    Optional<PlayListSong> findByPlayListIdAndSongId(UUID playListId, UUID songId);

    int countByPlayListId(UUID playListId);
    @Modifying
    @Query("DELETE FROM PlayListSong pls WHERE pls.song.id = :songId")
    void deleteAllBySongId(@Param("songId") UUID songId);

    boolean existsByPlayListIdAndSongId(UUID playListId, UUID songId);

    @Query("""
        SELECT COUNT(pls) FROM PlayListSong pls
        WHERE pls.playList.id = :playListId
        AND pls.song.active = true
        AND pls.song.artist.active = true
    """)
    long countActiveSongsByPlayListId(@Param("playListId") UUID playListId);

    @Query("""
        SELECT pls FROM PlayListSong pls
        JOIN FETCH pls.song s
        JOIN FETCH s.artist a
        LEFT JOIN FETCH s.album al
        WHERE pls.playList.id = :playListId
        AND s.active = true
        AND a.active = true
        ORDER BY pls.position ASC
    """)
    List<PlayListSong> findActiveSongsOrderedByPosition(@Param("playListId") UUID playListId);

    @Query("""
        SELECT pls FROM PlayListSong pls
        JOIN FETCH pls.song s
        LEFT JOIN FETCH s.album
        WHERE pls.playList.id = :playListId
        AND s.active = true
        AND s.artist.active = true
        ORDER BY pls.position ASC
    """)
    List<PlayListSong> findTopSongsForMosaic(@Param("playListId") UUID playListId, Pageable pageable);

    @Modifying
    @Query("UPDATE PlayListSong pls SET pls.position = pls.position - 1 WHERE pls.playList.id = :playListId AND pls.position > :removedPosition")
    void decrementPositionsAfter(@Param("playListId") UUID playListId, @Param("removedPosition") int removedPosition);

    @Modifying
    @Query("DELETE FROM PlayListSong pls WHERE pls.playList.id = :playListId")
    void deleteAllByPlayListId(@Param("playListId") UUID playListId);
}