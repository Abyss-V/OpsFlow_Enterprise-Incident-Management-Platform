package com.opsflow.backend.user;

import jakarta.validation.constraints.Size;

public class EditUserPrivilegedRequest {




    @Size(max = 255)
    private String newTeamName;

    public EditUserPrivilegedRequest( String newTeamName) {


        this.newTeamName = newTeamName;
    }


    public String getNewTeamName() {
        return newTeamName;
    }
}
