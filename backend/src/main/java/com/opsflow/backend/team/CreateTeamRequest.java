package com.opsflow.backend.team;

import com.opsflow.backend.workspace.Workspace;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.apache.catalina.Service;

import java.util.UUID;

public class CreateTeamRequest {
    @NotBlank
    @Size(max=255)
    private String name;

    public CreateTeamRequest(UUID workspaceId, String name) {
        this.name = name;
    }
    public String getName() {
        return name;
    }
}
