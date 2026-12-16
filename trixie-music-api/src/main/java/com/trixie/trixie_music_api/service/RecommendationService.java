package com.trixie.trixie_music_api.service;

import com.trixie.trixie_music_api.dto.response.HomeRecommendationsResponse;

public interface RecommendationService {
    HomeRecommendationsResponse getHomeRecommendations();
}
