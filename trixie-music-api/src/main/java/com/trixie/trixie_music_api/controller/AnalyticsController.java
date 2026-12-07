package com.trixie.trixie_music_api.controller;

import com.trixie.trixie_music_api.dto.response.AdminDashboardStatsResponse;
import com.trixie.trixie_music_api.dto.response.AdminUserStatsResponse;
import com.trixie.trixie_music_api.dto.response.UserPersonalStatsResponse;
import com.trixie.trixie_music_api.dto.response.ZeroPlaySongResponse;
import com.trixie.trixie_music_api.service.AnalyticsService;
import com.trixie.trixie_music_api.util.JSendResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/analytics")
@RequiredArgsConstructor
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    @GetMapping("/me")
    public ResponseEntity<JSendResponse<UserPersonalStatsResponse>> getMyPersonalStats() {
        return ResponseEntity.ok(JSendResponse.success(
                analyticsService.getMyPersonalStats()));
    }

    @GetMapping("/admin/dashboard")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<JSendResponse<AdminDashboardStatsResponse>> getSystemDashboardStats() {
        return ResponseEntity.ok(JSendResponse.success(
                analyticsService.getSystemDashboardStats()));
    }

    @GetMapping("/admin/zero-play-songs")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<JSendResponse<Page<ZeroPlaySongResponse>>> getZeroPlaySongs(
            @RequestParam(defaultValue = "0") int page) {
        return ResponseEntity.ok(JSendResponse.success(
                analyticsService.getZeroPlaySongs(page)));
    }

    @GetMapping("/admin/users/{userId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<JSendResponse<AdminUserStatsResponse>> getUserConsumptionDetail(
            @PathVariable UUID userId) {
        return ResponseEntity.ok(JSendResponse.success(
                analyticsService.getUserConsumptionDetail(userId)));
    }
}
