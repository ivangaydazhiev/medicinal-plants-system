package com.medicinalplants.controllers;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.medicinalplants.dto.PlantDTO;
import com.medicinalplants.dto.PlantSearchResultDTO;
import com.medicinalplants.dto.PlantSummaryDTO;
import com.medicinalplants.models.User;
import com.medicinalplants.services.AgentCommunicationService;
import com.medicinalplants.services.PlantMetadataService;
import com.medicinalplants.services.PlantQueryService;
import com.medicinalplants.services.PlantSearchService;
import com.medicinalplants.services.SearchHistoryService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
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
    private final SearchHistoryService searchHistoryService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public PlantController(PlantQueryService plantQueryService,
                           PlantSearchService plantSearchService,
                           PlantMetadataService plantMetadataService,
                           AgentCommunicationService agentCommunicationService,
                           SearchHistoryService searchHistoryService) {
        this.plantQueryService = plantQueryService;
        this.plantSearchService = plantSearchService;
        this.plantMetadataService = plantMetadataService;
        this.agentCommunicationService = agentCommunicationService;
        this.searchHistoryService = searchHistoryService;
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
    public List<PlantSearchResultDTO> getPlantsByDisease(
            @PathVariable String disease, @AuthenticationPrincipal User user) {
        return searchViaAgent("disease", disease, "DISEASE", user);
    }

    @GetMapping("/by-symptom/{symptom}")
    public List<PlantSearchResultDTO> getPlantsBySymptom(
            @PathVariable String symptom, @AuthenticationPrincipal User user) {
        return searchViaAgent("symptom", symptom, "SYMPTOM", user);
    }

    @GetMapping("/by-region/{region}")
    public List<PlantSearchResultDTO> getPlantsByRegion(
            @PathVariable String region, @AuthenticationPrincipal User user) {
        return searchViaAgent("region", region, "REGION", user);
    }

    @GetMapping("/by-property/{property}")
    public List<PlantSearchResultDTO> getPlantsByProperty(
            @PathVariable String property, @AuthenticationPrincipal User user) {
        return searchViaAgent("property", property, "PROPERTY", user);
    }

    @GetMapping("/by-symptom-disease")
    public List<PlantSearchResultDTO> getPlantsBySymptomAndDisease(
            @RequestParam(required = false) String symptom,
            @RequestParam(required = false) String disease,
            @AuthenticationPrincipal User user) {
        String combined = (symptom == null ? "" : symptom) + "|" + (disease == null ? "" : disease);
        return searchViaAgent("symptom_disease", combined, "SYMPTOM_DISEASE", user);
    }

    @GetMapping("/by-conservation-status/{status}")
    public List<PlantSearchResultDTO> getPlantsByConservationStatus(
            @PathVariable String status, @AuthenticationPrincipal User user) {
        return searchViaAgent("conservation", status, "CONSERVATION", user);
    }

    @GetMapping("/toxic")
    public List<PlantSearchResultDTO> getToxicPlants(@AuthenticationPrincipal User user) {
        return searchViaAgent("toxic", "all", "TOXIC", user);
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

    private List<PlantSearchResultDTO> searchViaAgent(String type, String value,
                                                      String historyType, User user) {
        String raw = agentCommunicationService.sendSearchRequest(type, value);

        if (raw == null || !raw.startsWith(JSON_PREFIX)) {
            System.err.println("[PlantController] Неочакван отговор от агента: " + raw);
            return List.of();
        }

        try {
            String json = raw.substring(JSON_PREFIX.length());
            List<PlantSearchResultDTO> results =
                    objectMapper.readValue(json, new TypeReference<List<PlantSearchResultDTO>>() {});
            searchHistoryService.save(historyType, value, results.size(), user);
            return results;
        } catch (Exception e) {
            System.err.println("[PlantController] Грешка при парсване на JSON от агента: " + e.getMessage());
            return List.of();
        }
    }
}