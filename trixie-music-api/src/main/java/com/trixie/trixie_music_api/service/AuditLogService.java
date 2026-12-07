package com.trixie.trixie_music_api.service;

import com.trixie.trixie_music_api.dto.request.AuditLogFilterRequest;
import com.trixie.trixie_music_api.dto.response.AuditLogResponse;
import com.trixie.trixie_music_api.model.enums.AuditAction;
import com.trixie.trixie_music_api.model.enums.AuditEntity;
import com.trixie.trixie_music_api.model.enums.AuditStatus;
import org.springframework.data.domain.Page;

import java.util.UUID;

public interface AuditLogService {

    void registerLog(AuditAction action, AuditStatus status, AuditEntity entityType, UUID entityId, String detail);

    Page<AuditLogResponse> getAuditLogs(AuditLogFilterRequest filter);
}
