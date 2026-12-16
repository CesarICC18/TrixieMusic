package com.trixie.trixie_music_api.controller;

import com.trixie.trixie_music_api.dto.response.HomeRecommendationsResponse;
import com.trixie.trixie_music_api.service.RecommendationService;
import com.trixie.trixie_music_api.util.JSendResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/recommendations")
@RequiredArgsConstructor
public class RecommendationController {

    private final RecommendationService recommendationService;

    @GetMapping("/home")
    public ResponseEntity<JSendResponse<HomeRecommendationsResponse>> getHomeRecommendations() {
        return ResponseEntity.ok(JSendResponse.success(
                recommendationService.getHomeRecommendations()));
    }
}
