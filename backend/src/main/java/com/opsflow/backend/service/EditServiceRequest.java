package com.opsflow.backend.service;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public class EditServiceRequest {

    @Size(max = 255)
    @NotBlank
    private String name;
    private UUID team;


    public EditServiceRequest(String name, UUID team) {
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
