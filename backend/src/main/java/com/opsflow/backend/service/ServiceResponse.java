package com.opsflow.backend.service;


import java.time.Instant;
import java.util.UUID;

public class ServiceResponse {

    private UUID id;
    private UUID workspace;

    private String name;

    private UUID responsibleTeam;

    private Instant createdAt;

    public ServiceResponse(UUID id, UUID workspace, String name, UUID responsibleTeam, Instant createdAt) {
        this.id = id;
        this.workspace = workspace;
        this.name = name;
        this.responsibleTeam = responsibleTeam;
        this.createdAt = createdAt;
    }

    public UUID getWorkspace() {
        return workspace;
    }

    public String getName() {
        return name;
    }

    public UUID getResponsibleTeam() {
        return responsibleTeam;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }
}
