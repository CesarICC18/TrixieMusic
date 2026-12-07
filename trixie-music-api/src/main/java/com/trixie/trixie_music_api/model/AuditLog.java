package com.trixie.trixie_music_api.model;

import com.trixie.trixie_music_api.util.UuidV7Generator;
import jakarta.persistence.*;
import lombok.*;
import java.util.UUID;
import com.trixie.trixie_music_api.model.enums.AuditAction;
import com.trixie.trixie_music_api.model.enums.AuditEntity;
import com.trixie.trixie_music_api.model.enums.AuditStatus;
import java.time.LocalDateTime;

@Entity
@Table(
    name = "audit_log",
    indexes = {
        @Index(name = "idx_audit_action", columnList = "action"),
        @Index(name = "idx_audit_username", columnList = "username"),
        @Index(name = "idx_audit_entity_type", columnList = "entity_type"),
        @Index(name = "idx_audit_date", columnList = "date")
    }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuditLog {
    @Id
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "username", updatable = false, nullable = false)
    private String username;

    @Column(name = "date", updatable = false, nullable = false)
    private LocalDateTime date;

    @Enumerated(EnumType.STRING)
    @Column(name = "action", nullable = false, length = 20, updatable = false)
    private AuditAction action;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20, updatable = false)
    private AuditStatus status;

    @Enumerated(EnumType.STRING)
    @Column(name = "entity_type", nullable = false, length = 20, updatable = false)
    private AuditEntity entityType;

    @Column(name = "entity_id", nullable = true, updatable = false)
    private UUID entityId;

    @Column(name = "detail", nullable = true, updatable = false, length = 500)
    private String detail;

    @PrePersist
    public void prePersist() {
        if (this.id == null) {
            this.id = UuidV7Generator.generate();
        }
        if(this.date == null){
            this.date = LocalDateTime.now();
        }
    }
}