package com.trixie.trixie_music_api.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.UUID;
import java.util.List;
import java.util.Optional;
import com.trixie.trixie_music_api.model.PlayList;

public interface PlayListRepository extends JpaRepository<PlayList, UUID> {
    List<PlayList> findByUserId(UUID userId);
    Optional<PlayList> findByUserIdAndIsFavoritesTrue(UUID userId);
    Optional<PlayList> findByIdAndUserId(UUID id, UUID userId);
    boolean existsByNameIgnoreCaseAndUserId(String name, UUID userId);
    boolean existsByNameIgnoreCaseAndUserIdAndIdNot(String name, UUID userId, UUID id);
    @Query("""
        SELECT p FROM PlayList p
        WHERE p.user.id = :userId
        AND p.isFavorites = false
        AND (CAST(:search AS string) IS NULL OR LOWER(p.name) LIKE LOWER(CONCAT('%', CAST(:search AS string), '%')))
        ORDER BY p.name ASC
    """)
    Page<PlayList> findCustomPlayListsByUserId(
            @Param("userId") UUID userId,
            @Param("search") String search,
            Pageable pageable
    );
    long countByUserIdAndIsFavoritesFalse(UUID userId);
}