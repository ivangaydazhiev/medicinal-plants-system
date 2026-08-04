package com.medicinalplants.controllers;

import com.medicinalplants.dto.PlantAddRequestDTO;
import com.medicinalplants.services.AgentCommunicationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/agents")
@CrossOrigin(origins = "*")
public class AgentController {

    private final AgentCommunicationService agentService;

    public AgentController(AgentCommunicationService agentService) {
        this.agentService = agentService;
    }

    @GetMapping("/search")
    public ResponseEntity<String> agentSearch(
            @RequestParam String type,
            @RequestParam String value) {
        String result = agentService
                .sendSearchRequest(type, value);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/recommend")
    public ResponseEntity<String> agentRecommend(
            @RequestParam String symptom) {
        String result = agentService
                .sendRecommendRequest(symptom);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/ontology/add")
    public ResponseEntity<String> addPlant(@RequestBody PlantAddRequestDTO request) {
        String result = agentService.sendOntologyAddRequest(request);
        return ResponseEntity.ok(result);
    }

    @DeleteMapping("/ontology/delete/{name}")
    public ResponseEntity<String> deletePlant(
            @PathVariable String name) {
        String result = agentService.sendOntologyDeleteRequest(name);
        return ResponseEntity.ok(result);
    }
}