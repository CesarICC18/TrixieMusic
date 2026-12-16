package com.trixie.trixie_music_api.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Pageable;
import java.util.UUID;
import java.util.List;
import java.util.Set;
import com.trixie.trixie_music_api.model.Song;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.EntityGraph;
import java.util.Optional;

public interface SongRepository extends JpaRepository<Song, UUID> {
    List<Song> findByArtistIdAndActiveTrue(UUID artistId);
    List<Song> findByAlbumId(UUID albumId);
    List<Song> findTop10ByActiveTrueOrderByPlayCountDesc();
    List<Song> findByPlayCountAndActiveTrue(Long playCount);
    
    @Query("""
        SELECT s FROM Song s
        LEFT JOIN FETCH s.album
        WHERE s.artist.id = :artistId
        AND s.active = true
        ORDER BY s.playCount DESC, s.name ASC
    """)
    List<Song> findTopSongsByArtist(@Param("artistId") UUID artistId, Pageable pageable);

    @Query("""
        SELECT pls.song.id
        FROM PlayListSong pls
        WHERE pls.playList.user.id = :userId
        AND pls.playList.isFavorites = true
    """)
    Set<UUID> findLikedSongIdsByUserId(@Param("userId") UUID userId);

    boolean existsByNameIgnoreCaseAndArtistId(String name, UUID artistId);

    boolean existsByNameIgnoreCaseAndArtistIdAndIdNot(String name, UUID artistId, UUID id);

    @Query("""
        SELECT s FROM Song s
        LEFT JOIN FETCH s.album
        JOIN FETCH s.artist a
        WHERE s.id = :id
          AND s.active = true
          AND a.active = true
    """)
    Optional<Song> findActiveByIdWithDetails(@Param("id") UUID id);

    @EntityGraph(attributePaths = {"categories", "album", "artist"})
    @Query("SELECT s FROM Song s WHERE s.album.id = :albumId ORDER BY s.name ASC")
    List<Song> findAllByAlbumIdAdmin(@Param("albumId") UUID albumId);

    @EntityGraph(attributePaths = {"categories", "album", "artist"})
    @Query("SELECT s FROM Song s WHERE s.album.id = :albumId AND s.active = true ORDER BY s.name ASC")
    List<Song> findAllByAlbumIdPublic(@Param("albumId") UUID albumId);

    @EntityGraph(attributePaths = {"categories", "artist"})
    @Query("""
        SELECT DISTINCT s FROM Song s
        LEFT JOIN s.categories c
        WHERE s.artist.id = :artistId
          AND s.album IS NULL
          AND (:active IS NULL OR s.active = :active)
          AND (CAST(:search AS string) IS NULL OR LOWER(s.name) LIKE LOWER(CONCAT('%', CAST(:search AS string), '%')))
          AND (:hasCategories = false OR c.id IN :categoryIds)
        ORDER BY s.name ASC
    """)
    Page<Song> findAdminSinglesByArtist(
            @Param("artistId") UUID artistId,
            @Param("active") Boolean active,
            @Param("search") String search,
            @Param("hasCategories") boolean hasCategories,
            @Param("categoryIds") List<UUID> categoryIds,
            Pageable pageable
    );

    @EntityGraph(attributePaths = {"categories", "artist"})
    @Query("""
        SELECT DISTINCT s FROM Song s
        LEFT JOIN s.categories c
        WHERE s.artist.id = :artistId
          AND s.album IS NULL
          AND s.active = true
          AND (CAST(:search AS string) IS NULL OR LOWER(s.name) LIKE LOWER(CONCAT('%', CAST(:search AS string), '%')))
          AND (:hasCategories = false OR c.id IN :categoryIds)
        ORDER BY s.name ASC
    """)
    Page<Song> findPublicSinglesByArtist(
            @Param("artistId") UUID artistId,
            @Param("search") String search,
            @Param("hasCategories") boolean hasCategories,
            @Param("categoryIds") List<UUID> categoryIds,
            Pageable pageable
    );

    @EntityGraph(attributePaths = {"categories", "album", "artist"})
    @Query("""
        SELECT s FROM Song s
        WHERE s.active = true
          AND s.artist.active = true
          AND (CAST(:search AS string) IS NULL OR LOWER(s.name) LIKE LOWER(CONCAT('%', CAST(:search AS string), '%')))
        ORDER BY s.name ASC
    """)
    Page<Song> searchActiveSongs(@Param("search") String search, Pageable pageable);

    @EntityGraph(attributePaths = {"album", "artist"})
    @Query("""
        SELECT s FROM Song s
        WHERE s.active = true
          AND s.artist.active = true
          AND (CAST(:search AS string) IS NULL OR LOWER(s.name) LIKE LOWER(CONCAT('%', CAST(:search AS string), '%')))
        ORDER BY s.name ASC
    """)
    List<Song> findActiveForAutocomplete(@Param("search") String search, Pageable pageable);

    @Modifying
    @Query("UPDATE Song s SET s.playCount = COALESCE(s.playCount, 0) + 1 WHERE s.id = :songId")
    void incrementPlayCount(@Param("songId") UUID songId);

    @Query("SELECT COALESCE(SUM(s.fileSize), 0.0) FROM Song s")
    double sumTotalCatalogFileSizeMb();

    long countByActiveTrue();

    @Query("""
        SELECT s FROM Song s
        JOIN FETCH s.artist a
        LEFT JOIN FETCH s.album al
        WHERE s.active = true
        AND a.active = true
        ORDER BY s.playCount DESC, s.name ASC
    """)
    List<Song> findTopGlobalSongs(Pageable pageable);
    
    @EntityGraph(attributePaths = {"artist", "album"})
    @Query("""
        SELECT s FROM Song s
        WHERE COALESCE(s.playCount, 0) = 0
        ORDER BY s.name ASC
    """)
    Page<Song> findZeroPlaySongs(Pageable pageable);

    @Query("""
        SELECT DISTINCT s.artist.id
        FROM PlayListSong pls
        JOIN pls.song s
        WHERE pls.playList.user.id = :userId
          AND pls.playList.isFavorites = true
          AND s.active = true
    """)
    Set<UUID> findLikedArtistIdsByUserId(@Param("userId") UUID userId);

    @Query("""
        SELECT DISTINCT c.id
        FROM PlayListSong pls
        JOIN pls.song s
        JOIN s.categories c
        WHERE pls.playList.user.id = :userId
          AND pls.playList.isFavorites = true
          AND s.active = true
    """)
    Set<UUID> findLikedCategoryIdsByUserId(@Param("userId") UUID userId);

    @Query("""
        SELECT s FROM Song s
        WHERE s.active = true
          AND s.artist.active = true
          AND (s.artist.id IN :artistIds OR EXISTS (
              SELECT 1 FROM s.categories c WHERE c.id IN :categoryIds
          ))
        ORDER BY
          CASE WHEN s.artist.id IN :artistIds THEN 0 ELSE 1 END,
          s.playCount DESC,
          s.name ASC
    """)
    List<Song> findRecommendedSongs(
            @Param("artistIds") Set<UUID> artistIds,
            @Param("categoryIds") Set<UUID> categoryIds,
            Pageable pageable
    );
}
