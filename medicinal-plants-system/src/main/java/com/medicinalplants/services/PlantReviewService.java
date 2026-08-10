package com.medicinalplants.services;

import com.medicinalplants.dto.PlantReviewResponseDTO;
import com.medicinalplants.models.PlantReview;
import com.medicinalplants.models.User;
import com.medicinalplants.repositories.PlantReviewRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class PlantReviewService {

    private final PlantReviewRepository repository;

    public PlantReviewService(PlantReviewRepository repository) {
        this.repository = repository;
    }

    public PlantReviewResponseDTO addReview(String plantName, User user, String comment, int rating) {
        if (rating < 1 || rating > 5) {
            throw new IllegalArgumentException("Оценката трябва да е между 1 и 5.");
        }

        PlantReview review = new PlantReview();
        review.setPlantName(plantName);
        review.setUser(user);
        review.setComment(comment);
        review.setRating(rating);
        PlantReview saved = repository.save(review);
        return toDto(saved);
    }

    public List<PlantReviewResponseDTO> getReviewsForPlant(String plantName) {
        return repository.findByPlantNameOrderByCreatedAtDesc(plantName)
                .stream().map(this::toDto).collect(Collectors.toList());
    }

    public Double getAverageRating(String plantName) {
        return repository.findAverageRatingByPlantName(plantName);
    }

    public List<PlantReviewResponseDTO> getReviewsByUser(User user) {
        return repository.findByUserOrderByCreatedAtDesc(user)
                .stream().map(this::toDto).collect(Collectors.toList());
    }

    private PlantReviewResponseDTO toDto(PlantReview r) {
        return new PlantReviewResponseDTO(
                r.getId(), r.getPlantName(), r.getUser().getUsername(),
                r.getComment(), r.getRating(), r.getCreatedAt());
    }
}