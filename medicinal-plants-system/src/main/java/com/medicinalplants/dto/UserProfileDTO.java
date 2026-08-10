package com.medicinalplants.dto;

import java.time.LocalDateTime;

public class UserProfileDTO {
    private String username;
    private String email;
    private String role;
    private LocalDateTime createdAt;

    public UserProfileDTO(String username, String email, String role, LocalDateTime createdAt) {
        this.username = username;
        this.email = email;
        this.role = role;
        this.createdAt = createdAt;
    }

    public String getUsername() { return username; }
    public String getEmail() { return email; }
    public String getRole() { return role; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}