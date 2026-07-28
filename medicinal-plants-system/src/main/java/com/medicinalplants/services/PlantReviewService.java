package com.medicinalplants.services;

import com.medicinalplants.models.PlantReview;
import com.medicinalplants.repositories.PlantReviewRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PlantReviewService {

    private final PlantReviewRepository repository;

    public PlantReviewService(PlantReviewRepository repository) {
        this.repository = repository;
    }

    public PlantReview addReview(String plantName, String authorName, String comment, int rating) {

        if (rating < 1 || rating > 5) {
            throw new IllegalArgumentException("Оценката трябва да е между 1 и 5.");
        }

        PlantReview review = new PlantReview();
        review.setPlantName(plantName);
        review.setAuthorName(authorName);
        review.setComment(comment);
        review.setRating(rating);
        return repository.save(review);
    }

    public List<PlantReview> getReviewsForPlant(String plantName) {
        return repository.findByPlantNameOrderByCreatedAtDesc(plantName);
    }

    public Double getAverageRating(String plantName) {
        return repository.findAverageRatingByPlantName(plantName);
    }
}
