package com.medicinalplants.controllers;

import com.medicinalplants.dto.PlantAddRequestDTO;
import com.medicinalplants.models.OntologyAuditLog;
import com.medicinalplants.models.User;
import com.medicinalplants.services.AgentCommunicationService;
import com.medicinalplants.services.OntologyAuditService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/agents")
public class AgentController {

    private final AgentCommunicationService agentService;
    private final OntologyAuditService auditService;

    public AgentController(AgentCommunicationService agentService,
                           OntologyAuditService auditService) {
        this.agentService = agentService;
        this.auditService = auditService;
    }

    @GetMapping("/search")
    public ResponseEntity<String> agentSearch(
            @RequestParam String type,
            @RequestParam String value) {
        String result = agentService.sendSearchRequest(type, value);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/recommend")
    public ResponseEntity<String> agentRecommend(
            @RequestParam String symptom,
            @AuthenticationPrincipal User user) {

        Long userId = (user != null) ? user.getId() : null;
        String result = agentService.sendRecommendRequest(symptom, userId);
        // history се записва вътре в RecommendationAgent — не дублирай тук
        return ResponseEntity.ok(result);
    }

    @PostMapping("/ontology/add")
    public ResponseEntity<String> addPlant(
            @RequestBody PlantAddRequestDTO request,
            @AuthenticationPrincipal User admin) {

        String result = agentService.sendOntologyAddRequest(request);
        boolean success = result != null && result.startsWith("УСПЕХ");

        auditService.log("ADD", request.getName(), admin.getUsername(), success, result);

        return ResponseEntity.ok(result);
    }

    @DeleteMapping("/ontology/delete/{name}")
    public ResponseEntity<String> deletePlant(
            @PathVariable String name,
            @AuthenticationPrincipal User admin) {

        String result = agentService.sendOntologyDeleteRequest(name);
        boolean success = result != null && result.startsWith("УСПЕХ");

        auditService.log("DELETE", name, admin.getUsername(), success, result);

        return ResponseEntity.ok(result);
    }

    @GetMapping("/ontology/audit")
    public List<OntologyAuditLog> getAuditLog() {
        return auditService.getRecent();
    }
}