package com.opsflow.backend.team;

import java.time.Instant;
import java.util.UUID;

public class TeamResponse {
    private UUID id;
    private UUID workspaceId;
    private String name;
    private UUID serviceId;
    private Instant createdAt;

    public TeamResponse(UUID id, UUID workspaceId, String name, UUID serviceId, Instant createdAt) {
        this.id = id;
        this.workspaceId = workspaceId;
        this.name = name;
        this.serviceId = serviceId;
        this.createdAt = createdAt;
    }

    public UUID getId() {
        return id;
    }

    public UUID getWorkspaceId() {
        return workspaceId;
    }

    public String getName() {
        return name;
    }

    public UUID getServiceId() {
        return serviceId;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
