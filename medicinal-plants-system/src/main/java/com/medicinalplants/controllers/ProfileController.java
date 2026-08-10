package com.medicinalplants.controllers;

import com.medicinalplants.dto.PlantReviewResponseDTO;
import com.medicinalplants.dto.SearchHistoryResponseDTO;
import com.medicinalplants.dto.UserProfileDTO;
import com.medicinalplants.models.User;
import com.medicinalplants.services.PlantReviewService;
import com.medicinalplants.services.SearchHistoryService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/profile")
@CrossOrigin(origins = "*")
public class ProfileController {

    private final SearchHistoryService searchHistoryService;
    private final PlantReviewService plantReviewService;

    public ProfileController(SearchHistoryService searchHistoryService,
                             PlantReviewService plantReviewService) {
        this.searchHistoryService = searchHistoryService;
        this.plantReviewService = plantReviewService;
    }

    @GetMapping("/me")
    public UserProfileDTO getMyProfile(@AuthenticationPrincipal User user) {
        return new UserProfileDTO(
                user.getUsername(), user.getEmail(), user.getRole().name(), user.getCreatedAt());
    }

    @GetMapping("/history")
    public List<SearchHistoryResponseDTO> getMyHistory(
            @RequestParam(required = false) String type,
            @AuthenticationPrincipal User user) {
        if (type != null && !type.isBlank()) {
            return searchHistoryService.getMyHistoryByType(user, type);
        }
        return searchHistoryService.getMyHistory(user);
    }

    @GetMapping("/reviews")
    public List<PlantReviewResponseDTO> getMyReviews(@AuthenticationPrincipal User user) {
        return plantReviewService.getReviewsByUser(user);
    }
}