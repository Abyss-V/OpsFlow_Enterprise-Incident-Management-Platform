package com.opsflow.backend.team;

import com.opsflow.backend.exception.*;
import com.opsflow.backend.incident.Incident;
import com.opsflow.backend.incident.IncidentRepository;
import com.opsflow.backend.user.UserAccount;
import com.opsflow.backend.user.UserAccountRepository;
import com.opsflow.backend.user.UserRole;
import com.opsflow.backend.workspace.Workspace;
import com.opsflow.backend.workspace.WorkspaceRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class TeamService {
    private final WorkspaceRepository workspaceRepository;
    private final UserAccountRepository userAccountRepository;
    private final TeamRepository teamRepository;
    private final IncidentRepository incidentRepository;

    public TeamService(WorkspaceRepository workspaceRepository, UserAccountRepository userAccountRepository, TeamRepository teamRepository, IncidentRepository incidentRepository) {
        this.workspaceRepository = workspaceRepository;
        this.userAccountRepository = userAccountRepository;
        this.teamRepository = teamRepository;
        this.incidentRepository = incidentRepository;
    }

    @PreAuthorize("hasRole('WORKSPACEADMIN')")
    public Team createTeam(UUID workspaceId , CreateTeamRequest createTeamRequest)
    {   Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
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
        teamRepository.findByNameAndWorkspace(createTeamRequest.getName(),workspace).ifPresent(t->{throw new DuplicateException("Team already exist");});
        Team team = new Team();
        team.setName(createTeamRequest.getName());
        team.setService(null);
        team.setWorkspace(workspace);
        return teamRepository.save(team);
    }
    @PreAuthorize("hasRole('WORKSPACEADMIN')")
    public Team editTeam(UUID workspaceId,UUID teamId, EditTeamRequest editTeamRequest)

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
        Team team =  teamRepository.findByIdAndWorkspace(teamId,workspace).orElseThrow(()-> new NotFoundException("team Not found!"));
        if(editTeamRequest.getTeamName() != null && !editTeamRequest.getTeamName().equals(team.getName())) {
            teamRepository.findByNameAndWorkspace(editTeamRequest.getTeamName(), workspace).ifPresent(t -> {
                throw new DuplicateException("Name already taken by other team");
            });
        }
        if(editTeamRequest.getTeamName() != null && !editTeamRequest.getTeamName().isEmpty()) {
            team.setName(editTeamRequest.getTeamName());
        }
        return teamRepository.save(team);
    }

    @PreAuthorize("hasRole('WORKSPACEADMIN')")
    public Boolean removeTeam(UUID workspaceId,UUID teamId)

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

            Team team = teamRepository.findByIdAndWorkspace(teamId, workspace).orElseThrow(() -> new NotFoundException("team Not found!"));
            List<UserAccount> users = userAccountRepository.findByTeam(team);
            if(!users.isEmpty())
            {
                throw new DeletionRejectedException("users depend on the team");
            }
            if(team.getService()!=null || incidentRepository.existsByassignedTeam(team))
            {
                throw new DeletionRejectedException("Team already bounded by service or incident");
            }


            teamRepository.delete(team);
            return true;


    }
    @PreAuthorize("hasRole('WORKSPACEADMIN')")
    public UserAccount addUserToTeam(UUID workspaceId,UUID teamId,String email)
    {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if(authentication== null)
        {
            throw new UnauthorizedAccessException("Unauthenticated user");
        }
        String adminEmail =  authentication.getName();
        UserAccount admin =  userAccountRepository.findByEmail(adminEmail).orElseThrow(()-> new NotFoundException("user not found"));
        Workspace workspace = workspaceRepository.findById(workspaceId).orElseThrow(()-> new NotFoundException("workspace not found"));
        if(!admin.getWorkspace().equals(workspace))
        {
            throw new UnauthorizedAccessException("Unauthorized access");
        }
        UserAccount user = userAccountRepository.findByEmail(email).orElseThrow(() -> new NotFoundException("user Not found!"));
        if(user.getTeam() != null)
        {
           throw new ConflictException("user already in a team");
        }
        if(user.getVerified() == false)
        {
            throw new VerificationException("user unverified");
        }
        Team team =  teamRepository.findByIdAndWorkspace(teamId,workspace).orElseThrow(()-> new NotFoundException("team Not found!"));
        if(!team.getWorkspace().equals(user.getWorkspace()))
        {
            throw new ConflictException("user and team not in the same workspace");
        }
        user.setTeam(team);
        return userAccountRepository.save(user);

    }
    @PreAuthorize("hasRole('WORKSPACEADMIN')")
    public UserAccount editTeamUser(UUID workspaceId,UUID teamId,UUID userId,EditTeamUserRequest editTeamUserRequest)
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
        Team team =  teamRepository.findByIdAndWorkspace(teamId,workspace).orElseThrow(()-> new NotFoundException("team Not found!"));

        UserAccount user = userAccountRepository.findByIdAndTeam(userId,team).orElseThrow(() -> new NotFoundException("user Not found!"));
        if(editTeamUserRequest.getRole()!=null && (editTeamUserRequest.getRole().equals(UserRole.VISITOR.name()) || editTeamUserRequest.getRole().equals(UserRole.PLATFORMADMIN.name())))
        {
            throw new UnauthorizedAccessException("Action Not authorized");
        }
        if(!user.getWorkspace().equals(workspace))
        {
            throw new ConflictException("user doesn't exist in the workspace");
        }
        if(editTeamUserRequest.getTeamName()!=null && !editTeamUserRequest.getTeamName().isEmpty())
        {
            Team newTeam = teamRepository.findByNameAndWorkspace(editTeamUserRequest.getTeamName(),workspace).orElseThrow(()-> new NotFoundException("team Not found!"));
            if(!newTeam.getWorkspace().equals(workspace))
            {
                throw new ConflictException("team doesn't exist inside workspace");
            }List<Incident> incidents  = incidentRepository.findByOwner(user);
            if(!newTeam.equals(user.getTeam()) && !incidents.isEmpty())
            {
                incidents = incidents.stream().map((incident)->
                {
                    incident.setOwner(null);
                    return incident;
                }).toList();
                incidentRepository.saveAll(incidents);
            }

            user.setTeam(newTeam);

        }
        if(editTeamUserRequest.getRole()!=null && !editTeamUserRequest.getRole().isEmpty() && !UserRole.valueOf(editTeamUserRequest.getRole()).name().equals("PLATFORMADMIN") &&  !UserRole.valueOf(editTeamUserRequest.getRole()).name().equals("VISITOR"))
        {

            List<Incident> incidents  = incidentRepository.findByOwner(user);
            if(!user.getRole().name().equals(editTeamUserRequest.getRole()) && !incidents.isEmpty())
            {
                incidents = incidents.stream().map((incident)->
                {
                    incident.setOwner(null);
                    return incident;
                }).toList();
                incidentRepository.saveAll(incidents);
            }
            user.setRole(UserRole.valueOf(editTeamUserRequest.getRole()));
        }
        return userAccountRepository.save(user);

    }
    @PreAuthorize("hasRole('WORKSPACEADMIN')")
    public UserAccount kickfromteam(UUID workspaceId,UUID teamId,UUID userId)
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
        Team team =  teamRepository.findByIdAndWorkspace(teamId,workspace).orElseThrow(()-> new NotFoundException("team Not found!"));
        UserAccount user = userAccountRepository.findByIdAndTeam(userId,team).orElseThrow(() -> new NotFoundException("user Not found!"));
        if(user.getRole().name().equals("AGENT"))
        {
            user.setRole(UserRole.EMPLOYEE);
        }
        user.setTeam(null);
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
    public List<Team> getTeams (UUID workspaceId)
    {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if(authentication== null)
        {
            throw new UnauthorizedAccessException("Unauthenticated user");
        }
        String email =  authentication.getName();
        UserAccount admin =  userAccountRepository.findByEmail(email).orElseThrow(()-> new NotFoundException("user not found"));
        Workspace workspace = workspaceRepository.findById(workspaceId).orElseThrow(()->new NotFoundException("Workspace Not found"));
        if(!admin.getWorkspace().equals(workspace))
        {
            throw new UnauthorizedAccessException("Unauthorized Access");
        }
        List<Team> teams = teamRepository.findByWorkspace(workspace);
        if(teams.isEmpty())
        {
            throw new NotFoundException("No team found");
        }
        return teams;
    }
    @PreAuthorize("hasRole('WORKSPACEADMIN')")
    public Team getTeam (UUID workspaceId,UUID teamId)
    {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if(authentication== null)
        {
            throw new UnauthorizedAccessException("Unauthenticated user");
        }
        String email =  authentication.getName();

        UserAccount admin =  userAccountRepository.findByEmail(email).orElseThrow(()-> new NotFoundException("user not found"));
        Workspace workspace = workspaceRepository.findById(workspaceId).orElseThrow(()->new NotFoundException("Workspace Not found"));
        if(!admin.getWorkspace().equals(workspace))
        {
            throw new UnauthorizedAccessException("Unauthorized Access");
        }
        Team team = teamRepository.findByIdAndWorkspace(teamId,workspace).orElseThrow(()->new NotFoundException("Workspace Not found"));
        return team;
    }
}
