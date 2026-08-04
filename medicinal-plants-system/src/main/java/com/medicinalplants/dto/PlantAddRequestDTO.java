package com.medicinalplants.dto;

import java.util.ArrayList;
import java.util.List;

public class PlantAddRequestDTO {

    private String name;
    private String latinName;
    private String familyName;
    private String description;
    private String bloomingPeriod;
    private String dosage;
    private String imageUrl;
    private String conservationStatus;

    private List<String> properties = new ArrayList<>();
    private List<String> diseases = new ArrayList<>();
    private List<String> symptoms = new ArrayList<>();
    private List<String> preparations = new ArrayList<>();
    private List<String> compounds = new ArrayList<>();
    private List<String> plantParts = new ArrayList<>();
    private List<String> regions = new ArrayList<>();
    private List<String> habitats = new ArrayList<>();

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getLatinName() { return latinName; }
    public void setLatinName(String latinName) { this.latinName = latinName; }

    public String getFamilyName() { return familyName; }
    public void setFamilyName(String familyName) { this.familyName = familyName; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getBloomingPeriod() { return bloomingPeriod; }
    public void setBloomingPeriod(String bloomingPeriod) { this.bloomingPeriod = bloomingPeriod; }

    public String getDosage() { return dosage; }
    public void setDosage(String dosage) { this.dosage = dosage; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public String getConservationStatus() { return conservationStatus; }
    public void setConservationStatus(String conservationStatus) { this.conservationStatus = conservationStatus; }

    public List<String> getProperties() { return properties; }
    public void setProperties(List<String> properties) { this.properties = properties; }

    public List<String> getDiseases() { return diseases; }
    public void setDiseases(List<String> diseases) { this.diseases = diseases; }

    public List<String> getSymptoms() { return symptoms; }
    public void setSymptoms(List<String> symptoms) { this.symptoms = symptoms; }

    public List<String> getPreparations() { return preparations; }
    public void setPreparations(List<String> preparations) { this.preparations = preparations; }

    public List<String> getCompounds() { return compounds; }
    public void setCompounds(List<String> compounds) { this.compounds = compounds; }

    public List<String> getPlantParts() { return plantParts; }
    public void setPlantParts(List<String> plantParts) { this.plantParts = plantParts; }

    public List<String> getRegions() { return regions; }
    public void setRegions(List<String> regions) { this.regions = regions; }

    public List<String> getHabitats() { return habitats; }
    public void setHabitats(List<String> habitats) { this.habitats = habitats; }
}