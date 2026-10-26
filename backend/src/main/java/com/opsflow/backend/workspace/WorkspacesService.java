package com.opsflow.backend.workspace;

import com.opsflow.backend.exception.*;

import com.opsflow.backend.incident.Incident;
import com.opsflow.backend.incident.IncidentRepository;
import com.opsflow.backend.service.ServiceRepository;
import com.opsflow.backend.team.*;
import com.opsflow.backend.user.UserAccount;
import com.opsflow.backend.user.UserAccountRepository;
import com.opsflow.backend.user.UserRole;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class WorkspacesService {

    private final WorkspaceRepository workspaceRepository;
    private final UserAccountRepository userAccountRepository;
    private final TeamRepository teamRepository;
    private final ServiceRepository ServiceRepository;
    private final IncidentRepository incidentRepository;

    public WorkspacesService(WorkspaceRepository workspaceRepository, UserAccountRepository userAccountRepository, TeamRepository teamRepository, ServiceRepository ServiceRepository, IncidentRepository incidentRepository) {
        this.workspaceRepository = workspaceRepository;
        this.userAccountRepository = userAccountRepository;
        this.teamRepository = teamRepository;
        this.ServiceRepository = ServiceRepository;
        this.incidentRepository = incidentRepository;
    }
    
    public List<Workspace> getWorkspaces()
    {
        List<Workspace> workspaces = workspaceRepository.findAll();
        if(workspaces.isEmpty())
        {
            throw new NotFoundException("no workspace found");
        }
        return workspaces;
    }
    public Workspace getWorkspace(UUID workspaceId)
    {
        Workspace workspace = workspaceRepository.findById(workspaceId).orElseThrow(()->new NotFoundException("workspace not found"));

        return workspace;
    }
    @PreAuthorize("hasRole('PLATFORMADMIN')")
    public Workspace createWorkspace(CreateWorkspaceRequest createWorkspaceRequest)
    {
        if(!workspaceRepository.findByName(createWorkspaceRequest.getName()).isEmpty())
        {
            throw new DuplicateException("name already exist");
        }
        if(!workspaceRepository.findByCompanyName(createWorkspaceRequest.getCompanyName()).isEmpty())
        {
            throw new DuplicateException("company name already exist");
        }
        if(!workspaceRepository.findByCompanyEmail(createWorkspaceRequest.getcompanyEmail()).isEmpty())
        {
            throw new DuplicateException("company email already exist");
        }
        Workspace workspace = new Workspace();
        workspace.setName(createWorkspaceRequest.getName());
        workspace.setCompanyName(createWorkspaceRequest.getCompanyName());
        workspace.setcompanyEmail(createWorkspaceRequest.getcompanyEmail());
        workspace.setCountry(createWorkspaceRequest.getCountry());
        return workspaceRepository.save(workspace);
    }
    @PreAuthorize("hasRole('PLATFORMADMIN')")
    public Boolean removeWorkspace(UUID workspaceId)
    {

            Workspace workspace = workspaceRepository.findById(workspaceId).orElseThrow(()->new NotFoundException("Workspace not found"));
            workspaceRepository.delete(workspace);
            return true;
    }
    @PreAuthorize("hasRole('PLATFORMADMIN')")
    public Workspace editWorkspace(UUID workspaceId,EditWorkspacePrivilegedRequest editWorkspaceRequest)
    {
        Workspace workspace = workspaceRepository.findById(workspaceId).orElseThrow(()->new NotFoundException("Workspace not found"));
        workspaceRepository.findByName(editWorkspaceRequest.getName()).filter(found->!found.getId().equals(workspace.getId())).ifPresent(found->{throw new DuplicateException("name already exist");});
        workspaceRepository.findByCompanyName(editWorkspaceRequest.getCompanyName()).filter(found->!found.getId().equals(workspace.getId())).ifPresent(found->{throw new DuplicateException("company name already exist");});
        workspaceRepository.findByCompanyEmail(editWorkspaceRequest.getcompanyEmail()).filter(found->!found.getId().equals(workspace.getId())).ifPresent(found->{throw new DuplicateException("company email already exist");});

        if(editWorkspaceRequest.getName()!=null && !editWorkspaceRequest.getName().isEmpty())
        {
            workspace.setName(editWorkspaceRequest.getName());
        }
        if(editWorkspaceRequest.getCompanyName()!=null && !editWorkspaceRequest.getCompanyName().isEmpty())
        {
            workspace.setCompanyName(editWorkspaceRequest.getCompanyName());
        }
        if(editWorkspaceRequest.getcompanyEmail() != null && !editWorkspaceRequest.getcompanyEmail().isEmpty())
        {
            workspace.setcompanyEmail(editWorkspaceRequest.getcompanyEmail());
        }
        if(editWorkspaceRequest.getCountry() !=null && !editWorkspaceRequest.getCountry().isEmpty())
        {
            workspace.setCountry(editWorkspaceRequest.getCountry());
        }
        return workspaceRepository.save(workspace);
    }
    @PreAuthorize("hasRole('WORKSPACEADMIN')")
    public UserAccount joinWorkspace(UUID workspaceId,String email)
    {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if(authentication== null)
        {
            throw new UnauthorizedAccessException("Unauthenticated user");
        }

        UserAccount user =  userAccountRepository.findByEmail(email).orElseThrow(()-> new NotFoundException("user not found"));
        if(user.getWorkspace()!=null)
        {
            throw new ConflictException("User already in a workspace");
        }
        Workspace workspace = workspaceRepository.findById(workspaceId).orElseThrow(()-> new NotFoundException("workspace not found"));
        if(user.getRole().equals(UserRole.WORKSPACEADMIN))
        {
            user.setVerified(true);
        }
        user.setWorkspace(workspace);
        user.setVerified(true);
        return userAccountRepository.save(user);

    }
    @PreAuthorize("hasRole('WORKSPACEADMIN')")
    public UserAccount kickFromWorkspace(UUID workspaceId,UUID userId)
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
        UserAccount user =  userAccountRepository.findByIdAndWorkspace(userId,workspace).orElseThrow(()-> new NotFoundException("user not found"));
        if(user.getRole().name().equals("WORKSPACEADMIN"))
        {
            throw new ConflictException("you can't kick workspaceadmin");
        }
        user.setWorkspace(null);
        user.setVerified(false);
        user.setTeam(null);
        user.setRole(UserRole.VISITOR);
        List<Incident> incidents  = incidentRepository.findByOwner(user);
        if(!incidents.isEmpty())
        {
            incidents = incidents.stream().map((incident)->
            {
                incident.setOwner(null);
                return incident;
            }).toList();
            incidentRepository.saveAll(incidents);
        }
        return userAccountRepository.save(user);

    }
    @PreAuthorize("hasRole('WORKSPACEADMIN')")
    public UserAccount verifyWorkspace(UUID workspaceId,UUID userId)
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
        UserAccount user =  userAccountRepository.findByIdAndWorkspace(userId,workspace).orElseThrow(()-> new NotFoundException("user not found"));

        if(!user.getRole().name().equals("VISITOR") || user.getVerified())
        {
            throw new VerificationException("Can't verify other than VISITOR");
        }
        user.setVerified(true);
        user.setRole(UserRole.EMPLOYEE);
        return userAccountRepository.save(user);

    }




}

