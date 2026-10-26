package com.opsflow.backend.incident;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;


public class EditIncidentRequest {

    @Size(max=255)
    private String title;

    private String description;

    private Severity severity;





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



}
