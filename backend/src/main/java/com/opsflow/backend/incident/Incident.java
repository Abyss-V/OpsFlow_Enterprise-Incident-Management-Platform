package com.opsflow.backend.incident;

import com.opsflow.backend.service.OperationalService;
import com.opsflow.backend.team.Team;
import com.opsflow.backend.user.UserAccount;
import com.opsflow.backend.workspace.Workspace;
import jakarta.persistence.*;
import java.util.UUID;

import java.time.Instant;

@Entity
@Table(name = "incidents")
public class Incident
{

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(nullable = false)
    private UUID id;
    @Column(nullable = false)
    private String title;
    @Column(nullable = false,columnDefinition = "TEXT")
    private String description;
    @Column(nullable = false,length = 50)
    @Enumerated(EnumType.STRING)
    private Status status;
    @Column(name="created_at",nullable = false)
    private Instant createdAt = Instant.now();
    @Column(nullable = false)
    @Version
    private Long version;
    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="workspace_id",nullable=false)
    private Workspace workspace;
    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="reporter_id",nullable=false)
    private UserAccount reporter;
    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="service_id",nullable=false)
    private OperationalService service;
    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="owner_id",nullable=true)
    private UserAccount owner;
    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="assigned_team_id",nullable=false)
    private Team assignedTeam;

    @Column(nullable=false,length=50)
    @Enumerated(EnumType.STRING)
    private Severity severity;
    @Column(nullable=false,length=50)
    @Enumerated(EnumType.STRING)
    private Priority priority;
    @Column(name="closed_at",nullable=true)
    private Instant closedAt;

    @Column(name="resolved_at",nullable=true)
    private Instant resolvedAt;

    @Column(nullable=true,columnDefinition="TEXT")
    private String resolution;


    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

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

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Workspace getWorkspace() {
        return workspace;
    }

    public void setWorkspace(Workspace workspace) {
        this.workspace = workspace;
    }

    public UserAccount getReporter() {
        return reporter;
    }

    public void setReporter(UserAccount reporter) {
        this.reporter = reporter;
    }

    public OperationalService getService() {
        return service;
    }

    public void setService(OperationalService service) {
        this.service = service;
    }

    public UserAccount getOwner() {
        return owner;
    }

    public void setOwner(UserAccount owner) {
        this.owner = owner;
    }

    public Team getAssignedTeam() {
        return assignedTeam;
    }

    public void setAssignedTeam(Team assignedTeam) {
        this.assignedTeam = assignedTeam;
    }

    public Severity getSeverity() {
        return severity;
    }

    public void setSeverity(Severity severity) {
        this.severity = severity;
    }

    public Priority getPriority() {
        return priority;
    }

    public void setPriority(Priority priority) {
        this.priority = priority;
    }

    public Instant getClosedAt() {
        return closedAt;
    }

    public void setClosedAt(Instant closedAt) {
        this.closedAt = closedAt;
    }

    public Instant getResolvedAt() {
        return resolvedAt;
    }

    public void setResolvedAt(Instant resolvedAt) {
        this.resolvedAt = resolvedAt;
    }

    public String getResolution() {
        return resolution;
    }

    public void setResolution(String resolution) {
        this.resolution = resolution;
    }

}