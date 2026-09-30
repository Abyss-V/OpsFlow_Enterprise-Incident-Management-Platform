package com.opsflow.backend.workspace;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class CreateWorkspaceRequest {
    @NotBlank
    @Size(max = 255)
    private String name;
    @NotBlank
    @Size(max = 255)
    private String companyName;
    @NotBlank
    @Size(max = 255)
    @Email
    private String companyEmail;
    @NotBlank
    @Size(max = 255)
    private String country;

    public CreateWorkspaceRequest(String name, String companyName  , String companyEmail, String country) {
        this.name = name;
        this.companyName = companyName ;
        this.companyEmail = companyEmail;
        this.country = country;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }


    public String getcompanyEmail() {
        return companyEmail;
    }

    public void setcompanyEmail(String companyEmail) {
        this.companyEmail = companyEmail;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }
}
