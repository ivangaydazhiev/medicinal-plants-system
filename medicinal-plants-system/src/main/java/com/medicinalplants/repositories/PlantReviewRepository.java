package com.medicinalplants.repositories;

import com.medicinalplants.models.PlantReview;
import com.medicinalplants.models.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface PlantReviewRepository extends JpaRepository<PlantReview, Long> {

    List<PlantReview> findByPlantNameOrderByCreatedAtDesc(String plantName);

    @Query("SELECT AVG(r.rating) FROM PlantReview r WHERE r.plantName = :plantName")
    Double findAverageRatingByPlantName(String plantName);

    List<PlantReview> findByUserOrderByCreatedAtDesc(User user);
}