package com.medicinalplants.repositories;

import com.medicinalplants.models.OntologyAuditLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OntologyAuditLogRepository extends JpaRepository<OntologyAuditLog, Long> {
    List<OntologyAuditLog> findTop50ByOrderByCreatedAtDesc();
    List<OntologyAuditLog> findByPlantNameOrderByCreatedAtDesc(String plantName);
}