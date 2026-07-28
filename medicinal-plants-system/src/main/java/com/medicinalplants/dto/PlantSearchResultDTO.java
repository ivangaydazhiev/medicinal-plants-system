package com.medicinalplants.dto;

import java.util.List;

public class PlantSearchResultDTO {

    private String name;
    private String latinName;
    private String imageUrl;
    private String dosage;
    private List<String> properties;
    private List<String> diseases;
    private List<String> symptoms;
    private List<String> preparations;

    public PlantSearchResultDTO() {}

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getLatinName() { return latinName; }
    public void setLatinName(String latinName) {
        this.latinName = latinName;
    }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getDosage() { return dosage; }
    public void setDosage(String dosage) { this.dosage = dosage; }

    public List<String> getProperties() { return properties; }
    public void setProperties(List<String> properties) {
        this.properties = properties;
    }

    public List<String> getDiseases() { return diseases; }
    public void setDiseases(List<String> diseases) {
        this.diseases = diseases;
    }

    public List<String> getSymptoms() { return symptoms; }
    public void setSymptoms(List<String> symptoms) {
        this.symptoms = symptoms;
    }

    public List<String> getPreparations() { return preparations; }
    public void setPreparations(List<String> preparations) {
        this.preparations = preparations;
    }
}