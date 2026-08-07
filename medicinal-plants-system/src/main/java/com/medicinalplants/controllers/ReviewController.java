package com.medicinalplants.controllers;

import com.medicinalplants.dto.PlantReviewResponseDTO;
import com.medicinalplants.models.User;
import com.medicinalplants.services.PlantReviewService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reviews")
public class ReviewController {

    private final PlantReviewService plantReviewService;

    public ReviewController(PlantReviewService plantReviewService) {
        this.plantReviewService = plantReviewService;
    }

    @PostMapping("/{plantName}")
    public ResponseEntity<?> addReview(
            @PathVariable String plantName,
            @RequestParam String comment,
            @RequestParam int rating,
            @AuthenticationPrincipal User user) {

        if (user == null) {
            return ResponseEntity.status(401).body("Необходимо е да влезете в профила си.");
        }

        try {
            PlantReviewResponseDTO review = plantReviewService.addReview(
                    plantName, user, comment, rating);
            return ResponseEntity.ok(review);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/{plantName}")
    public List<PlantReviewResponseDTO> getReviews(@PathVariable String plantName) {
        return plantReviewService.getReviewsForPlant(plantName);
    }

    @GetMapping("/{plantName}/rating")
    public ResponseEntity<Double> getAverageRating(@PathVariable String plantName) {
        Double rating = plantReviewService.getAverageRating(plantName);
        return ResponseEntity.ok(rating != null ? rating : 0.0);
    }
}