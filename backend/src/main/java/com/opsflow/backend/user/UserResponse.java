package com.opsflow.backend.user;

import java.time.Instant;
import java.util.UUID;

public class UserResponse {


    private UUID id;
    private String name;

    private UUID workspaceId;

    private String email;

    private  UUID teamId;

    private UserRole role;
    private Boolean isVerified;
    private Instant createdAt;
    public UserResponse(UUID id, String name, UUID workspaceId, String email, UUID team, UserRole role, Boolean isVerified, Instant createdAt) {
        this.id = id;
        this.name = name;
        this.workspaceId = workspaceId;
        this.email = email;
        this.teamId = team;
        this.role = role;
        this.isVerified = isVerified;
        this.createdAt = createdAt;
    }

    public String getName() {
        return name;
    }

    public UUID getWorkspace() {
        return workspaceId;
    }

    public UserRole getRole() {
        return role;
    }

    public UUID getTeam() {
        return teamId;
    }

    public String getEmail() {
        return email;
    }

    public Boolean getVerified() {
        return isVerified;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
