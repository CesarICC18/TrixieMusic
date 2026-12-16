package com.trixie.trixie_music_api.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.UUID;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import com.trixie.trixie_music_api.dto.response.CategorySelectResponse;
import com.trixie.trixie_music_api.model.Category;

public interface CategoryRepository extends JpaRepository<Category, UUID> {
    boolean existsByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndIdNot(String name, UUID id);

    @Query("""
        SELECT new com.trixie.trixie_music_api.dto.response.CategorySelectResponse(c.id, c.name)
        FROM Category c
        WHERE c.active = true
        AND (CAST(:search AS string) IS NULL OR LOWER(c.name) LIKE LOWER(CONCAT('%', CAST(:search AS string), '%')))
        ORDER BY c.name ASC
    """)
    List<CategorySelectResponse> findActiveForSelect(@Param("search") String search);

    @Query("""
        SELECT c FROM Category c
        WHERE (CAST(:search AS string) IS NULL OR LOWER(c.name) LIKE LOWER(CONCAT('%', CAST(:search AS string), '%')))
        AND (:active IS NULL OR c.active = :active)
        ORDER BY c.name ASC
    """)
    Page<Category> findCategoriesWithFilters(
            @Param("search") String search,
            @Param("active") Boolean active,
            Pageable pageable
    );

    @Query("""
        SELECT c.id, c.name, COUNT(DISTINCT s.id), COALESCE(SUM(s.playCount), 0)
        FROM Category c
        LEFT JOIN Song s ON c MEMBER OF s.categories AND s.active = true
        WHERE c.active = true
        GROUP BY c.id, c.name
        ORDER BY COUNT(DISTINCT s.id) DESC, c.name ASC
    """)
    List<Object[]> findCategoryStatsDistribution();
}
