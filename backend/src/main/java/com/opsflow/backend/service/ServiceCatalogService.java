package com.opsflow.backend.service;

import com.opsflow.backend.exception.*;
import com.opsflow.backend.incident.Incident;
import com.opsflow.backend.incident.IncidentRepository;
import com.opsflow.backend.team.Team;
import com.opsflow.backend.team.TeamRepository;
import com.opsflow.backend.user.UserAccount;
import com.opsflow.backend.user.UserAccountRepository;
import com.opsflow.backend.workspace.Workspace;
import com.opsflow.backend.workspace.WorkspaceRepository;
import jakarta.transaction.Transactional;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;

import java.util.UUID;


@Service
public class ServiceCatalogService {
    private final WorkspaceRepository workspaceRepository;
    private final UserAccountRepository userAccountRepository;
    private final TeamRepository teamRepository;
    private final ServiceRepository ServiceRepository;
    private final IncidentRepository incidentRepository;
    public ServiceCatalogService(WorkspaceRepository workspaceRepository, UserAccountRepository userAccountRepository, TeamRepository teamRepository, ServiceRepository ServiceRepository, IncidentRepository incidentRepository) {
        this.workspaceRepository = workspaceRepository;
        this.userAccountRepository = userAccountRepository;
        this.teamRepository = teamRepository;
        this.ServiceRepository = ServiceRepository;
        this.incidentRepository = incidentRepository;
    }

    @PreAuthorize("hasRole('WORKSPACEADMIN')")
    public OperationalService createService(UUID workspaceId,CreateServiceRequest createServiceRequest)
    {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if(authentication== null)
        {
            throw new UnauthorizedAccessException("Unauthenticated user");
        }
        String email =  authentication.getName();
        UserAccount admin =  userAccountRepository.findByEmail(email).orElseThrow(()-> new NotFoundException("user not found"));
        Workspace workspace = workspaceRepository.findById(workspaceId).orElseThrow(()-> new NotFoundException("workspace not found"));
        if(!admin.getWorkspace().equals(workspace))
        {
            throw new UnauthorizedAccessException("Unauthorized access");
        }
        Team team =  teamRepository.findByIdAndWorkspace(createServiceRequest.getTeam(),workspace).orElseThrow(() -> new NotFoundException("team Not found!"));

        if(team.getService()!=null)
        {
            throw new ServiceTakenException("Team already responsible of a service");
        }
        OperationalService service =  new OperationalService();
        service.setWorkspace(workspace);
        service.setName(createServiceRequest.getName());
        service.setResponsibleTeam(team);

        ServiceRepository.findByNameAndWorkspace(createServiceRequest.getName(),workspace).ifPresent(w->
        {
            throw new DuplicateException("service name already exist");
        });
        return  ServiceRepository.save(service);
    }
    @Transactional
    @PreAuthorize("hasRole('WORKSPACEADMIN')")
    public OperationalService editService(UUID workspaceId, UUID serviceId, EditServiceRequest editServiceRequest)
    {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if(authentication== null)
        {
            throw new UnauthorizedAccessException("Unauthenticated user");
        }
        String email =  authentication.getName();
        UserAccount admin =  userAccountRepository.findByEmail(email).orElseThrow(()-> new NotFoundException("user not found"));
        Workspace workspace = workspaceRepository.findById(workspaceId).orElseThrow(()-> new NotFoundException("workspace not found"));
        if(!admin.getWorkspace().equals(workspace))
        {
            throw new UnauthorizedAccessException("Unauthorized access");
        }
        OperationalService service =  ServiceRepository.findByIdAndWorkspaceForUpdate(serviceId,workspace).orElseThrow(() -> new NotFoundException("service Not found!"));
        if(!service.getWorkspace().equals(workspace))
        {
            throw new ConflictException("service doesn't exists inside workspace");
        }
        if(editServiceRequest.getTeam()!=null)
        {
            Team team =  teamRepository.findByIdAndWorkspace(editServiceRequest.getTeam(),workspace).orElseThrow(() -> new NotFoundException("team Not found!"));
            if(team.getService()!=null && !team.getService().getId().equals(service.getId()))
            {
                throw new ServiceTakenException("team already responsible of a service");
            }

            service.setResponsibleTeam(team);
            List<Incident> incidents = incidentRepository.findAllByService(service);
            for(Incident incident:incidents)
            {
                incident.setAssignedTeam(team);
                if(incident.getOwner()!=null &&(incident.getOwner().getTeam() == null || !incident.getOwner().getTeam().getId().equals(team.getId())))
                {
                    incident.setOwner(null);
                }
            }
            incidentRepository.saveAll(incidents);
        }
        if(editServiceRequest.getName() != null && !editServiceRequest.getName().isEmpty()) {
            if(!editServiceRequest.getName().equals(service.getName())) {
                ServiceRepository.findByNameAndWorkspace(editServiceRequest.getName(), workspace).ifPresent(serv -> {
                    throw new DuplicateException("name already exist");
                });
            }
            service.setName(editServiceRequest.getName());
        }
        return  ServiceRepository.save(service);
    }
    @PreAuthorize("hasRole('WORKSPACEADMIN')")
    public Boolean removeService(UUID workspaceId,UUID serviceId)
    {

            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if(authentication== null)
        {
            throw new UnauthorizedAccessException("Unauthenticated user");
        }
            String email =  authentication.getName();
            UserAccount admin =  userAccountRepository.findByEmail(email).orElseThrow(()-> new NotFoundException("user not found"));
            Workspace workspace = workspaceRepository.findById(workspaceId).orElseThrow(()-> new NotFoundException("workspace not found"));
            if(!admin.getWorkspace().equals(workspace))
            {
                throw new UnauthorizedAccessException("Unauthorized access");
            }
            OperationalService service = ServiceRepository.findByIdAndWorkspace(serviceId, workspace).orElseThrow(() -> new NotFoundException("service Not found!"));

            if(incidentRepository.existsByService(service))
            {
                throw new DeletionRejectedException("service already bounded to incident");
            }
            ServiceRepository.delete(service);
            return true;


    }
    public List<OperationalService> getServices(UUID workspaceId)
    {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if(authentication== null)
        {
            throw new UnauthorizedAccessException("Unauthenticated user");
        }

        String email =  authentication.getName();

        Workspace workspace = workspaceRepository.findById(workspaceId).orElseThrow(()->new NotFoundException("workspace Not Found"));
        userAccountRepository.findByEmailAndWorkspace(email,workspace).orElseThrow(()-> new UnauthorizedAccessException("admin does not belong here"));
        List<OperationalService> services = ServiceRepository.findByWorkspace(workspace).orElseThrow(()->new NotFoundException("No service found"));
        return services;
    }
    @PreAuthorize("hasRole('WORKSPACEADMIN')")
    public OperationalService getService(UUID workspaceId,UUID serviceId)
    {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if(authentication== null)
        {
            throw new UnauthorizedAccessException("Unauthenticated user");
        }

        String email =  authentication.getName();
        Workspace workspace = workspaceRepository.findById(workspaceId).orElseThrow(()->new NotFoundException("workspace Not Found"));
        userAccountRepository.findByEmailAndWorkspace(email,workspace).orElseThrow(()-> new UnauthorizedAccessException("admin does not belong here"));
        OperationalService service = ServiceRepository.findByIdAndWorkspace(serviceId,workspace).orElseThrow(()->new NotFoundException("No service found"));
        return service;
    }

}
