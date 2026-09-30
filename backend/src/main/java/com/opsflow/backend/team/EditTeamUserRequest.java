package com.opsflow.backend.team;

import jakarta.validation.constraints.Size;


public class EditTeamUserRequest {
    @Size(max = 255)
    private String teamName;
    private String role;

    public EditTeamUserRequest(String teamName, String role) {
        this.teamName = teamName;
        this.role = role;
    }

    public String getTeamName() {
        return teamName;
    }

    public String getRole() {
        return role;
    }
}
