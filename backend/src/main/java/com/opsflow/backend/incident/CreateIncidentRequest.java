package com.opsflow.backend.incident;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public class CreateIncidentRequest {
    @NotBlank
    @Size(max=255)
    private String title;
    @NotBlank
    private String description;
    @NotNull
    private Severity severity;
    @NotNull
    private UUID service;



    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Severity getSeverity() {
        return severity;
    }

    public void setSeverity(Severity severity) {
        this.severity = severity;
    }


    public UUID getService() {
        return service;
    }

    public void setService(UUID service) {
        this.service = service;
    }






}
