package com.opsflow.backend.incident;



import java.time.Instant;
import java.util.UUID;

public class IncidentResponse {
    private UUID id;
    private String title;
    private String description;
    private Status status;
    private Instant createdAt;
    private Long version;
    private UUID workspaceId;
    private UUID reporterId;
    private UUID serviceId;
    private UUID ownerId;
    private UUID assignedTeamId;
    private Severity severity;
    private Priority priority;
    private Instant closedAt;
    private Instant resolvedAt;
    private String resolution;

    public IncidentResponse(UUID id, String title, String description, Status status, Instant createdAt, Long version, UUID workspace_id, UUID reporter, UUID service, UUID owner, UUID assignedTeam, Severity severity, Priority priority, Instant closedAt, Instant resolvedAt, String resolution) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.status = status;
        this.createdAt = createdAt;
        this.version = version;
        this.workspaceId = workspace_id;
        this.reporterId = reporter;
        this.serviceId = service;
        this.ownerId = owner;
        this.assignedTeamId = assignedTeam;
        this.severity = severity;
        this.priority = priority;
        this.closedAt = closedAt;
        this.resolvedAt = resolvedAt;
        this.resolution = resolution;
    }

    public Status getStatus() {
        return status;
    }

    public String getTitle() {
        return title;
    }

    public UUID getId() {
        return id;
    }

    public Long getVersion() {
        return version;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public String getDescription() {
        return description;
    }

    public UUID getWorkspace() {
        return workspaceId;
    }


    public UUID getReporter() {
        return reporterId;
    }



    public UUID getService() {
        return serviceId;
    }

    public UUID getOwner() {
        return ownerId;
    }

    public UUID getAssignedTeam() {
        return assignedTeamId;
    }

    public Severity getSeverity() {
        return severity;
    }

    public Priority getPriority() {
        return priority;
    }

    public Instant getClosedAt() {
        return closedAt;
    }

    public Instant getResolvedAt() {
        return resolvedAt;
    }

    public String getResolution() {
        return resolution;
    }
}
