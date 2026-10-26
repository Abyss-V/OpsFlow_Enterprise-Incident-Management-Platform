package com.opsflow.backend.service;


import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import java.util.UUID;
@CrossOrigin(origins = "http://localhost:5173")
@RestController
@RequestMapping("/api/workspaces")
public class ServiceController {
    private final ServiceCatalogService serviceCatalogService;

    public ServiceController(ServiceCatalogService serviceCatalogService) {
        this.serviceCatalogService = serviceCatalogService;
    }

    @PostMapping("{workspaceId}/services")
    @ResponseStatus(HttpStatus.CREATED)
    public ServiceResponse createService(@PathVariable UUID workspaceId, @Valid @RequestBody CreateServiceRequest createServiceRequest)
    {
        OperationalService service  = serviceCatalogService.createService(workspaceId,createServiceRequest);
        return new ServiceResponse(service.getId(),service.getWorkspace().getId(),service.getName(),service.getResponsibleTeam().getId(),service.getCreatedAt());
    }
    @PutMapping("{workspaceId}/services/{serviceId}")
    public ServiceResponse editService(@PathVariable UUID workspaceId,@PathVariable UUID serviceId, @Valid @RequestBody EditServiceRequest editServiceRequest)
    {
        OperationalService service  = serviceCatalogService.editService(workspaceId,serviceId,editServiceRequest);
        return new ServiceResponse(service.getId(),service.getWorkspace().getId(),service.getName(),service.getResponsibleTeam().getId(),service.getCreatedAt());
    }
    @DeleteMapping("{workspaceId}/services/{serviceId}")
    public ResponseEntity removeService(@PathVariable UUID workspaceId, @PathVariable UUID serviceId)
    {
        Boolean removed = serviceCatalogService.removeService(workspaceId,serviceId);
        if(removed)
        {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
    @GetMapping("{workspaceId}/services")
    public List<ServiceResponse> getServices(@PathVariable UUID workspaceId)
    {
        List<OperationalService> services =  serviceCatalogService.getServices(workspaceId);
        return services.stream().map(service-> new ServiceResponse(service.getId(),service.getWorkspace().getId(),service.getName(),service.getResponsibleTeam().getId(),service.getCreatedAt())).toList();
    }
    @GetMapping("{workspaceId}/services/{serviceId}")
    public ServiceResponse getServices(@PathVariable UUID workspaceId,@PathVariable UUID serviceId)
    {
        OperationalService service =  serviceCatalogService.getService(workspaceId,serviceId);
        return new ServiceResponse(service.getId(),service.getWorkspace().getId(),service.getName(),service.getResponsibleTeam().getId(),service.getCreatedAt());
    }
}
