package com.medicinalplants.controllers;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.medicinalplants.dto.PlantDTO;
import com.medicinalplants.dto.PlantSearchResultDTO;
import com.medicinalplants.dto.PlantSummaryDTO;
import com.medicinalplants.services.AgentCommunicationService;
import com.medicinalplants.services.PlantMetadataService;
import com.medicinalplants.services.PlantQueryService;
import com.medicinalplants.services.PlantSearchService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/plants")
@CrossOrigin(origins = "*")
public class PlantController {

    private static final String JSON_PREFIX = "RESULTS_JSON:";

    private final PlantQueryService plantQueryService;
    private final PlantSearchService plantSearchService;
    private final PlantMetadataService plantMetadataService;
    private final AgentCommunicationService agentCommunicationService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public PlantController(PlantQueryService plantQueryService,
                           PlantSearchService plantSearchService,
                           PlantMetadataService plantMetadataService,
                           AgentCommunicationService agentCommunicationService) {
        this.plantQueryService = plantQueryService;
        this.plantSearchService = plantSearchService;
        this.plantMetadataService = plantMetadataService;
        this.agentCommunicationService = agentCommunicationService;
    }

    @GetMapping
    public List<PlantSummaryDTO> getAllPlants() {
        return plantQueryService.getAllPlantsSummary();
    }

    @GetMapping("/{name}")
    public ResponseEntity<PlantDTO> getPlantByName(@PathVariable String name) {
        PlantDTO plant = plantQueryService.getPlantByName(name);
        if (plant == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(plant);
    }

    @GetMapping("/by-disease/{disease}")
    public List<PlantSearchResultDTO> getPlantsByDisease(@PathVariable String disease) {
        return searchViaAgent("disease", disease);
    }

    @GetMapping("/by-symptom/{symptom}")
    public List<PlantSearchResultDTO> getPlantsBySymptom(@PathVariable String symptom) {
        return searchViaAgent("symptom", symptom);
    }

    @GetMapping("/by-region/{region}")
    public List<PlantSearchResultDTO> getPlantsByRegion(@PathVariable String region) {
        return searchViaAgent("region", region);
    }

    @GetMapping("/by-property/{property}")
    public List<PlantSearchResultDTO> getPlantsByProperty(@PathVariable String property) {
        return searchViaAgent("property", property);
    }

    @GetMapping("/diseases")
    public List<String> getAllDiseases() {
        return plantSearchService.getAllDiseases();
    }

    @GetMapping("/symptoms")
    public List<String> getAllSymptoms() {
        return plantSearchService.getAllSymptoms();
    }

    @GetMapping("/properties")
    public List<String> getAllProperties() {
        return plantSearchService.getAllProperties();
    }

    private List<PlantSearchResultDTO> searchViaAgent(String type, String value) {
        String raw = agentCommunicationService.sendSearchRequest(type, value);

        if (raw == null || !raw.startsWith(JSON_PREFIX)) {
            System.err.println("[PlantController] Неочакван отговор от агента: " + raw);
            return List.of();
        }

        try {
            String json = raw.substring(JSON_PREFIX.length());
            return objectMapper.readValue(json, new TypeReference<List<PlantSearchResultDTO>>() {});
        } catch (Exception e) {
            System.err.println("[PlantController] Грешка при парсване на JSON от агента: " + e.getMessage());
            return List.of();
        }
    }
}