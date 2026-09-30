package com.opsflow.backend.incident;

import com.opsflow.backend.exception.*;
import com.opsflow.backend.service.OperationalService;
import com.opsflow.backend.service.ServiceRepository;
import com.opsflow.backend.user.UserAccount;
import com.opsflow.backend.user.UserAccountRepository;
import com.opsflow.backend.user.UserRole;
import com.opsflow.backend.workspace.Workspace;
import com.opsflow.backend.workspace.WorkspaceRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class IncidentService {

    private final IncidentRepository incidentRepository;
    private final UserAccountRepository userRepository;
    private final ServiceRepository ServiceRepository;
    private final WorkspaceRepository workspaceRepository;
    public IncidentService(IncidentRepository incidentRepository, UserAccountRepository userRepository, ServiceRepository ServiceRepository, WorkspaceRepository workspaceRepository) {
        this.incidentRepository = incidentRepository;
        this.userRepository = userRepository;
        this.ServiceRepository = ServiceRepository;
        this.workspaceRepository = workspaceRepository;
    }
    @PreAuthorize("hasAnyRole('WORKSPACEADMIN','AGENT','EMPLOYEE')")
    public Incident createIncident(UUID workspaceId, CreateIncidentRequest incidentRequest) {

        Workspace workspace  = workspaceRepository.findById(workspaceId).orElseThrow(()->new NotFoundException("workspace Not found"));
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if(authentication==null)
        {
            throw  new LoginException("Unauthenticated user");
        }
        String email =  authentication.getName();
        UserAccount user = userRepository.findByEmailAndWorkspace(email,workspace).orElseThrow(()->new UnauthorizedAccessException("user Not authorized here"));

        OperationalService service = ServiceRepository.findByIdAndWorkspace(incidentRequest.getService(),workspace).orElseThrow(()->new NotFoundException("service Not found"));
        Incident incident = new Incident();
        incident.setTitle(incidentRequest.getTitle());
        incident.setDescription(incidentRequest.getDescription());
        incident.setStatus(Status.OPEN);
        incident.setService(service);
        incident.setSeverity(incidentRequest.getSeverity());
        incident.setPriority(Priority.valueOf(incidentRequest.getSeverity().name()));
        incident.setAssignedTeam(service.getResponsibleTeam());
        incident.setWorkspace(service.getWorkspace());
        incident.setReporter(user);
        return incidentRepository.save(incident);


    }
    @PreAuthorize("hasAnyRole('WORKSPACEADMIN','AGENT','EMPLOYEE')")
    public Incident editIncident(UUID workspaceId,UUID incidentId,EditIncidentRequest incidentRequest) {

        Workspace workspace  = workspaceRepository.findById(workspaceId).orElseThrow(()->new NotFoundException("workspace Not found"));
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if(authentication==null)
        {
            throw  new LoginException("Unauthenticated user");
        }
        String email =  authentication.getName();
        UserAccount user = userRepository.findByEmailAndWorkspace(email,workspace).orElseThrow(()->new UnauthorizedAccessException("user Not authorized here"));

        Incident incident = incidentRepository.findByIdAndWorkspace(incidentId,workspace).orElseThrow(()->new NotFoundException("incident Not found"));
        if(incidentRequest.getTitle() != null && !incidentRequest.getTitle().isEmpty())
        {
            incident.setTitle(incidentRequest.getTitle());
        }
        if(incidentRequest.getDescription() != null && !incidentRequest.getDescription().isEmpty())
        {
            incident.setDescription(incidentRequest.getDescription());
        }
        if(incidentRequest.getSeverity() != null)
        {
            incident.setSeverity(incidentRequest.getSeverity());
            incident.setPriority(Priority.valueOf(incidentRequest.getSeverity().name()));
        }



        return incidentRepository.save(incident);


    }
    @PreAuthorize("hasRole('AGENT')")
    public UserAccount addOwnership(UUID workspaceId,UUID incidentId)
    {       Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if(authentication==null)
        {
            throw  new LoginException("Unauthenticated user");
        }
        String email =  authentication.getName();
            Workspace workspace = workspaceRepository.findById(workspaceId).orElseThrow(()->new NotFoundException("workspace Not found"));
            Incident incident = incidentRepository.findByIdAndWorkspace(incidentId,workspace).orElseThrow(() -> new NotFoundException("incident Not found"));
            UserAccount user = userRepository.findByEmailAndWorkspace(email,workspace).orElseThrow(() -> new UnauthorizedAccessException("user is not authorized here"));

            if (!user.getRole().equals(UserRole.AGENT)) {
                throw new UnauthorizedAccessException("User is not an agent to take ownership");
            }
        if(user.getTeam() == null)
        {
            throw new ConflictException("Agent is not assigned to a Team");
        }

            if (!incident.getAssignedTeam().getId().equals(user.getTeam().getId())) {
                throw new ConflictException("user not in the responsible team for the incident");
            }
            if (!incident.getWorkspace().getId().equals(user.getWorkspace().getId())) {
                throw new ConflictException("user not in the same workspace as the incident");
            }

            if(!incident.getStatus().equals(Status.OPEN) && !incident.getStatus().equals(Status.IN_PROGRESS) )
            {
                throw new IncidentException("you can't take the ownership of an already solved or closed incident");
            }
            incident.setStatus(Status.IN_PROGRESS);
            incident.setOwner(user);
            incidentRepository.save(incident);
            return user;
    }
    @PreAuthorize("hasRole('WORKSPACEADMIN')")
    public Incident reclassifyService(UUID workspaceId,UUID incidentId,String serviceName)
    {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if(authentication==null)
        {
            throw  new LoginException("Unauthenticated user");
        }
        String email =  authentication.getName();

            Workspace workspace = workspaceRepository.findById(workspaceId).orElseThrow(()->new NotFoundException("workspace Not found"));
        userRepository.findByEmailAndWorkspace(email,workspace).orElseThrow(()-> new UnauthorizedAccessException("user Not authorized here"));
            Incident incident = incidentRepository.findByIdAndWorkspace(incidentId,workspace).orElseThrow(() -> new NotFoundException("incident Not found"));
            OperationalService service = ServiceRepository.findByNameAndWorkspace(serviceName,incident.getWorkspace()).orElseThrow(() -> new NotFoundException("service Not in workspace"));

            incident.setService(service);
            incident.setAssignedTeam(service.getResponsibleTeam());
            if(incident.getOwner() != null) {
                if(incident.getOwner().getTeam() == null || !incident.getOwner().getTeam().getId().equals(incident.getAssignedTeam().getId())) {
                    incident.setOwner(null);
                }
            }
            return incidentRepository.save(incident);

    }
    @PreAuthorize("hasAnyRole('WORKSPACEADMIN','AGENT','EMPLOYEE')")
    public List<Incident> getIncidents(UUID workspaceId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if(authentication==null)
        {
            throw  new LoginException("Unauthenticated user");
        }
        String email =  authentication.getName();
        Workspace workspace = workspaceRepository.findById(workspaceId).orElseThrow(()->new NotFoundException("workspace Not found"));
        userRepository.findByEmailAndWorkspace(email,workspace).orElseThrow(()-> new UnauthorizedAccessException("user Not authorized here"));
        return incidentRepository.findByWorkspace(workspace).orElseThrow(()->new NotFoundException("incidents Not found"));
    }
    @PreAuthorize("hasAnyRole('WORKSPACEADMIN','AGENT','EMPLOYEE')")
    public Incident getIncident(UUID workspaceId , UUID incidentId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if(authentication==null)
        {
            throw  new LoginException("Unauthenticated user");
        }
        String email =  authentication.getName();



        Workspace workspace = workspaceRepository.findById(workspaceId).orElseThrow(()->new NotFoundException("workspace Not found"));
        userRepository.findByEmailAndWorkspace(email,workspace).orElseThrow(()-> new UnauthorizedAccessException("user Not authorized here"));
        return incidentRepository.findByIdAndWorkspace(incidentId,workspace).orElseThrow(()->new NotFoundException("incident Not found"));
    }
    @PreAuthorize("hasAnyRole('WORKSPACEADMIN','AGENT','EMPLOYEE')")
    public List<UserAccount> findOwnerShip(UUID workspaceId,UUID incidentId)
    {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if(authentication==null)
        {
            throw  new LoginException("Unauthenticated user");
        }
        String email =  authentication.getName();
        Workspace workspace = workspaceRepository.findById(workspaceId).orElseThrow(()->new NotFoundException("workspace Not found"));
        userRepository.findByEmailAndWorkspace(email,workspace).orElseThrow(()-> new UnauthorizedAccessException("user Not authorized here"));
        Incident incident = incidentRepository.findByIdAndWorkspace(incidentId,workspace).orElseThrow(()->new NotFoundException("incident Not found"));
        List<UserAccount> users = userRepository.findByTeamAndRole(incident.getAssignedTeam(),UserRole.AGENT);
        return users;
    }
    @PreAuthorize("hasRole('AGENT')")
    public Incident solveIncident(UUID workspaceId,UUID incidentId,String solvingDescription)
    {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if(authentication==null)
        {
            throw  new LoginException("Unauthenticated user");
        }
        String email =  authentication.getName();

        Workspace workspace = workspaceRepository.findById(workspaceId).orElseThrow(()->new NotFoundException("workspace Not found"));
        UserAccount user = userRepository.findByEmailAndWorkspace(email,workspace).orElseThrow(()-> new UnauthorizedAccessException("user Not authorized here"));
        Incident incident = incidentRepository.findByIdAndWorkspace(incidentId,workspace).orElseThrow(() -> new NotFoundException("incident Not found"));
        if(incidentRepository.existsByReporter(user))
        {
            throw new IncidentException("incident already bounded to a reporter");
        }
        if(incident.getStatus().equals(Status.SOLVED) || incident.getStatus().equals(Status.CLOSED) )
        {
            throw new IncidentException("Incident already solved or closed");
        }
        if(!incident.getStatus().equals(Status.IN_PROGRESS))
        {
            throw new IncidentException("You must take ownership");
        }
        if(solvingDescription.isEmpty())
        {
            throw new IncidentException("Fill up the description");
        }

        incident.setResolvedAt(Instant.now());
        incident.setStatus(Status.SOLVED);
        incident.setResolution(solvingDescription);
        return incidentRepository.save(incident);
    }
    @PreAuthorize("hasAnyRole('AGENT','EMPLOYEE','WORKSPACEADMIN')")
    public Incident closeIncident(UUID workspaceId,UUID incidentId)
    {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if(authentication==null)
        {
            throw  new LoginException("Unauthenticated user");
        }

        String email =  authentication.getName();

        Workspace workspace = workspaceRepository.findById(workspaceId).orElseThrow(()->new NotFoundException("workspace Not found"));
        userRepository.findByEmailAndWorkspace(email,workspace).orElseThrow(()-> new UnauthorizedAccessException("user Not authorized here"));
        Incident incident = incidentRepository.findByIdAndWorkspace(incidentId,workspace).orElseThrow(() -> new NotFoundException("incident Not found"));

        if(incident.getStatus().equals(Status.SOLVED) || incident.getStatus().equals(Status.CLOSED) )
        {
            throw new IncidentException("Incident already solved or closed");
        }
        incident.setStatus(Status.CLOSED);
        incident.setClosedAt(Instant.now());
        return incidentRepository.save(incident);
    }
}