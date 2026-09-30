package com.opsflow.backend.incident;

import com.opsflow.backend.user.UserAccount;
import com.opsflow.backend.user.UserResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;


import java.util.List;
import java.util.UUID;

@RestController
@CrossOrigin
@RequestMapping("/api/workspaces")
public class IncidentController {
    private final IncidentService incidentService;
    public IncidentController(IncidentService incidentService)
    {
        this.incidentService = incidentService;
    }
    @PostMapping("{workspaceId}/incidents")
    @ResponseStatus(HttpStatus.CREATED)
    public IncidentResponse createIncident(@PathVariable UUID workspaceId,@Valid @RequestBody CreateIncidentRequest incidentrequest) {
        Incident incident = incidentService.createIncident(workspaceId,incidentrequest);
        return new IncidentResponse(incident.getId(),incident.getTitle(),incident.getDescription(),incident.getStatus(),incident.getCreatedAt(),incident.getVersion(), incident.getWorkspace().getId(),
                incident.getReporter().getId(), incident.getService().getId(), incident.getOwner() != null ? incident.getOwner().getId():null, incident.getAssignedTeam().getId(), incident.getSeverity(), incident.getPriority(), incident.getClosedAt(), incident.getResolvedAt(), incident.getResolution());
    }
    @PutMapping("{workspaceId}/incidents/{incidentId}/edit")

    public IncidentResponse editIncident(@PathVariable UUID workspaceId,@PathVariable UUID incidentId,@Valid @RequestBody EditIncidentRequest editIncidentRequest) {
        Incident incident = incidentService.editIncident(workspaceId,incidentId,editIncidentRequest);
        return new IncidentResponse(incident.getId(),incident.getTitle(),incident.getDescription(),incident.getStatus(),incident.getCreatedAt(),incident.getVersion(), incident.getWorkspace().getId(),
                incident.getReporter().getId(), incident.getService().getId(), incident.getOwner() != null ? incident.getOwner().getId():null, incident.getAssignedTeam().getId(), incident.getSeverity(), incident.getPriority(), incident.getClosedAt(), incident.getResolvedAt(), incident.getResolution());
    }
    @GetMapping("{workspaceId}/incidents")
    public List<IncidentResponse> getIncidents(@PathVariable UUID workspaceId)
    {
        List<Incident> incidents = incidentService.getIncidents(workspaceId);
        return incidents.stream().map(incident -> new IncidentResponse(incident.getId(),incident.getTitle(),incident.getDescription(),incident.getStatus(),incident.getCreatedAt(),incident.getVersion(), incident.getWorkspace().getId(),
                incident.getReporter().getId(), incident.getService().getId(), incident.getOwner() != null ? incident.getOwner().getId():null, incident.getAssignedTeam().getId(), incident.getSeverity(), incident.getPriority(), incident.getClosedAt(), incident.getResolvedAt(), incident.getResolution())).toList();
    }
    @GetMapping("{workspaceId}/incidents/{incidentId}")
    public IncidentResponse getIncidents(@PathVariable UUID workspaceId,@PathVariable UUID incidentId)
    {
        Incident incident = incidentService.getIncident(workspaceId,incidentId);
        return  new IncidentResponse(incident.getId(),incident.getTitle(),incident.getDescription(),incident.getStatus(),incident.getCreatedAt(),incident.getVersion(), incident.getWorkspace().getId(),
                incident.getReporter().getId(), incident.getService().getId(), incident.getOwner() != null ? incident.getOwner().getId():null, incident.getAssignedTeam().getId(), incident.getSeverity(), incident.getPriority(), incident.getClosedAt(), incident.getResolvedAt(), incident.getResolution());
    }
    @GetMapping("{workspaceId}/incidents/{incidentId}/ownership")
    private List<UserResponse> OnwnerShip(@PathVariable UUID workspaceId,@PathVariable UUID incidentId)
    {
        return incidentService.findOwnerShip(workspaceId,incidentId).stream().map(user->  new UserResponse(user.getId(),user.getName(),user.getWorkspace()!=null?user.getWorkspace().getId():null,user.getEmail(),user.getTeam()!=null?user.getTeam().getId():null,user.getRole(),user.getVerified())).toList();
    }
    @PutMapping("{workspaceId}/incidents/{incidentId}/ownership/assign")
    private UserResponse assignOwnership(@PathVariable UUID workspaceId,@PathVariable UUID incidentId)
    {
        UserAccount user = incidentService.addOwnership(workspaceId,incidentId);
        return new UserResponse(user.getId(),user.getName(),user.getWorkspace()!=null?user.getWorkspace().getId():null,user.getEmail(),user.getTeam()!=null?user.getTeam().getId():null,user.getRole(),user.getVerified());

    }
    @PostMapping("{workspaceId}/incidents/{incidentId}/reclassify")
    private IncidentResponse reclassifyIncident(@PathVariable UUID workspaceId,@PathVariable UUID incidentId,@RequestBody String serviceName)
    {
        Incident incident = incidentService.reclassifyService(workspaceId,incidentId,serviceName);
        return  new IncidentResponse(incident.getId(),incident.getTitle(),incident.getDescription(),incident.getStatus(),incident.getCreatedAt(),incident.getVersion(), incident.getWorkspace().getId(),
                incident.getReporter().getId(), incident.getService().getId(), incident.getOwner() != null ? incident.getOwner().getId():null, incident.getAssignedTeam().getId(), incident.getSeverity(), incident.getPriority(), incident.getClosedAt(), incident.getResolvedAt(), incident.getResolution());
    }
    @PutMapping("{workspaceId}/incidents/{incidentId}/solve")
    private IncidentResponse solveIncident(@PathVariable UUID workspaceId,@PathVariable UUID incidentId , @RequestBody String solvingDescription)
    {
        Incident incident = incidentService.solveIncident(workspaceId,incidentId,solvingDescription);
        return  new IncidentResponse(incident.getId(),incident.getTitle(),incident.getDescription(),incident.getStatus(),incident.getCreatedAt(),incident.getVersion(), incident.getWorkspace().getId(),
                incident.getReporter().getId(), incident.getService().getId(), incident.getOwner() != null ? incident.getOwner().getId():null, incident.getAssignedTeam().getId(), incident.getSeverity(), incident.getPriority(), incident.getClosedAt(), incident.getResolvedAt(), incident.getResolution());
    }
    @PutMapping("{workspaceId}/incidents/{incidentId}/close")
    private IncidentResponse closeIncident(@PathVariable UUID workspaceId,@PathVariable UUID incidentId)
    {
        Incident incident = incidentService.closeIncident(workspaceId,incidentId);
        return  new IncidentResponse(incident.getId(),incident.getTitle(),incident.getDescription(),incident.getStatus(),incident.getCreatedAt(),incident.getVersion(), incident.getWorkspace().getId(),
                incident.getReporter().getId(), incident.getService().getId(), incident.getOwner() != null ? incident.getOwner().getId():null, incident.getAssignedTeam().getId(), incident.getSeverity(), incident.getPriority(), incident.getClosedAt(), incident.getResolvedAt(), incident.getResolution());
    }

}
