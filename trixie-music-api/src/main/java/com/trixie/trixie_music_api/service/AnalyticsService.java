package com.trixie.trixie_music_api.service;

import com.trixie.trixie_music_api.dto.response.AdminDashboardStatsResponse;
import com.trixie.trixie_music_api.dto.response.AdminUserStatsResponse;
import com.trixie.trixie_music_api.dto.response.UserPersonalStatsResponse;
import com.trixie.trixie_music_api.dto.response.ZeroPlaySongResponse;
import org.springframework.data.domain.Page;

import java.util.UUID;

public interface AnalyticsService {

    UserPersonalStatsResponse getMyPersonalStats();

    AdminDashboardStatsResponse getSystemDashboardStats();

    Page<ZeroPlaySongResponse> getZeroPlaySongs(int page);

    AdminUserStatsResponse getUserConsumptionDetail(UUID userId);
}
