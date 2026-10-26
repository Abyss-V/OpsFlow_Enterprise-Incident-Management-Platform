package com.opsflow.backend.team;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;


public class EditTeamRequest {

    @Size(max = 255)
    @NotBlank
    private String teamName;

    public EditTeamRequest(String teamName) {

        this.teamName = teamName;
    }

    public String getTeamName() {
        return teamName;
    }
}
