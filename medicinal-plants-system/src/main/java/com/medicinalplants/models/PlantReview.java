package com.medicinalplants.models;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "plant_reviews")
public class PlantReview {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "plant_name", nullable = false)
    private String plantName;

    @Column(name = "author_name")
    private String authorName;

    @Column(columnDefinition = "TEXT")
    private String comment;

    @Column
    private int rating;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public PlantReview() {}

    public Long getId() { return id; }

    public String getPlantName() { return plantName; }
    public void setPlantName(String plantName) {
        this.plantName = plantName;
    }
    public String getAuthorName() { return authorName; }
    public void setAuthorName(String authorName) {
        this.authorName = authorName;
    }
    public String getComment() { return comment; }
    public void setComment(String comment) {
        this.comment = comment;
    }
    public int getRating() { return rating; }
    public void setRating(int rating) { this.rating = rating; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}