package com.opsflow.backend.incident;

import com.opsflow.backend.user.UserAccount;
import com.opsflow.backend.user.UserResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;


import java.util.List;
import java.util.UUID;
@CrossOrigin(origins = "http://localhost:5173")
@RestController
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
    @PutMapping("{workspaceId}/incidents/{incidentId}")

    public IncidentResponse editIncident(@PathVariable UUID workspaceId,@PathVariable UUID incidentId,@Valid @RequestBody EditIncidentRequest editIncidentRequest) {
        Incident incident = incidentService.editIncident(workspaceId,incidentId,editIncidentRequest);
        return new IncidentResponse(incident.getId(),incident.getTitle(),incident.getDescription(),incident.getStatus(),incident.getCreatedAt(),incident.getVersion(), incident.getWorkspace().getId(),
                incident.getReporter().getId(), incident.getService().getId(), incident.getOwner() != null ? incident.getOwner().getId():null, incident.getAssignedTeam().getId(), incident.getSeverity(), incident.getPriority(), incident.getClosedAt(), incident.getResolvedAt(), incident.getResolution());
    }
    @GetMapping("{workspaceId}/incidents")
    public IncidentPageResponse getIncidents(@PathVariable UUID workspaceId,@RequestParam(required = false) String cursor,@RequestParam(defaultValue = "50")int size)
    {
        IncidentPage page = incidentService.getIncidents(workspaceId,cursor,size);
        List<IncidentResponse> items = page.items().stream().map(incident -> new IncidentResponse(incident.getId(),incident.getTitle(),incident.getDescription(),incident.getStatus(),incident.getCreatedAt(),incident.getVersion(), incident.getWorkspace().getId(),
                incident.getReporter().getId(), incident.getService().getId(), incident.getOwner() != null ? incident.getOwner().getId():null, incident.getAssignedTeam().getId(), incident.getSeverity(), incident.getPriority(), incident.getClosedAt(), incident.getResolvedAt(), incident.getResolution())).toList();
        return new IncidentPageResponse(items, page.nextCursor());
    }
    @GetMapping("{workspaceId}/users/{userId}/incidents")
    public IncidentPageResponse getUserIncidents(@PathVariable UUID workspaceId,@PathVariable UUID userId,@RequestParam(required = false) String cursor,@RequestParam(defaultValue = "50")int size)
    {
        IncidentPage page = incidentService.getUserIncidents(workspaceId,userId,cursor,size);
        List<IncidentResponse> items = page.items().stream().map(incident -> new IncidentResponse(incident.getId(),incident.getTitle(),incident.getDescription(),incident.getStatus(),incident.getCreatedAt(),incident.getVersion(), incident.getWorkspace().getId(),
                incident.getReporter().getId(), incident.getService().getId(), incident.getOwner() != null ? incident.getOwner().getId():null, incident.getAssignedTeam().getId(), incident.getSeverity(), incident.getPriority(), incident.getClosedAt(), incident.getResolvedAt(), incident.getResolution())).toList();
        return new IncidentPageResponse(items, page.nextCursor());
    }
    @GetMapping("{workspaceId}/incidents/{incidentId}")
    public IncidentResponse getIncident(@PathVariable UUID workspaceId, @PathVariable UUID incidentId)
    {
        Incident incident = incidentService.getIncident(workspaceId,incidentId);
        return  new IncidentResponse(incident.getId(),incident.getTitle(),incident.getDescription(),incident.getStatus(),incident.getCreatedAt(),incident.getVersion(), incident.getWorkspace().getId(),
                incident.getReporter().getId(), incident.getService().getId(), incident.getOwner() != null ? incident.getOwner().getId():null, incident.getAssignedTeam().getId(), incident.getSeverity(), incident.getPriority(), incident.getClosedAt(), incident.getResolvedAt(), incident.getResolution());
    }
    @GetMapping("{workspaceId}/incidents/{incidentId}/ownership")
    private List<UserResponse> OwnerShip(@PathVariable UUID workspaceId,@PathVariable UUID incidentId)
    {
        return incidentService.findOwnerShip(workspaceId,incidentId).stream().map(user->  new UserResponse(user.getId(),user.getName(),user.getWorkspace()!=null?user.getWorkspace().getId():null,user.getEmail(),user.getTeam()!=null?user.getTeam().getId():null,user.getRole(),user.getVerified(),user.getCreatedAt())).toList();
    }
    @PutMapping("{workspaceId}/incidents/{incidentId}/ownership/assign")
    private UserResponse assignOwnership(@PathVariable UUID workspaceId,@PathVariable UUID incidentId)
    {
        UserAccount user = incidentService.addOwnership(workspaceId,incidentId);
        return new UserResponse(user.getId(),user.getName(),user.getWorkspace()!=null?user.getWorkspace().getId():null,user.getEmail(),user.getTeam()!=null?user.getTeam().getId():null,user.getRole(),user.getVerified(),user.getCreatedAt());

    }
    @PostMapping("{workspaceId}/incidents/{incidentId}/reclassify")
    private IncidentResponse reclassifyIncident(@PathVariable UUID workspaceId,@PathVariable UUID incidentId,@RequestBody String serviceName)
    {
        Incident incident = incidentService.reclassifyService(workspaceId,incidentId,serviceName);
        return  new IncidentResponse(incident.getId(),incident.getTitle(),incident.getDescription(),incident.getStatus(),incident.getCreatedAt(),incident.getVersion(), incident.getWorkspace().getId(),
                incident.getReporter().getId(), incident.getService().getId(), incident.getOwner() != null ? incident.getOwner().getId():null, incident.getAssignedTeam().getId(), incident.getSeverity(), incident.getPriority(), incident.getClosedAt(), incident.getResolvedAt(), incident.getResolution());
    }
    @PutMapping("{workspaceId}/incidents/{incidentId}/solve")
    private IncidentResponse solveIncident(@PathVariable UUID workspaceId,@PathVariable UUID incidentId , @RequestBody @NotBlank(message = "Description can't be blank") String solvingDescription)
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
