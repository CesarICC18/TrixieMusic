package com.trixie.trixie_music_api.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.UUID;
import java.util.List;
import java.util.Optional;
import com.trixie.trixie_music_api.dto.response.ArtistSelectResponse;
import com.trixie.trixie_music_api.model.Artist;

public interface ArtistRepository extends JpaRepository<Artist, UUID> {
    List<Artist> findByActiveTrue();
    boolean existsByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndIdNot(String name, UUID id);

    Optional<Artist> findByIdAndActiveTrue(UUID id);

    @Query("""
        SELECT new com.trixie.trixie_music_api.dto.response.ArtistSelectResponse(a.id, a.name, a.pfpRoute)
        FROM Artist a
        WHERE a.active = true
        AND (CAST(:search AS string) IS NULL OR LOWER(a.name) LIKE LOWER(CONCAT('%', CAST(:search AS string), '%')))
        ORDER BY a.name ASC
    """)
    List<ArtistSelectResponse> findActiveForAutocomplete(@Param("search") String search, Pageable pageable);

    @Query("""
        SELECT a FROM Artist a
        WHERE a.active = true
        AND (CAST(:search AS string) IS NULL OR LOWER(a.name) LIKE LOWER(CONCAT('%', CAST(:search AS string), '%')))
        ORDER BY a.name ASC
    """)
    Page<Artist> searchActiveArtists(@Param("search") String search, Pageable pageable);

    @Query("""
        SELECT a FROM Artist a
        WHERE (CAST(:search AS string) IS NULL OR LOWER(a.name) LIKE LOWER(CONCAT('%', CAST(:search AS string), '%')))
        AND (:active IS NULL OR a.active = :active)
        ORDER BY a.name ASC
    """)
    Page<Artist> findArtistsWithFilters(
            @Param("search") String search,
            @Param("active") Boolean active,
            Pageable pageable
    );

    @Query("""
        SELECT a FROM User u
        JOIN u.favoriteArtists a
        WHERE u.id = :userId
        AND a.active = true
        ORDER BY a.name ASC
    """)
    Page<Artist> findFavoriteArtistsByUserId(@Param("userId") UUID userId, Pageable pageable);

    long countByActiveTrue();

    @Query("""
        SELECT a FROM Artist a
        LEFT JOIN Song s ON s.artist.id = a.id AND s.active = true
        WHERE a.active = true
        GROUP BY a
        ORDER BY COALESCE(SUM(s.playCount), 0) DESC, a.name ASC
    """)
    List<Artist> findTopGlobalArtists(Pageable pageable);
}
