package com.trixie.trixie_music_api.dto.response;

import com.trixie.trixie_music_api.model.enums.AuditAction;
import com.trixie.trixie_music_api.model.enums.AuditEntity;
import com.trixie.trixie_music_api.model.enums.AuditStatus;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuditLogResponse {

    private UUID id;
    private String username;
    private LocalDateTime date;
    private AuditAction action;
    private AuditStatus status;
    private AuditEntity entityType;
    private UUID entityId;
    private String detail;
}