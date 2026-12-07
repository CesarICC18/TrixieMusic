package com.trixie.trixie_music_api.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Pageable;
import java.util.List;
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
        AND (:search IS NULL OR LOWER(a.name) LIKE LOWER(CONCAT('%', :search, '%')))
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
        AND (:search IS NULL OR LOWER(a.name) LIKE LOWER(CONCAT('%', :search, '%')))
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
        AND (:search IS NULL OR LOWER(a.name) LIKE LOWER(CONCAT('%', :search, '%'))
            OR LOWER(s.name) LIKE LOWER(CONCAT('%', :search, '%')))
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
        AND (:search IS NULL OR LOWER(a.name) LIKE LOWER(CONCAT('%', :search, '%'))
            OR LOWER(s.name) LIKE LOWER(CONCAT('%', :search, '%')))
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
}