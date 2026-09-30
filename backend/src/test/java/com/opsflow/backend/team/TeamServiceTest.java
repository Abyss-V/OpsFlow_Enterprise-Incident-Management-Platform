package com.opsflow.backend.team;

import com.opsflow.backend.exception.*;
import com.opsflow.backend.incident.IncidentRepository;
import com.opsflow.backend.service.OperationalService;
import com.opsflow.backend.user.EditUserRequest;
import com.opsflow.backend.user.UserAccount;
import com.opsflow.backend.user.UserAccountRepository;
import com.opsflow.backend.user.UserRole;
import com.opsflow.backend.workspace.Workspace;
import com.opsflow.backend.workspace.WorkspaceRepository;
import org.apache.catalina.User;
import org.aspectj.apache.bcel.classfile.Module;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class TeamServiceTest {
    @Mock
    WorkspaceRepository workspaceRepository;
    @Mock
    UserAccountRepository userAccountRepository;
    @Mock
    TeamRepository teamRepository;
    @Mock
    IncidentRepository incidentRepository;
    @InjectMocks
    TeamService teamService;
    @Test
    @AfterEach
    void clearContext()
    {
        SecurityContextHolder.clearContext();
    }
    void createTeamUnauthorizedAdminAccess()
    {
        Workspace workspace = new Workspace();
        workspace.setId(UUID.randomUUID());
        workspace.setName("workspace1");
        workspace.setCountry("morocco");
        workspace.setCompanyName("BCG X");
        workspace.setcompanyEmail("email@email.com");
        when(workspaceRepository.findById(workspace.getId())).thenReturn(Optional.of(workspace));
        Workspace otherWorkspace = new Workspace();
        otherWorkspace.setId(UUID.randomUUID());
        otherWorkspace.setName("otherWorkspace2");
        otherWorkspace.setCountry("morocco");
        otherWorkspace.setCompanyName("capgemini");
        otherWorkspace.setcompanyEmail("email3@gmail.com");
        UserAccount admin = new UserAccount();
        admin.setRole(UserRole.WORKSPACEADMIN);
        admin.setVerified(true);
        admin.setWorkspace(otherWorkspace);
        admin.setEmail("email1@email.com");

        CreateTeamRequest createTeamRequest = new CreateTeamRequest(workspace.getId(),"team1");
        when(userAccountRepository.findByEmail(admin.getEmail())).thenReturn(Optional.of(admin));
        Authentication authentication = new UsernamePasswordAuthenticationToken("email1@email.com",null,
                List.of(new SimpleGrantedAuthority("ROLE_" + "WORKSPACEADMIN")));

        SecurityContextHolder.getContext().setAuthentication(authentication);
        assertThrows(UnauthorizedAccessException.class,()->
                {
                    teamService.createTeam(workspace.getId(),createTeamRequest);
                }
                );
    }
    @Test
    void createDuplicateTeam()
    {
        Workspace workspace = new Workspace();
        workspace.setId(UUID.randomUUID());
        workspace.setName("workspace1");
        workspace.setCountry("morocco");
        workspace.setCompanyName("BCG X");
        workspace.setcompanyEmail("email@email.com");
        when(workspaceRepository.findById(workspace.getId())).thenReturn(Optional.of(workspace));
        Team team1 = new Team();
        team1.setId(UUID.randomUUID());
        team1.setWorkspace(workspace);
        team1.setName("team1");
        when(teamRepository.findByNameAndWorkspace(team1.getName(),workspace)).thenReturn(Optional.of(team1));
        UserAccount admin = new UserAccount();
        admin.setRole(UserRole.WORKSPACEADMIN);
        admin.setVerified(true);
        admin.setWorkspace(workspace);
        admin.setEmail("email1@email.com");
        admin.setWorkspace(workspace);
        CreateTeamRequest createTeamRequest = new CreateTeamRequest(workspace.getId(),"team1");
        when(userAccountRepository.findByEmail(admin.getEmail())).thenReturn(Optional.of(admin));
        Authentication authentication = new UsernamePasswordAuthenticationToken("email1@email.com",null,
                List.of(new SimpleGrantedAuthority("ROLE_" + "WORKSPACEADMIN")));

        SecurityContextHolder.getContext().setAuthentication(authentication);
        assertThrows(DuplicateException.class,()->
                {
                    teamService.createTeam(workspace.getId(),createTeamRequest);
                }
        );
    }
    @Test
    void createTeam()
    {
        Workspace workspace = new Workspace();
        workspace.setId(UUID.randomUUID());
        workspace.setName("workspace1");
        workspace.setCountry("morocco");
        workspace.setCompanyName("BCG X");
        workspace.setcompanyEmail("email@email.com");
        when(workspaceRepository.findById(workspace.getId())).thenReturn(Optional.of(workspace));

        Team team1 = new Team();
        team1.setId(UUID.randomUUID());
        team1.setWorkspace(workspace);
        team1.setName("team1");
        when(teamRepository.findByNameAndWorkspace(team1.getName(),workspace)).thenReturn(Optional.empty());

        UserAccount admin = new UserAccount();
        admin.setRole(UserRole.WORKSPACEADMIN);
        admin.setVerified(true);
        admin.setWorkspace(workspace);
        admin.setEmail("email1@email.com");


        CreateTeamRequest createTeamRequest = new CreateTeamRequest(workspace.getId(),"team1");
        when(userAccountRepository.findByEmail(admin.getEmail())).thenReturn(Optional.of(admin));
        Authentication authentication = new UsernamePasswordAuthenticationToken("email1@email.com",null,
                List.of(new SimpleGrantedAuthority("ROLE_" + "WORKSPACEADMIN")));
        when(teamRepository.save(any(Team.class))).thenReturn(team1);
        SecurityContextHolder.getContext().setAuthentication(authentication);
        Team team = teamService.createTeam(workspace.getId(),createTeamRequest);
        assertEquals("team1",team.getName());

    }
    @Test
    void editTeamUnauthorizedAccess()
    {
        Workspace workspace = new Workspace();
        workspace.setId(UUID.randomUUID());
        workspace.setName("workspace1");
        workspace.setCountry("morocco");
        workspace.setCompanyName("BCG X");
        workspace.setcompanyEmail("email@email.com");
        when(workspaceRepository.findById(workspace.getId())).thenReturn(Optional.of(workspace));
        Workspace otherWorkspace = new Workspace();
        otherWorkspace.setId(UUID.randomUUID());
        otherWorkspace.setName("otherWorkspace2");
        otherWorkspace.setCountry("morocco");
        otherWorkspace.setCompanyName("capgemini");
        otherWorkspace.setcompanyEmail("email3@gmail.com");
        UserAccount admin = new UserAccount();
        admin.setRole(UserRole.WORKSPACEADMIN);
        admin.setVerified(true);
        admin.setWorkspace(otherWorkspace);
        admin.setEmail("email1@email.com");
        Team team1 = new Team();
        team1.setId(UUID.randomUUID());
        team1.setWorkspace(workspace);
        team1.setName("team1");
        EditTeamRequest editTeamRequest = new EditTeamRequest("team1");
        when(userAccountRepository.findByEmail(admin.getEmail())).thenReturn(Optional.of(admin));
        Authentication authentication = new UsernamePasswordAuthenticationToken("email1@email.com",null,
                List.of(new SimpleGrantedAuthority("ROLE_" + "WORKSPACEADMIN")));

        SecurityContextHolder.getContext().setAuthentication(authentication);
        assertThrows(UnauthorizedAccessException.class,()->
                {
                    teamService.editTeam(workspace.getId(),team1.getId(),editTeamRequest);
                }
        );
    }
    @Test
    void editTeamDuplicate()
    {
        Workspace workspace = new Workspace();
        workspace.setId(UUID.randomUUID());
        workspace.setName("workspace1");
        workspace.setCountry("morocco");
        workspace.setCompanyName("BCG X");
        workspace.setcompanyEmail("email@email.com");
        when(workspaceRepository.findById(workspace.getId())).thenReturn(Optional.of(workspace));
        UserAccount admin = new UserAccount();
        admin.setRole(UserRole.WORKSPACEADMIN);
        admin.setVerified(true);
        admin.setWorkspace(workspace);
        admin.setEmail("email1@email.com");
        Team team1 = new Team();
        team1.setId(UUID.randomUUID());
        team1.setWorkspace(workspace);
        team1.setName("team1");
        Team team2 = new Team();
        team2.setId(UUID.randomUUID());
        team2.setWorkspace(workspace);
        team2.setName("team2");
        when(teamRepository.findByIdAndWorkspace(team1.getId(),workspace)).thenReturn(Optional.of(team1));
        when(teamRepository.findByNameAndWorkspace("team2",workspace)).thenReturn(Optional.of(team2));
        EditTeamRequest editTeamRequest = new EditTeamRequest("team2");
        when(userAccountRepository.findByEmail(admin.getEmail())).thenReturn(Optional.of(admin));
        Authentication authentication = new UsernamePasswordAuthenticationToken("email1@email.com",null,
                List.of(new SimpleGrantedAuthority("ROLE_" + "WORKSPACEADMIN")));

        SecurityContextHolder.getContext().setAuthentication(authentication);
        assertThrows(DuplicateException.class,()->
                {
                    teamService.editTeam(workspace.getId(),team1.getId(),editTeamRequest);
                }
        );
    }
    @Test
    void editTeam()
    {
        Workspace workspace = new Workspace();
        workspace.setId(UUID.randomUUID());
        workspace.setName("workspace1");
        workspace.setCountry("morocco");
        workspace.setCompanyName("BCG X");
        workspace.setcompanyEmail("email@email.com");
        when(workspaceRepository.findById(workspace.getId())).thenReturn(Optional.of(workspace));
        Workspace otherWorkspace = new Workspace();
        UserAccount admin = new UserAccount();
        admin.setRole(UserRole.WORKSPACEADMIN);
        admin.setVerified(true);
        admin.setWorkspace(workspace);
        admin.setEmail("email1@email.com");
        Team team1 = new Team();
        team1.setId(UUID.randomUUID());
        team1.setWorkspace(workspace);
        team1.setName("team1");
        when(teamRepository.findByIdAndWorkspace(team1.getId(),workspace)).thenReturn(Optional.of(team1));

        when(teamRepository.findByNameAndWorkspace("team2",workspace)).thenReturn(Optional.empty());
        EditTeamRequest editTeamRequest = new EditTeamRequest("team2");
        when(userAccountRepository.findByEmail(admin.getEmail())).thenReturn(Optional.of(admin));
        Authentication authentication = new UsernamePasswordAuthenticationToken("email1@email.com",null,
                List.of(new SimpleGrantedAuthority("ROLE_" + "WORKSPACEADMIN")));

        SecurityContextHolder.getContext().setAuthentication(authentication);
        when(teamRepository.save(any(Team.class))).thenReturn(team1);
        Team team = teamService.editTeam(workspace.getId(),team1.getId(),editTeamRequest);
        assertEquals("team2",team.getName());

    }

    @Test
    void removeTeamUnauthorizedAccess()
    {
        Workspace workspace = new Workspace();
        workspace.setId(UUID.randomUUID());
        workspace.setName("workspace1");
        workspace.setCountry("morocco");
        workspace.setCompanyName("BCG X");
        workspace.setcompanyEmail("email@email.com");
        when(workspaceRepository.findById(workspace.getId())).thenReturn(Optional.of(workspace));
        Workspace otherWorkspace = new Workspace();
        otherWorkspace.setId(UUID.randomUUID());
        otherWorkspace.setName("otherWorkspace2");
        otherWorkspace.setCountry("morocco");
        otherWorkspace.setCompanyName("capgemini");
        otherWorkspace.setcompanyEmail("email3@gmail.com");
        UserAccount admin = new UserAccount();
        admin.setRole(UserRole.WORKSPACEADMIN);
        admin.setVerified(true);
        admin.setWorkspace(otherWorkspace);
        admin.setEmail("email1@email.com");
        Team team1 = new Team();
        team1.setId(UUID.randomUUID());
        team1.setWorkspace(workspace);
        team1.setName("team1");

        when(userAccountRepository.findByEmail(admin.getEmail())).thenReturn(Optional.of(admin));
        Authentication authentication = new UsernamePasswordAuthenticationToken("email1@email.com",null,
                List.of(new SimpleGrantedAuthority("ROLE_" + "WORKSPACEADMIN")));

        SecurityContextHolder.getContext().setAuthentication(authentication);
        assertThrows(UnauthorizedAccessException.class,()->
                {
                    teamService.removeTeam(workspace.getId(),team1.getId());
                }
        );
    }
    @Test
    void removeTeamAlreadyBounded()
    {
        Workspace workspace = new Workspace();
        workspace.setId(UUID.randomUUID());
        workspace.setName("workspace1");
        workspace.setCountry("morocco");
        workspace.setCompanyName("BCG X");
        workspace.setcompanyEmail("email@email.com");
        when(workspaceRepository.findById(workspace.getId())).thenReturn(Optional.of(workspace));
        UserAccount admin = new UserAccount();
        admin.setRole(UserRole.WORKSPACEADMIN);
        admin.setVerified(true);
        admin.setWorkspace(workspace);
        admin.setEmail("email1@email.com");
        OperationalService service = new OperationalService();
        service.setName("serv1");
        Team team1 = new Team();
        team1.setId(UUID.randomUUID());
        team1.setWorkspace(workspace);
        team1.setName("team1");
        team1.setService(service);

        when(teamRepository.findByIdAndWorkspace(team1.getId(),workspace)).thenReturn(Optional.of(team1));

        when(userAccountRepository.findByEmail(admin.getEmail())).thenReturn(Optional.of(admin));
        Authentication authentication = new UsernamePasswordAuthenticationToken("email1@email.com",null,
                List.of(new SimpleGrantedAuthority("ROLE_" + "WORKSPACEADMIN")));

        SecurityContextHolder.getContext().setAuthentication(authentication);
        assertThrows(DeletionRejectedException.class,()->
                {
                    teamService.removeTeam(workspace.getId(),team1.getId());
                }
        );
    }
    @Test
    void removeTeam()
    {
        Workspace workspace = new Workspace();
        workspace.setId(UUID.randomUUID());
        workspace.setName("workspace1");
        workspace.setCountry("morocco");
        workspace.setCompanyName("BCG X");
        workspace.setcompanyEmail("email@email.com");
        when(workspaceRepository.findById(workspace.getId())).thenReturn(Optional.of(workspace));
        UserAccount admin = new UserAccount();
        admin.setRole(UserRole.WORKSPACEADMIN);
        admin.setVerified(true);
        admin.setWorkspace(workspace);
        admin.setEmail("email1@email.com");

        Team team1 = new Team();
        team1.setId(UUID.randomUUID());
        team1.setWorkspace(workspace);
        team1.setName("team1");

        when(teamRepository.findByIdAndWorkspace(team1.getId(),workspace)).thenReturn(Optional.of(team1));

        when(userAccountRepository.findByEmail(admin.getEmail())).thenReturn(Optional.of(admin));
        Authentication authentication = new UsernamePasswordAuthenticationToken("email1@email.com",null,
                List.of(new SimpleGrantedAuthority("ROLE_" + "WORKSPACEADMIN")));

        SecurityContextHolder.getContext().setAuthentication(authentication);
        Boolean removed = teamService.removeTeam(workspace.getId(),team1.getId());
        assertEquals(true,removed);

    }
    @Test
    void addUserToTeamUnauthorizedAccess()
    {
        Workspace workspace = new Workspace();
        workspace.setId(UUID.randomUUID());
        workspace.setName("workspace1");
        workspace.setCountry("morocco");
        workspace.setCompanyName("BCG X");
        workspace.setcompanyEmail("email@email.com");
        when(workspaceRepository.findById(workspace.getId())).thenReturn(Optional.of(workspace));
        Workspace otherWorkspace = new Workspace();
        otherWorkspace.setId(UUID.randomUUID());
        otherWorkspace.setName("otherWorkspace2");
        otherWorkspace.setCountry("morocco");
        otherWorkspace.setCompanyName("capgemini");
        otherWorkspace.setcompanyEmail("email3@gmail.com");
        UserAccount admin = new UserAccount();
        admin.setRole(UserRole.WORKSPACEADMIN);
        admin.setVerified(true);
        admin.setWorkspace(otherWorkspace);
        admin.setEmail("email1@email.com");
        Team team1 = new Team();
        team1.setId(UUID.randomUUID());
        team1.setWorkspace(otherWorkspace);
        team1.setName("team1");
        UserAccount user = new UserAccount();
        user.setName("user1");
        user.setEmail("email@email.com");
        user.setRole(UserRole.EMPLOYEE);
        user.setVerified(true);
        user.setWorkspace(workspace);
        when(userAccountRepository.findByEmail(admin.getEmail())).thenReturn(Optional.of(admin));
        Authentication authentication = new UsernamePasswordAuthenticationToken("email1@email.com",null,
                List.of(new SimpleGrantedAuthority("ROLE_" + "WORKSPACEADMIN")));

        SecurityContextHolder.getContext().setAuthentication(authentication);
        assertThrows(UnauthorizedAccessException.class,()->
                {
                    teamService.addUserToTeam(workspace.getId(),team1.getId(),user.getEmail());
                }
        );

    }
    @Test
    void addUserToTeamAlreadyInTeam()
    {
        Workspace workspace = new Workspace();
        workspace.setId(UUID.randomUUID());
        workspace.setName("workspace1");
        workspace.setCountry("morocco");
        workspace.setCompanyName("BCG X");
        workspace.setcompanyEmail("email@email.com");
        when(workspaceRepository.findById(workspace.getId())).thenReturn(Optional.of(workspace));
        UserAccount admin = new UserAccount();
        admin.setRole(UserRole.WORKSPACEADMIN);
        admin.setVerified(true);
        admin.setWorkspace(workspace);
        admin.setEmail("email1@email.com");
        Team team1 = new Team();
        team1.setId(UUID.randomUUID());
        team1.setWorkspace(workspace);
        team1.setName("team1");
        UserAccount user = new UserAccount();
        user.setName("user1");
        user.setEmail("email@email.com");
        user.setRole(UserRole.EMPLOYEE);
        user.setVerified(true);
        user.setTeam(team1);
        user.setWorkspace(workspace);
        when(userAccountRepository.findByEmail(user.getEmail())).thenReturn(Optional.of(user));
        when(userAccountRepository.findByEmail(admin.getEmail())).thenReturn(Optional.of(admin));
        Authentication authentication = new UsernamePasswordAuthenticationToken("email1@email.com",null,
                List.of(new SimpleGrantedAuthority("ROLE_" + "WORKSPACEADMIN")));

        SecurityContextHolder.getContext().setAuthentication(authentication);
        assertThrows(ConflictException.class,()->
                {
                    teamService.addUserToTeam(workspace.getId(),team1.getId(),user.getEmail());
                }
        );

    }
    @Test
    void addUserToTeamUnverified()
    {
        Workspace workspace = new Workspace();
        workspace.setId(UUID.randomUUID());
        workspace.setName("workspace1");
        workspace.setCountry("morocco");
        workspace.setCompanyName("BCG X");
        workspace.setcompanyEmail("email@email.com");
        when(workspaceRepository.findById(workspace.getId())).thenReturn(Optional.of(workspace));
        UserAccount admin = new UserAccount();
        admin.setRole(UserRole.WORKSPACEADMIN);
        admin.setVerified(true);
        admin.setWorkspace(workspace);
        admin.setEmail("email1@email.com");
        Team team1 = new Team();
        team1.setId(UUID.randomUUID());
        team1.setWorkspace(workspace);
        team1.setName("team1");
        UserAccount user = new UserAccount();
        user.setName("user1");
        user.setEmail("email@email.com");
        user.setRole(UserRole.EMPLOYEE);
        user.setVerified(false);
        user.setWorkspace(workspace);
        when(userAccountRepository.findByEmail(user.getEmail())).thenReturn(Optional.of(user));
        when(userAccountRepository.findByEmail(admin.getEmail())).thenReturn(Optional.of(admin));
        Authentication authentication = new UsernamePasswordAuthenticationToken("email1@email.com",null,
                List.of(new SimpleGrantedAuthority("ROLE_" + "WORKSPACEADMIN")));

        SecurityContextHolder.getContext().setAuthentication(authentication);
        assertThrows(VerificationException.class,()->
                {
                    teamService.addUserToTeam(workspace.getId(),team1.getId(),user.getEmail());
                }
        );

    }
    @Test
    void addUserToTeamDifferentWorkspaces()
    {
        Workspace workspace = new Workspace();
        workspace.setId(UUID.randomUUID());
        workspace.setName("workspace1");
        workspace.setCountry("morocco");
        workspace.setCompanyName("BCG X");
        workspace.setcompanyEmail("email@email.com");
        when(workspaceRepository.findById(workspace.getId())).thenReturn(Optional.of(workspace));
        Workspace otherWorkspace = new Workspace();
        otherWorkspace.setId(UUID.randomUUID());
        otherWorkspace.setName("workspace1");
        otherWorkspace.setCountry("morocco");
        otherWorkspace.setCompanyName("BCG X");
        otherWorkspace.setcompanyEmail("email@email.com");
        UserAccount admin = new UserAccount();
        admin.setRole(UserRole.WORKSPACEADMIN);
        admin.setVerified(true);
        admin.setWorkspace(workspace);
        admin.setEmail("email1@email.com");
        Team team1 = new Team();
        team1.setId(UUID.randomUUID());
        team1.setWorkspace(workspace);
        team1.setName("team1");
        UserAccount user = new UserAccount();
        user.setName("user1");
        user.setEmail("email@email.com");
        user.setRole(UserRole.EMPLOYEE);
        user.setVerified(true);
        user.setWorkspace(otherWorkspace);
        when(teamRepository.findByIdAndWorkspace(team1.getId(),workspace)).thenReturn(Optional.of(team1));
        when(userAccountRepository.findByEmail(user.getEmail())).thenReturn(Optional.of(user));
        when(userAccountRepository.findByEmail(admin.getEmail())).thenReturn(Optional.of(admin));
        Authentication authentication = new UsernamePasswordAuthenticationToken("email1@email.com",null,
                List.of(new SimpleGrantedAuthority("ROLE_" + "WORKSPACEADMIN")));

        SecurityContextHolder.getContext().setAuthentication(authentication);
        assertThrows(ConflictException.class,()->
                {
                    teamService.addUserToTeam(workspace.getId(),team1.getId(),user.getEmail());
                }
        );

    }
    @Test
    void addUserToTeam()
    {
        Workspace workspace = new Workspace();
        workspace.setId(UUID.randomUUID());
        workspace.setName("workspace1");
        workspace.setCountry("morocco");
        workspace.setCompanyName("BCG X");
        workspace.setcompanyEmail("email@email.com");
        when(workspaceRepository.findById(workspace.getId())).thenReturn(Optional.of(workspace));
        UserAccount admin = new UserAccount();
        admin.setRole(UserRole.WORKSPACEADMIN);
        admin.setVerified(true);
        admin.setWorkspace(workspace);
        admin.setEmail("email1@email.com");
        Team team1 = new Team();
        team1.setId(UUID.randomUUID());
        team1.setWorkspace(workspace);
        team1.setName("team1");
        UserAccount user = new UserAccount();
        user.setName("user1");
        user.setEmail("email@email.com");
        user.setRole(UserRole.EMPLOYEE);
        user.setVerified(true);
        user.setWorkspace(workspace);
        when(teamRepository.findByIdAndWorkspace(team1.getId(),workspace)).thenReturn(Optional.of(team1));

        when(userAccountRepository.findByEmail(user.getEmail())).thenReturn(Optional.of(user));
        when(userAccountRepository.findByEmail(admin.getEmail())).thenReturn(Optional.of(admin));
        Authentication authentication = new UsernamePasswordAuthenticationToken("email1@email.com",null,
                List.of(new SimpleGrantedAuthority("ROLE_" + "WORKSPACEADMIN")));

        SecurityContextHolder.getContext().setAuthentication(authentication);
        when(userAccountRepository.save(any(UserAccount.class))).thenReturn(user);
        UserAccount u = teamService.addUserToTeam(workspace.getId(),team1.getId(),user.getEmail());
        assertEquals("team1",u.getTeam().getName());

    }
    @Test
    void editUserTeamUnauthorizedAccess() {
        Workspace workspace = new Workspace();
        workspace.setId(UUID.randomUUID());
        workspace.setName("workspace1");
        workspace.setCountry("morocco");
        workspace.setCompanyName("BCG X");
        workspace.setcompanyEmail("email@email.com");
        when(workspaceRepository.findById(workspace.getId())).thenReturn(Optional.of(workspace));
        Workspace otherWorkspace = new Workspace();
        otherWorkspace.setId(UUID.randomUUID());
        otherWorkspace.setName("otherWorkspace2");
        otherWorkspace.setCountry("morocco");
        otherWorkspace.setCompanyName("capgemini");
        otherWorkspace.setcompanyEmail("email3@gmail.com");
        UserAccount admin = new UserAccount();
        admin.setRole(UserRole.WORKSPACEADMIN);
        admin.setVerified(true);
        admin.setWorkspace(otherWorkspace);
        admin.setEmail("email1@email.com");
        Team team1 = new Team();
        team1.setId(UUID.randomUUID());
        team1.setWorkspace(otherWorkspace);
        team1.setName("team1");
        UserAccount user = new UserAccount();
        user.setName("user1");
        user.setEmail("email@email.com");
        user.setRole(UserRole.EMPLOYEE);
        user.setVerified(true);
        user.setWorkspace(workspace);
        EditTeamUserRequest editTeamUserRequest = new EditTeamUserRequest("team1", UserRole.AGENT.name());
        when(userAccountRepository.findByEmail(admin.getEmail())).thenReturn(Optional.of(admin));
        Authentication authentication = new UsernamePasswordAuthenticationToken("email1@email.com", null,
                List.of(new SimpleGrantedAuthority("ROLE_" + "WORKSPACEADMIN")));

        SecurityContextHolder.getContext().setAuthentication(authentication);
        assertThrows(UnauthorizedAccessException.class, () ->
                {
                    teamService.editTeamUser(workspace.getId(), team1.getId(), user.getId(), editTeamUserRequest);
                }
        );
    }
        @Test
        void editUserInTeamNotInWorkspace()
        {
            Workspace workspace = new Workspace();
            workspace.setId(UUID.randomUUID());
            workspace.setName("workspace1");
            workspace.setCountry("morocco");
            workspace.setCompanyName("BCG X");
            workspace.setcompanyEmail("email@email.com");
            when(workspaceRepository.findById(workspace.getId())).thenReturn(Optional.of(workspace));
            Workspace otherWorkspace = new Workspace();
            otherWorkspace.setId(UUID.randomUUID());
            otherWorkspace.setName("otherWorkspace2");
            otherWorkspace.setCountry("morocco");
            otherWorkspace.setCompanyName("capgemini");
            otherWorkspace.setcompanyEmail("email3@gmail.com");
            UserAccount admin = new UserAccount();
            admin.setRole(UserRole.WORKSPACEADMIN);
            admin.setVerified(true);
            admin.setWorkspace(workspace);
            admin.setEmail("email1@email.com");
            Team team1 = new Team();
            team1.setId(UUID.randomUUID());
            team1.setWorkspace(workspace);
            team1.setName("team1");
            UserAccount user = new UserAccount();
            user.setName("user1");
            user.setEmail("email@email.com");
            user.setRole(UserRole.EMPLOYEE);
            user.setVerified(true);
            user.setWorkspace(otherWorkspace);
            EditTeamUserRequest editTeamUserRequest = new EditTeamUserRequest("team1", UserRole.AGENT.name());
            when(userAccountRepository.findByIdAndTeam(user.getId(),team1)).thenReturn(Optional.of(user));
            when(teamRepository.findByIdAndWorkspace(team1.getId(),workspace)).thenReturn(Optional.of(team1));
            when(userAccountRepository.findByEmail(admin.getEmail())).thenReturn(Optional.of(admin));
            Authentication authentication = new UsernamePasswordAuthenticationToken("email1@email.com",null,
                    List.of(new SimpleGrantedAuthority("ROLE_" + "WORKSPACEADMIN")));

            SecurityContextHolder.getContext().setAuthentication(authentication);
            assertThrows(ConflictException.class,()->
                    {
                        teamService.editTeamUser(workspace.getId(),team1.getId(),user.getId(),editTeamUserRequest);
                    }
            );

        }
    @Test
    void editUserTeamNotInWorkspace()
    {
        Workspace workspace = new Workspace();
        workspace.setId(UUID.randomUUID());
        workspace.setName("workspace1");
        workspace.setCountry("morocco");
        workspace.setCompanyName("BCG X");
        workspace.setcompanyEmail("email@email.com");
        when(workspaceRepository.findById(workspace.getId())).thenReturn(Optional.of(workspace));
        Workspace otherWorkspace = new Workspace();
        otherWorkspace.setId(UUID.randomUUID());
        otherWorkspace.setName("otherWorkspace2");
        otherWorkspace.setCountry("morocco");
        otherWorkspace.setCompanyName("capgemini");
        otherWorkspace.setcompanyEmail("email3@gmail.com");
        UserAccount admin = new UserAccount();
        admin.setRole(UserRole.WORKSPACEADMIN);
        admin.setVerified(true);
        admin.setWorkspace(workspace);
        admin.setEmail("email1@email.com");
        Team team1 = new Team();
        team1.setId(UUID.randomUUID());
        team1.setWorkspace(workspace);
        team1.setName("team1");
        Team team2 = new Team();
        team2.setId(UUID.randomUUID());
        team2.setWorkspace(otherWorkspace);
        team2.setName("team2");
        UserAccount user = new UserAccount();
        user.setName("user1");
        user.setEmail("email@email.com");
        user.setRole(UserRole.EMPLOYEE);
        user.setTeam(team1);
        user.setVerified(true);
        user.setWorkspace(workspace);
        EditTeamUserRequest editTeamUserRequest = new EditTeamUserRequest("team2", UserRole.AGENT.name());
        when(userAccountRepository.findByIdAndTeam(user.getId(),team1)).thenReturn(Optional.of(user));
        when(teamRepository.findByNameAndWorkspace("team2",workspace)).thenReturn(Optional.empty());
        when(teamRepository.findByIdAndWorkspace(team1.getId(),workspace)).thenReturn(Optional.of(team1));
        when(userAccountRepository.findByEmail(admin.getEmail())).thenReturn(Optional.of(admin));
        Authentication authentication = new UsernamePasswordAuthenticationToken("email1@email.com",null,
                List.of(new SimpleGrantedAuthority("ROLE_" + "WORKSPACEADMIN")));

        SecurityContextHolder.getContext().setAuthentication(authentication);
        assertThrows(NotFoundException.class,()->
                {
                    teamService.editTeamUser(workspace.getId(),team1.getId(),user.getId(),editTeamUserRequest);
                }
        );

    }
    @Test
    void editTeamUser()
    {
        Workspace workspace = new Workspace();
        workspace.setId(UUID.randomUUID());
        workspace.setName("workspace1");
        workspace.setCountry("morocco");
        workspace.setCompanyName("BCG X");
        workspace.setcompanyEmail("email@email.com");
        when(workspaceRepository.findById(workspace.getId())).thenReturn(Optional.of(workspace));

        UserAccount admin = new UserAccount();
        admin.setRole(UserRole.WORKSPACEADMIN);
        admin.setVerified(true);
        admin.setWorkspace(workspace);
        admin.setEmail("email1@email.com");
        Team team1 = new Team();
        team1.setId(UUID.randomUUID());
        team1.setWorkspace(workspace);
        team1.setName("team1");
        UserAccount user = new UserAccount();
        user.setName("user1");
        user.setEmail("email@email.com");
        user.setRole(UserRole.EMPLOYEE);
        user.setVerified(true);
        user.setWorkspace(workspace);
        EditTeamUserRequest editTeamUserRequest = new EditTeamUserRequest("team1", UserRole.AGENT.name());
        when(teamRepository.findByNameAndWorkspace("team1",workspace)).thenReturn(Optional.of(team1));
        when(userAccountRepository.findByIdAndTeam(user.getId(),team1)).thenReturn(Optional.of(user));
        when(teamRepository.findByIdAndWorkspace(team1.getId(),workspace)).thenReturn(Optional.of(team1));
        when(userAccountRepository.findByEmail(admin.getEmail())).thenReturn(Optional.of(admin));
        Authentication authentication = new UsernamePasswordAuthenticationToken("email1@email.com",null,
                List.of(new SimpleGrantedAuthority("ROLE_" + "WORKSPACEADMIN")));

        SecurityContextHolder.getContext().setAuthentication(authentication);
        when(userAccountRepository.save(any())).thenReturn(user);
        teamService.editTeamUser(workspace.getId(),team1.getId(),user.getId(),editTeamUserRequest);
        assertEquals("team1",user.getTeam().getName());


    }
    @Test
    void kickTeamUserUnauthorizedAccess()
    {
        Workspace workspace = new Workspace();
        workspace.setId(UUID.randomUUID());
        workspace.setName("workspace1");
        workspace.setCountry("morocco");
        workspace.setCompanyName("BCG X");
        workspace.setcompanyEmail("email@email.com");
        when(workspaceRepository.findById(workspace.getId())).thenReturn(Optional.of(workspace));
        Workspace otherWorkspace = new Workspace();
        otherWorkspace.setId(UUID.randomUUID());
        otherWorkspace.setName("otherWorkspace2");
        otherWorkspace.setCountry("morocco");
        otherWorkspace.setCompanyName("capgemini");
        otherWorkspace.setcompanyEmail("email3@gmail.com");
        UserAccount admin = new UserAccount();
        admin.setRole(UserRole.WORKSPACEADMIN);
        admin.setVerified(true);
        admin.setWorkspace(otherWorkspace);
        admin.setEmail("email1@email.com");
        Team team1 = new Team();
        team1.setId(UUID.randomUUID());
        team1.setWorkspace(otherWorkspace);
        team1.setName("team1");
        UserAccount user = new UserAccount();
        user.setName("user1");
        user.setEmail("email@email.com");
        user.setRole(UserRole.EMPLOYEE);
        user.setVerified(true);
        user.setWorkspace(workspace);
        when(userAccountRepository.findByEmail(admin.getEmail())).thenReturn(Optional.of(admin));
        Authentication authentication = new UsernamePasswordAuthenticationToken("email1@email.com",null,
                List.of(new SimpleGrantedAuthority("ROLE_" + "WORKSPACEADMIN")));

        SecurityContextHolder.getContext().setAuthentication(authentication);
        assertThrows(UnauthorizedAccessException.class,()->
                {
                    teamService.kickfromteam(workspace.getId(),team1.getId(),user.getId());
                }
        );

    }
    @Test
    void kickTeamUser()
    {
        Workspace workspace = new Workspace();
        workspace.setId(UUID.randomUUID());
        workspace.setName("workspace1");
        workspace.setCountry("morocco");
        workspace.setCompanyName("BCG X");
        workspace.setcompanyEmail("email@email.com");
        when(workspaceRepository.findById(workspace.getId())).thenReturn(Optional.of(workspace));
        UserAccount admin = new UserAccount();
        admin.setRole(UserRole.WORKSPACEADMIN);
        admin.setVerified(true);
        admin.setWorkspace(workspace);
        admin.setEmail("email1@email.com");
        Team team1 = new Team();
        team1.setId(UUID.randomUUID());
        team1.setWorkspace(workspace);
        team1.setName("team1");
        UserAccount user = new UserAccount();
        user.setName("user1");
        user.setEmail("email@email.com");
        user.setRole(UserRole.AGENT);
        user.setTeam(team1);
        user.setVerified(true);
        user.setWorkspace(workspace);
        when(teamRepository.findByIdAndWorkspace(team1.getId(),workspace)).thenReturn(Optional.of(team1));
        when(userAccountRepository.findByIdAndTeam(user.getId(),team1)).thenReturn(Optional.of(user));
        when(userAccountRepository.findByEmail(admin.getEmail())).thenReturn(Optional.of(admin));
        Authentication authentication = new UsernamePasswordAuthenticationToken("email1@email.com",null,
                List.of(new SimpleGrantedAuthority("ROLE_" + "WORKSPACEADMIN")));

        SecurityContextHolder.getContext().setAuthentication(authentication);

        when(userAccountRepository.save(any(UserAccount.class))).thenReturn(user);
        UserAccount removedUser = teamService.kickfromteam(workspace.getId(),team1.getId(),user.getId());
        assertNull(removedUser.getTeam());


    }
    @Test
    void getTeams ()
    {
        Team team = new Team();
        Workspace workspace = new Workspace();
        workspace.setId(UUID.randomUUID());
        workspace.setName("workspace1");
        workspace.setCountry("morocco");
        workspace.setCompanyName("BCG X");
        workspace.setcompanyEmail("email@email.com");
        UserAccount admin = new UserAccount();
        admin.setRole(UserRole.WORKSPACEADMIN);
        admin.setVerified(true);
        admin.setWorkspace(workspace);
        admin.setEmail("email1@email.com");
        Authentication authentication = new UsernamePasswordAuthenticationToken("email1@email.com",null,
                List.of(new SimpleGrantedAuthority("ROLE_" + "WORKSPACEADMIN")));

        SecurityContextHolder.getContext().setAuthentication(authentication);
        when(userAccountRepository.findByEmail(authentication.getName())).thenReturn(Optional.of(admin));
        when(workspaceRepository.findById(workspace.getId())).thenReturn(Optional.of(workspace));
        when(teamRepository.findByWorkspace(workspace)).thenReturn(List.of(team));
        List <Team> teams = teamService.getTeams(workspace.getId());
        assertFalse(teams.isEmpty());
    }
    @Test
    void getTeam ()
    {

        Workspace workspace = new Workspace();
        workspace.setId(UUID.randomUUID());
        workspace.setName("workspace1");
        workspace.setCountry("morocco");
        workspace.setCompanyName("BCG X");
        workspace.setcompanyEmail("email@email.com");
        Team team = new Team();
        team.setWorkspace(workspace);
        team.setId(UUID.randomUUID());
        team.setName("team1");
        UserAccount admin = new UserAccount();
        admin.setRole(UserRole.WORKSPACEADMIN);
        admin.setVerified(true);
        admin.setWorkspace(workspace);
        admin.setEmail("email1@email.com");
        Authentication authentication = new UsernamePasswordAuthenticationToken("email1@email.com",null,
                List.of(new SimpleGrantedAuthority("ROLE_" + "WORKSPACEADMIN")));

        SecurityContextHolder.getContext().setAuthentication(authentication);
        when(userAccountRepository.findByEmail(authentication.getName())).thenReturn(Optional.of(admin));
        when(workspaceRepository.findById(workspace.getId())).thenReturn(Optional.of(workspace));
        when(teamRepository.findByIdAndWorkspace(team.getId(),workspace)).thenReturn(Optional.of(team));
        Team t = teamService.getTeam(workspace.getId(),team.getId());
        assertEquals(t.getName(),team.getName());
    }
}



