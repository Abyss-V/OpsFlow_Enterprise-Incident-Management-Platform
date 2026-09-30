package com.opsflow.backend.service;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public class CreateServiceRequest {
    @NotBlank
    @Size(max = 255)
    private String name;
    @NotNull
    private UUID team;

    public CreateServiceRequest(String name, UUID team) {
        this.name = name;

        this.team = team;
    }

    public String getName() {
        return name;
    }


    public UUID getTeam() {
        return team;
    }
}
