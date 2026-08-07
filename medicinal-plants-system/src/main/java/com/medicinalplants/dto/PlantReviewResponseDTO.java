package com.medicinalplants.dto;

import java.time.LocalDateTime;

public class PlantReviewResponseDTO {
    private Long id;
    private String plantName;
    private String username;
    private String comment;
    private int rating;
    private LocalDateTime createdAt;

    public PlantReviewResponseDTO(Long id, String plantName, String username,
                                  String comment, int rating, LocalDateTime createdAt) {
        this.id = id;
        this.plantName = plantName;
        this.username = username;
        this.comment = comment;
        this.rating = rating;
        this.createdAt = createdAt;
    }

    public Long getId() { return id; }
    public String getPlantName() { return plantName; }
    public String getUsername() { return username; }
    public String getComment() { return comment; }
    public int getRating() { return rating; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}