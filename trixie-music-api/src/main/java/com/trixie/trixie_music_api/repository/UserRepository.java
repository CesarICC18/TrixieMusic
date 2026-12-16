package com.trixie.trixie_music_api.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.UUID;
import java.util.Optional;
import com.trixie.trixie_music_api.model.User;

public interface UserRepository extends JpaRepository<User, UUID> {
    Optional<User> findByUsername(String username);
    long countByActiveTrue();
    Optional<User> findByEmail(String email);
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
    boolean existsByUsernameAndIdNot(String username, UUID id);
    boolean existsByEmailAndIdNot(String email, UUID id);
    
    @Query("SELECT u FROM User u LEFT JOIN FETCH u.roles r LEFT JOIN FETCH r.permissions WHERE u.email = :email")
    Optional<User> findByEmailWithRolesAndPermissions(@Param("email") String email);
    
    @EntityGraph(attributePaths = "roles")
    @Query("""
        SELECT DISTINCT u FROM User u
        LEFT JOIN u.roles r
        LEFT JOIN r.permissions p
        WHERE (CAST(:search AS string) IS NULL 
               OR LOWER(u.username) LIKE LOWER(CONCAT('%', CAST(:search AS string), '%')) 
               OR LOWER(u.email) LIKE LOWER(CONCAT('%', CAST(:search AS string), '%')))
        AND (:active IS NULL OR u.active = :active)
        AND (CAST(:roleName AS string) IS NULL OR r.name = CAST(:roleName AS string))
        AND (CAST(:permissionName AS string) IS NULL OR p.name = CAST(:permissionName AS string))
        ORDER BY u.username ASC
    """)
    Page<User> findUsersWithFilters(
            @Param("search") String search,
            @Param("active") Boolean active,
            @Param("roleName") String roleName,
            @Param("permissionName") String permissionName,
            Pageable pageable
    );
}
