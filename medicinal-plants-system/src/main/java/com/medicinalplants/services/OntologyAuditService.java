package com.medicinalplants.services;

import com.medicinalplants.models.OntologyAuditLog;
import com.medicinalplants.repositories.OntologyAuditLogRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OntologyAuditService {

    private final OntologyAuditLogRepository repository;

    public OntologyAuditService(OntologyAuditLogRepository repository) {
        this.repository = repository;
    }

    public void log(String action, String plantName, String performedBy,
                    boolean success, String resultMessage) {
        repository.save(new OntologyAuditLog(action, plantName, performedBy, success, resultMessage));
    }

    public List<OntologyAuditLog> getRecent() {
        return repository.findTop50ByOrderByCreatedAtDesc();
    }

    public List<OntologyAuditLog> getForPlant(String plantName) {
        return repository.findByPlantNameOrderByCreatedAtDesc(plantName);
    }
}