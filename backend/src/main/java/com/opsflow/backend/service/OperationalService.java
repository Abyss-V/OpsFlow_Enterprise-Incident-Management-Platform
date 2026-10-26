package com.opsflow.backend.service;

import com.opsflow.backend.team.Team;
import com.opsflow.backend.workspace.Workspace;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "services")
public class OperationalService {
    @Id
    @GeneratedValue(strategy= GenerationType.UUID)
    private UUID id;
    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="workspace_id",nullable=false)
    private Workspace workspace;
    @Column(nullable=false,length=255)
    private String name;
    @OneToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="responsible_team_id",nullable = false,unique = true)
    private Team responsibleTeam;
    @Column(nullable=false,name="created_at")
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

    public Workspace getWorkspace() {
        return workspace;
    }

    public void setWorkspace(Workspace workspace) {
        this.workspace = workspace;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Team getResponsibleTeam() {
        return responsibleTeam;
    }

    public void setResponsibleTeam(Team responsibleTeam) {
        this.responsibleTeam = responsibleTeam;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
