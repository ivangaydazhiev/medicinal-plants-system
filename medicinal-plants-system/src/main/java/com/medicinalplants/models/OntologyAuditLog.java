package com.medicinalplants.models;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "ontology_audit_log")
public class OntologyAuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String action; // "ADD" или "DELETE"

    @Column(name = "plant_name", nullable = false)
    private String plantName;

    @Column(name = "performed_by", nullable = false)
    private String performedBy; // username на администратора

    @Column(nullable = false)
    private boolean success;

    @Column(columnDefinition = "TEXT")
    private String resultMessage;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public OntologyAuditLog() {}

    public OntologyAuditLog(String action, String plantName, String performedBy,
                            boolean success, String resultMessage) {
        this.action = action;
        this.plantName = plantName;
        this.performedBy = performedBy;
        this.success = success;
        this.resultMessage = resultMessage;
    }

    public Long getId() { return id; }
    public String getAction() { return action; }
    public String getPlantName() { return plantName; }
    public String getPerformedBy() { return performedBy; }
    public boolean isSuccess() { return success; }
    public String getResultMessage() { return resultMessage; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}