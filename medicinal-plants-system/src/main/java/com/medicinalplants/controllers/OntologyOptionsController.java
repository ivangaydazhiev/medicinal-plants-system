package com.medicinalplants.controllers;

import com.medicinalplants.dto.OntologyOptionDTO;
import com.medicinalplants.services.PlantMetadataService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ontology/options")
@CrossOrigin(origins = "*")
public class OntologyOptionsController {

    private final PlantMetadataService plantMetadataService;

    public OntologyOptionsController(PlantMetadataService plantMetadataService) {
        this.plantMetadataService = plantMetadataService;
    }

    @GetMapping("/properties")
    public List<OntologyOptionDTO> getProperties() {
        return plantMetadataService.getClassOptions("MedicinalProperty");
    }

    @GetMapping("/diseases")
    public List<OntologyOptionDTO> getDiseases() {
        return plantMetadataService.getClassOptions("Disease");
    }

    @GetMapping("/symptoms")
    public List<OntologyOptionDTO> getSymptoms() {
        return plantMetadataService.getClassOptions("Symptom");
    }

    @GetMapping("/preparations")
    public List<OntologyOptionDTO> getPreparations() {
        return plantMetadataService.getClassOptions("PreparationMethod");
    }

    @GetMapping("/compounds")
    public List<OntologyOptionDTO> getCompounds() {
        return plantMetadataService.getClassOptions("ChemicalCompound");
    }

    @GetMapping("/plant-parts")
    public List<OntologyOptionDTO> getPlantParts() {
        return plantMetadataService.getClassOptions("PlantPart");
    }

    @GetMapping("/conservation-statuses")
    public List<OntologyOptionDTO> getConservationStatuses() {
        return plantMetadataService.getClassOptions("ConservationStatus");
    }

    @GetMapping("/regions")
    public List<OntologyOptionDTO> getRegions() {
        return plantMetadataService.getIndividualOptions("Region");
    }

    @GetMapping("/habitats")
    public List<OntologyOptionDTO> getHabitats() {
        return plantMetadataService.getIndividualOptions("Habitat");
    }
}