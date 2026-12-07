package com.trixie.trixie_music_api.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.UUID;
import com.trixie.trixie_music_api.model.AuditLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import com.trixie.trixie_music_api.model.enums.AuditAction;
import com.trixie.trixie_music_api.model.enums.AuditEntity;
import com.trixie.trixie_music_api.model.enums.AuditStatus;

public interface AuditLogRepository extends JpaRepository<AuditLog, UUID> {
    Page<AuditLog> findAllByOrderByDateDesc(Pageable pageable);
    Page<AuditLog> findByActionOrderByDateDesc(AuditAction action, Pageable pageable);
    Page<AuditLog> findByEntityTypeOrderByDateDesc(AuditEntity entityType, Pageable pageable);
    Page<AuditLog> findByUsernameContainingIgnoreCaseOrderByDateDesc(String username, Pageable pageable);
    @Query("""
        SELECT al FROM AuditLog al
        WHERE (:search IS NULL OR LOWER(al.username) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(al.detail) LIKE LOWER(CONCAT('%', :search, '%')))
          AND (:action IS NULL OR al.action = :action)
          AND (:status IS NULL OR al.status = :status)
          AND (:entityType IS NULL OR al.entityType = :entityType)
          AND (:startDateTime IS NULL OR al.date >= :startDateTime)
          AND (:endDateTime IS NULL OR al.date <= :endDateTime)
        ORDER BY al.date DESC
    """)
    Page<AuditLog> findAuditLogsWithFilters(
            @Param("search") String search,
            @Param("action") AuditAction action,
            @Param("status") AuditStatus status,
            @Param("entityType") AuditEntity entityType,
            @Param("startDateTime") LocalDateTime startDateTime,
            @Param("endDateTime") LocalDateTime endDateTime,
            Pageable pageable
    );
}