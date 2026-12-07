package com.trixie.trixie_music_api.service.imlp;

import com.trixie.trixie_music_api.dto.request.AuditLogFilterRequest;
import com.trixie.trixie_music_api.dto.response.AuditLogResponse;
import com.trixie.trixie_music_api.model.AuditLog;
import com.trixie.trixie_music_api.model.enums.AuditAction;
import com.trixie.trixie_music_api.model.enums.AuditEntity;
import com.trixie.trixie_music_api.model.enums.AuditStatus;
import com.trixie.trixie_music_api.repository.AuditLogRepository;
import com.trixie.trixie_music_api.service.AuditLogService;
import com.trixie.trixie_music_api.util.SecurityUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuditLogServiceImpl implements AuditLogService {

    private final AuditLogRepository auditLogRepository;
    private final SecurityUtil securityUtil;

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void registerLog(AuditAction action, AuditStatus status, AuditEntity entityType, UUID entityId, String detail) {
        String actorUsername;
        try {
            actorUsername = securityUtil.getAuthenticatedUser().getUsername();
        } catch (Exception e) {
            actorUsername = "SYSTEM";
        }

        // Asegurar que detail nunca exceda los 500 caracteres definidos en la columna
        String safeDetail = (detail != null && detail.length() > 500)
                ? detail.substring(0, 497) + "..."
                : detail;

        AuditLog log = AuditLog.builder()
                .username(actorUsername)
                .action(action)
                .status(status)
                .entityType(entityType)
                .entityId(entityId)
                .detail(safeDetail)
                .build();

        auditLogRepository.save(log);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AuditLogResponse> getAuditLogs(AuditLogFilterRequest filter) {
        AuditLogFilterRequest f = (filter != null) ? filter : new AuditLogFilterRequest();

        Pageable pageable = PageRequest.of(Math.max(f.getPage(), 0), 5);
        String cleanSearch = (f.getSearch() != null && !f.getSearch().isBlank()) ? f.getSearch().trim() : null;

        LocalDateTime startDateTime = (f.getStartDate() != null) ? f.getStartDate().atStartOfDay() : null;
        LocalDateTime endDateTime = (f.getEndDate() != null) ? f.getEndDate().atTime(LocalTime.MAX) : null;

        return auditLogRepository.findAuditLogsWithFilters(
                        cleanSearch, f.getAction(), f.getStatus(), f.getEntityType(), startDateTime, endDateTime, pageable)
                .map(this::mapToResponse);
    }

    private AuditLogResponse mapToResponse(AuditLog log) {
        return AuditLogResponse.builder()
                .id(log.getId())
                .username(log.getUsername())
                .date(log.getDate())
                .action(log.getAction())
                .status(log.getStatus())
                .entityType(log.getEntityType())
                .entityId(log.getEntityId())
                .detail(log.getDetail())
                .build();
    }
}
