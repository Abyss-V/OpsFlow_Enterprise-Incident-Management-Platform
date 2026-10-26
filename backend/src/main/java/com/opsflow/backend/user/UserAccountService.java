package com.opsflow.backend.user;

import com.opsflow.backend.exception.*;
import com.opsflow.backend.incident.Incident;
import com.opsflow.backend.incident.IncidentRepository;
import com.opsflow.backend.team.Team;
import com.opsflow.backend.team.TeamRepository;
import com.opsflow.backend.workspace.Workspace;
import com.opsflow.backend.workspace.WorkspaceRepository;


import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;


import java.util.List;
import java.util.UUID;

@Service
public class UserAccountService {
    private final UserAccountRepository userAccountRepository;
    private final WorkspaceRepository workspaceRepository;
    private final PasswordEncoder passwordEncoder;
    private final TeamRepository teamRepository;
    private final IncidentRepository incidentRepository;
    public UserAccountService(UserAccountRepository userAccountRepository, WorkspaceRepository workspaceRepository, PasswordEncoder passwordEncoder, TeamRepository teamRepository, IncidentRepository incidentRepository) {
        this.userAccountRepository = userAccountRepository;
        this.workspaceRepository = workspaceRepository;
        this.passwordEncoder = passwordEncoder;
        this.teamRepository = teamRepository;
        this.incidentRepository = incidentRepository;
    }
    public UserRole[] getRoles()
    {
        return UserRole.values();
    }

    public UserAccount getProfile(UUID workspaceID,UUID userId)
    {
        Workspace workspace = workspaceRepository.findById(workspaceID).orElseThrow(()->new NotFoundException("workspace Not found"));
        userAccountRepository.findById(userId).orElseThrow(()->new NotFoundException("user Not Found"));
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if(authentication == null)
        {
            throw new UnauthorizedAccessException("user Not authenticated");
        }
        userAccountRepository.findByEmailAndWorkspace(authentication.getName(),workspace).orElseThrow(()-> new UnauthorizedAccessException("user doesn't belong to workspace"));
        return userAccountRepository.findByIdAndWorkspace(userId,workspace).orElseThrow(()-> new NotFoundException("user Not found"));
    }
    public UserAccount getPlatformProfile()
    {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if(authentication == null)
        {
            throw new UnauthorizedAccessException("user Not authenticated");
        }

        return userAccountRepository.findByEmail(authentication.getName()).orElseThrow(()-> new UnauthorizedAccessException("user not found"));
    }
    @PreAuthorize("hasRole('PLATFORMADMIN')")
    public UserAccount getProfilePrivileged(UUID userId)
    {

        return userAccountRepository.findById(userId).orElseThrow(()-> new NotFoundException("user Not found"));
    }
    @PreAuthorize("hasAnyRole('WORKSPACEADMIN','PLATFORMADMIN')")
    public UserAccount editProfileRolePrivileged(UUID userId,UUID workspaceId,String role)
    {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserAccount loggeduser = userAccountRepository.findByEmail(authentication.getName()).orElseThrow(()->new NotFoundException("user Not Found"));

        UserAccount user;
        if(authentication == null)
        {
            throw new UnauthorizedAccessException("user Not authenticated");
        }

        Workspace workspace = workspaceRepository.findById(workspaceId).orElseThrow(()-> new NotFoundException("workspace Not found"));
        if(loggeduser.getRole().name().equals("PLATFORMADMIN")) {
    user = userAccountRepository.findById(userId).orElseThrow(() -> new NotFoundException("user Not found"));
        }
        else
        {
            user = userAccountRepository.findByIdAndWorkspace(userId,workspace).orElseThrow(() -> new NotFoundException("user Not found"));

        }
        if(role == null ||role.isEmpty())
        {
            throw new NotFoundException("Role not found");
        }
        if(user.getTeam() == null && UserRole.valueOf(role).equals(UserRole.AGENT))
        {
            throw new ConflictException("Agent must have a team ");
        }

        if(user.getWorkspace() == null)
        {
            user.setWorkspace(workspace);
        }

        user.setVerified(true);
        user.setRole(UserRole.valueOf(role));
        if(!UserRole.valueOf(role).equals(UserRole.AGENT))
        {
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
        }
        return userAccountRepository.save(user);
    }
    public UserAccount editProfile(UUID userId,EditUserRequest editUserRequest)
    {
        UserAccount user = userAccountRepository.findById(userId).orElseThrow(()->new NotFoundException("user Not Found"));
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if(authentication == null)
        {
            throw new UnauthorizedAccessException("user Not authenticated");
        }
        if(!authentication.getName().equals(user.getEmail()))
        {
        throw new UnauthorizedAccessException("Unauthorized Access");
        }
       if(editUserRequest.getName() != null && !editUserRequest.getName().isEmpty())
       {
           user.setName(editUserRequest.getName());
       }
        if(editUserRequest.getEmail() != null && !editUserRequest.getEmail().isEmpty() && !user.getEmail().equals(editUserRequest.getEmail()))
        {
            userAccountRepository.findByEmail(editUserRequest.getEmail()).ifPresent(u->{

                    throw new DuplicateException("Email already exist");

            });
            user.setEmail(editUserRequest.getEmail());
        }
        if(editUserRequest.getPassword() != null && !editUserRequest.getPassword().isEmpty())
        {
            user.setPassword(passwordEncoder.encode(editUserRequest.getPassword()));
        }
        return userAccountRepository.save(user);
    }
    @PreAuthorize("hasRole('PLATFORMADMIN')")
    public List<UserAccount> getUsers()
    {
        List<UserAccount> users = userAccountRepository.findAll();
        if(users.isEmpty())
        {
            throw new NotFoundException("no user found");

        }
        return users;
    }
    @PreAuthorize("hasRole('WORKSPACEADMIN')")
    public UserAccount editWorkspaceUser(UUID workspaceId,UUID userId,EditUserPrivilegedRequest editUserPrivilegedRequest)
    {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if(authentication == null)
        {
            throw  new UnauthorizedAccessException("Unauthenticated user");
        }
        Workspace workspace = workspaceRepository.findById(workspaceId).orElseThrow(()->new NotFoundException("workspace Not found"));
        userAccountRepository.findByEmailAndWorkspace(authentication.getName(),workspace).orElseThrow(()->new UnauthorizedAccessException("admin doesn't exist in the workspace"));

        UserAccount user = userAccountRepository.findByIdAndWorkspace(userId,workspace).orElseThrow(()->new NotFoundException("user Not found"));
        if(!user.getVerified())
        {
            throw  new VerificationException("user not verified");
        }
        if(editUserPrivilegedRequest.getNewTeamName() != null && !editUserPrivilegedRequest.getNewTeamName().isEmpty())

        {
            Team team = teamRepository.findByNameAndWorkspace(editUserPrivilegedRequest.getNewTeamName(),workspace).orElseThrow(()-> new NotFoundException("team Not found"));
            List<Incident> incidents  = incidentRepository.findByOwner(user);
            if(user.getTeam() != null && !user.getTeam().getName().equals(editUserPrivilegedRequest.getNewTeamName()) && !incidents.isEmpty())
            {
                incidents = incidents.stream().map((incident)->
                {
                    incident.setOwner(null);
                    return incident;
                }).toList();
                incidentRepository.saveAll(incidents);
            }
            user.setTeam(team);


        }
        return userAccountRepository.save(user);

    }
    @PreAuthorize("hasRole('WORKSPACEADMIN')")
    public List<UserAccount> getWorkspaceUsers(UUID workspaceId)
    {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if(authentication == null)
        {
            throw  new LoginException("Unauthenticated user");
        }

        Workspace workspace = workspaceRepository.findById(workspaceId).orElseThrow(()->new NotFoundException("workspace Not found"));
        userAccountRepository.findByEmailAndWorkspace(authentication.getName(),workspace).orElseThrow(()->new UnauthorizedAccessException("admin doesn't exist in the workspace"));
        return userAccountRepository.findByWorkspace(workspace);
    }
    @PreAuthorize("hasRole('WORKSPACEADMIN')")
    public List<UserAccount> getTeamUsers(UUID workspaceId,UUID teamId)
    {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if(authentication == null)
        {
            throw  new UnauthorizedAccessException("Unauthenticated user");
        }
        Workspace workspace = workspaceRepository.findById(workspaceId).orElseThrow(()-> new NotFoundException("workspace Not found"));
        userAccountRepository.findByEmailAndWorkspace(authentication.getName(),workspace).orElseThrow(()->new UnauthorizedAccessException("admin doesn't exist in the workspace"));

        Team team = teamRepository.findByIdAndWorkspace(teamId,workspace).orElseThrow(()-> new NotFoundException("team Not found"));

        return userAccountRepository.findByTeam(team);
    }
    @PreAuthorize("hasRole('PLATFORMADMIN')")
    public Boolean removeUser(UUID userId)
    {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserAccount admin = userAccountRepository.findByEmail(authentication.getName()).orElseThrow(()->new NotFoundException("user Not found"));
        UserAccount user = userAccountRepository.findById(userId).orElseThrow(() -> new NotFoundException("user Not found"));

        if(incidentRepository.existsByReporter(user))
        {
            throw new DeletionRejectedException("user bounded to incidents");
        }

        if(admin.getId().equals(userId))
        {
            throw new DeletionRejectedException("You can't remove platform admin");
        }

            userAccountRepository.delete(user);

            return true;

    }




}
