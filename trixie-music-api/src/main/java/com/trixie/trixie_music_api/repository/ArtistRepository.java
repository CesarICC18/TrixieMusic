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
        SELECT new com.trixie.trixie_music_api.dto.response.ArtistSelectResponse(a.id, a.name, a.imageRoute)
        FROM Artist a
        WHERE a.active = true
        AND (:search IS NULL OR LOWER(a.name) LIKE LOWER(CONCAT('%', :search, '%')))
        ORDER BY a.name ASC
    """)
    List<ArtistSelectResponse> findActiveForAutocomplete(@Param("search") String search, Pageable pageable);

    @Query("""
        SELECT a FROM Artist a
        WHERE a.active = true
        AND (:search IS NULL OR LOWER(a.name) LIKE LOWER(CONCAT('%', :search, '%')))
        ORDER BY a.name ASC
    """)
    Page<Artist> searchActiveArtists(@Param("search") String search, Pageable pageable);

    @Query("""
        SELECT a FROM Artist a
        WHERE (:search IS NULL OR LOWER(a.name) LIKE LOWER(CONCAT('%', :search, '%')))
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
}