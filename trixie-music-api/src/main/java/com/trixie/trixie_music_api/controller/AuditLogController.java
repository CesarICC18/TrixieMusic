package com.trixie.trixie_music_api.controller;

import com.trixie.trixie_music_api.dto.request.AuditLogFilterRequest;
import com.trixie.trixie_music_api.dto.response.AuditLogResponse;
import com.trixie.trixie_music_api.service.AuditLogService;
import com.trixie.trixie_music_api.util.JSendResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/audit-logs")
@RequiredArgsConstructor
public class AuditLogController {

    private final AuditLogService auditLogService;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<JSendResponse<Page<AuditLogResponse>>> getAuditLogs(
            @ModelAttribute AuditLogFilterRequest filter) {
        return ResponseEntity.ok(JSendResponse.success(
                auditLogService.getAuditLogs(filter)));
    }
}
