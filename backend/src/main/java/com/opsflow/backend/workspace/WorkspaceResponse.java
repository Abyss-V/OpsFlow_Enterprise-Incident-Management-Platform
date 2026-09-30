package com.opsflow.backend.workspace;



import java.util.UUID;

public class WorkspaceResponse {

    private UUID id;
    private String name;
    private String companyName;
    private String companyEmail;
    private String country;

    public WorkspaceResponse(UUID id, String name, String companyName, String companyEmail, String country) {
        this.id = id;
        this.name = name;
        this.companyName = companyName;

        this.companyEmail = companyEmail;
        this.country = country;
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }



    public String getCompanyEmail() {
        return companyEmail;
    }

    public String getCountry() {
        return country;
    }

    public String getCompanyName() {
        return companyName;
    }


}
