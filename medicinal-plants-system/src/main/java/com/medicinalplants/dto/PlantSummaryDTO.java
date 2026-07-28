package com.medicinalplants.dto;

public class PlantSummaryDTO {

    private String name;
    private String latinName;
    private String familyName;
    private String imageUrl;
    private String conservationStatus;

    public PlantSummaryDTO() {}

    public PlantSummaryDTO(String name, String latinName,
                           String familyName, String imageUrl,
                           String conservationStatus) {
        this.name = name;
        this.latinName = latinName;
        this.familyName = familyName;
        this.imageUrl = imageUrl;
        this.conservationStatus = conservationStatus;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getLatinName() { return latinName; }
    public void setLatinName(String latinName) {
        this.latinName = latinName;
    }

    public String getFamilyName() { return familyName; }
    public void setFamilyName(String familyName) {
        this.familyName = familyName;
    }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getConservationStatus() {
        return conservationStatus;
    }
    public void setConservationStatus(String conservationStatus) {
        this.conservationStatus = conservationStatus;
    }
}