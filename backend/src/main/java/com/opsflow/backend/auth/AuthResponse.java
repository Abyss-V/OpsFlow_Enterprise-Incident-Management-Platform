package com.opsflow.backend.auth;

import com.opsflow.backend.user.UserRole;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public class AuthResponse {


    @NotBlank
    private String name;
    @NotBlank
    private String email;
    @NotNull
    private UUID workspaceId;

    @NotNull
    private UserRole role;

    public AuthResponse(String name, String email, UUID workspaceId, UserRole role) {
        this.name = name;
        this.email = email;
        this.workspaceId = workspaceId;
        this.role = role;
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

    public String getEmail() {
        return email;
    }
}
