package com.trixie.trixie_music_api.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Pageable;
import java.util.List;
import java.util.Set;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import com.trixie.trixie_music_api.dto.response.AlbumSelectResponse;
import com.trixie.trixie_music_api.model.Album;

public interface AlbumRepository extends JpaRepository<Album, UUID> {
    List<Album> findByArtistId(UUID artistId);
    
    @Query("""
        SELECT a, COALESCE(SUM(s.playCount), 0) as totalPlays
        FROM Album a
        LEFT JOIN Song s ON s.album.id = a.id AND s.active = true
        WHERE a.artist.id = :artistId
        AND a.active = true
        GROUP BY a
        ORDER BY totalPlays DESC, a.name ASC
    """)
    List<Object[]> findTopAlbumsWithPlayCountByArtist(@Param("artistId") UUID artistId, Pageable pageable);
    
    boolean existsByNameIgnoreCaseAndArtistId(String name, UUID artistId);
    boolean existsByNameIgnoreCaseAndArtistIdAndIdNot(String name, UUID artistId, UUID id);

    Optional<Album> findByIdAndActiveTrue(UUID id);

    @Query("""
        SELECT new com.trixie.trixie_music_api.dto.response.AlbumSelectResponse(a.id, a.name, a.coverRoute)
        FROM Album a
        WHERE a.artist.id = :artistId
        AND a.active = true
        AND (CAST(:search AS string) IS NULL OR LOWER(a.name) LIKE LOWER(CONCAT('%', CAST(:search AS string), '%')))
        ORDER BY a.name ASC
    """)
    List<AlbumSelectResponse> findActiveByArtistForAutocomplete(
            @Param("artistId") UUID artistId,
            @Param("search") String search,
            Pageable pageable
    );

    @EntityGraph(attributePaths = {"categories", "artist"})
    @Query("""
        SELECT a FROM Album a
        WHERE a.active = true
        AND a.artist.active = true
        AND (CAST(:search AS string) IS NULL OR LOWER(a.name) LIKE LOWER(CONCAT('%', CAST(:search AS string), '%')))
        ORDER BY a.name ASC
    """)
    Page<Album> searchActiveAlbums(@Param("search") String search, Pageable pageable);

    @EntityGraph(attributePaths = {"categories", "artist"})
    @Query("""
        SELECT DISTINCT a FROM Album a
        LEFT JOIN a.categories c
        LEFT JOIN Song s ON s.album.id = a.id AND s.active = true
        WHERE a.artist.id = :artistId
        AND a.active = true
        AND (CAST(:search AS string) IS NULL 
             OR LOWER(a.name) LIKE LOWER(CONCAT('%', CAST(:search AS string), '%'))
             OR LOWER(s.name) LIKE LOWER(CONCAT('%', CAST(:search AS string), '%')))
        AND (:hasCategories = false OR c.id IN :categoryIds)
        ORDER BY a.name ASC
    """)
    Page<Album> findPublicAlbumsByArtistWithFilters(
            @Param("artistId") UUID artistId,
            @Param("search") String search,
            @Param("hasCategories") boolean hasCategories,
            @Param("categoryIds") List<UUID> categoryIds,
            Pageable pageable
    );

    @EntityGraph(attributePaths = {"categories", "artist"})
    @Query("""
        SELECT DISTINCT a FROM Album a
        LEFT JOIN a.categories c
        LEFT JOIN Song s ON s.album.id = a.id
        WHERE a.artist.id = :artistId
        AND (:active IS NULL OR a.active = :active)
        AND (CAST(:search AS string) IS NULL 
             OR LOWER(a.name) LIKE LOWER(CONCAT('%', CAST(:search AS string), '%'))
             OR LOWER(s.name) LIKE LOWER(CONCAT('%', CAST(:search AS string), '%')))
        AND (:hasCategories = false OR c.id IN :categoryIds)
        ORDER BY a.name ASC
    """)
    Page<Album> findAdminAlbumsByArtistWithFilters(
            @Param("artistId") UUID artistId,
            @Param("active") Boolean active,
            @Param("search") String search,
            @Param("hasCategories") boolean hasCategories,
            @Param("categoryIds") List<UUID> categoryIds,
            Pageable pageable
    );

    @EntityGraph(attributePaths = {"categories", "artist"})
    @Query("""
        SELECT a FROM User u
        JOIN u.favouriteAlbums a
        WHERE u.id = :userId
        AND a.active = true
        AND a.artist.active = true
        ORDER BY a.name ASC
    """)
    Page<Album> findFavoriteAlbumsByUserId(@Param("userId") UUID userId, Pageable pageable);

    long countByActiveTrue();

    @EntityGraph(attributePaths = {"categories", "artist"})
    @Query("""
        SELECT a FROM Album a
        WHERE a.active = true
          AND a.artist.active = true
        ORDER BY COALESCE(
            (SELECT SUM(s.playCount) FROM Song s WHERE s.album.id = a.id AND s.active = true),
            0
        ) DESC, a.name ASC
    """)
    List<Album> findTopGlobalAlbums(Pageable pageable);

    @Query("""
        SELECT a FROM Album a
        WHERE a.active = true
          AND a.artist.active = true
          AND (a.artist.id IN :artistIds OR EXISTS (
              SELECT 1 FROM a.categories c WHERE c.id IN :categoryIds
          ))
        ORDER BY
          CASE WHEN a.artist.id IN :artistIds THEN 0 ELSE 1 END,
          a.name ASC
    """)
    List<Album> findRecommendedAlbums(
            @Param("artistIds") Set<UUID> artistIds,
            @Param("categoryIds") Set<UUID> categoryIds,
            Pageable pageable
    );
}
