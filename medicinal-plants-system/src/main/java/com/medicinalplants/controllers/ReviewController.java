package com.medicinalplants.controllers;

import com.medicinalplants.models.PlantReview;
import com.medicinalplants.services.PlantReviewService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reviews")
@CrossOrigin(origins = "*")
public class ReviewController {

    private final PlantReviewService plantReviewService;

    public ReviewController(PlantReviewService plantReviewService) {
        this.plantReviewService = plantReviewService;
    }

    @PostMapping("/{plantName}")
    public ResponseEntity<PlantReview> addReview(
            @PathVariable String plantName,
            @RequestParam String authorName,
            @RequestParam String comment,
            @RequestParam int rating) {
        PlantReview review = plantReviewService.addReview(
                plantName, authorName, comment, rating);
        return ResponseEntity.ok(review);
    }

    @GetMapping("/{plantName}")
    public List<PlantReview> getReviews(@PathVariable String plantName) {
        return plantReviewService.getReviewsForPlant(plantName);
    }

    @GetMapping("/{plantName}/rating")
    public ResponseEntity<Double> getAverageRating(
            @PathVariable String plantName) {
        Double rating = plantReviewService.getAverageRating(plantName);
        return ResponseEntity.ok(rating != null ? rating : 0.0);
    }
}