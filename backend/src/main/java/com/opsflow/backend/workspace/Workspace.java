package com.opsflow.backend.workspace;

import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "workspaces")
public class Workspace {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, length = 255)
    private String name;
    @Column(nullable = false,name = "company_name", length = 255)
    private String companyName;
    @Column(nullable = false,name = "company_email", length = 255)
    private String companyEmail;
    @Column(nullable = false, length = 255)
    private String country;


    @Column(nullable = false, name = "created_at")
    private Instant createdAt = Instant.now();
    @Version
    @Column(nullable=false)
    private Long version;


    public Long getVersion() {
        return version;
    }

    public void setVersion(Long version) {
        this.version = version;
    }
    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }


    public String getcompanyEmail() {
        return companyEmail;
    }

    public String getCountry() {
        return country;
    }

    public void setcompanyEmail(String companyEmail) {
        this.companyEmail = companyEmail;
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