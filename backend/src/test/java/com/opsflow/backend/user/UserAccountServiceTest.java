package com.opsflow.backend.user;

import com.opsflow.backend.exception.DeletionRejectedException;
import com.opsflow.backend.exception.DuplicateException;
import com.opsflow.backend.exception.UnauthorizedAccessException;
import com.opsflow.backend.exception.VerificationException;
import com.opsflow.backend.incident.IncidentRepository;
import com.opsflow.backend.team.Team;
import com.opsflow.backend.team.TeamRepository;
import com.opsflow.backend.workspace.Workspace;
import com.opsflow.backend.workspace.WorkspaceRepository;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.opsflow.backend.exception.LoginException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;


@ExtendWith(MockitoExtension.class)
public class UserAccountServiceTest {
    @Mock
    WorkspaceRepository workspaceRepository;
    @Mock
    UserAccountRepository userAccountRepository;
    @Mock
    TeamRepository teamRepository;
    @Mock
    IncidentRepository incidentRepository;
    @Mock
    PasswordEncoder passwordEncoder;
    @InjectMocks
    UserAccountService userAccountService;

    @AfterEach
    void clearContext()
    {
        SecurityContextHolder.clearContext();
    }
    @Test
    void editProfileUnauthorizedTest()
    {
        UserAccount user = new UserAccount();
        user.setId(UUID.randomUUID());
        user.setName("user1");
        user.setPassword("pass123");
        user.setEmail("email@email.com");
        when(userAccountRepository.findById(user.getId())).thenReturn(Optional.of(user));
        EditUserRequest editUserRequest = new EditUserRequest("user1","email@email.com","pass123");
        assertThrows(UnauthorizedAccessException.class,()->
        {
            userAccountService.editProfile(user.getId(), editUserRequest);
        });


    }
    @Test
    void editProfileUnauthorizedEmailTest()
    {
        UserAccount user = new UserAccount();
        user.setId(UUID.randomUUID());
        user.setName("user1");
        user.setPassword("pass123");
        user.setEmail("email@email.com");
        Authentication authentication = new UsernamePasswordAuthenticationToken("email1@email.com",null,
                List.of(new SimpleGrantedAuthority("ROLE_" + "EMPLOYEE")));

        SecurityContextHolder.getContext().setAuthentication(authentication);
        when(userAccountRepository.findById(user.getId())).thenReturn(Optional.of(user));
        EditUserRequest editUserRequest = new EditUserRequest("user1","email@email.com","pass123");
        assertThrows(UnauthorizedAccessException.class,()->
        {
            userAccountService.editProfile(user.getId(), editUserRequest);
        });


    }
    @Test
    void editProfileDupTest()
    {
        UserAccount user = new UserAccount();
        user.setId(UUID.randomUUID());
        user.setName("user1");
        user.setPassword("pass123");
        user.setEmail("email1@email.com");
        UserAccount user2 = new UserAccount();
        user2.setId(UUID.randomUUID());
        user2.setName("user1");
        user2.setPassword("pass123");
        user2.setEmail("email1@email.com");
        Authentication authentication = new UsernamePasswordAuthenticationToken("email1@email.com",null,
                List.of(new SimpleGrantedAuthority("ROLE_" + "EMPLOYEE")));

        SecurityContextHolder.getContext().setAuthentication(authentication);
        when(userAccountRepository.findById(user.getId())).thenReturn(Optional.of(user));
        EditUserRequest editUserRequest = new EditUserRequest("user1","email2@email.com","pass123");
        when(userAccountRepository.findByEmail(editUserRequest.getEmail())).thenReturn(Optional.of(user2));

        assertThrows(DuplicateException.class,()->
        {
            userAccountService.editProfile(user.getId(), editUserRequest);
        });


    }
    @Test
    void editProfileTest()
    {
        UserAccount user = new UserAccount();
        user.setId(UUID.randomUUID());
        user.setName("user1");
        user.setPassword("pass123");
        user.setEmail("email1@email.com");

        Authentication authentication = new UsernamePasswordAuthenticationToken("email1@email.com",null,
                List.of(new SimpleGrantedAuthority("ROLE_" + "EMPLOYEE")));

        SecurityContextHolder.getContext().setAuthentication(authentication);
        when(userAccountRepository.findById(user.getId())).thenReturn(Optional.of(user));
        EditUserRequest editUserRequest = new EditUserRequest("user1","email2@email.com","pass123");
        when(userAccountRepository.findByEmail(editUserRequest.getEmail())).thenReturn(Optional.empty());

        when(userAccountRepository.save(any(UserAccount.class))).thenReturn(user);
        UserAccount u = userAccountService.editProfile(user.getId(), editUserRequest);
        assertEquals(editUserRequest.getEmail(),u.getEmail());


    }
    @Test
    void editWorkspaceUserUnauthorizedTest()
    {
        Workspace workspace = new Workspace();
        workspace.setId(UUID.randomUUID());
        workspace.setName("workspace1");
        workspace.setcompanyEmail("email@email.com");
        workspace.setCountry("morocco");
        UserAccount user = new UserAccount();
        user.setId(UUID.randomUUID());
        user.setName("user1");
        user.setPassword("pass123");
        user.setEmail("email@email.com");
        user.setWorkspace(workspace);
        EditUserPrivilegedRequest editUserPrivilegedRequest = new EditUserPrivilegedRequest("team2");
        assertThrows(UnauthorizedAccessException.class,()->
        {
            userAccountService.editWorkspaceUser(workspace.getId(),user.getId(), editUserPrivilegedRequest);
        });


    }
    @Test
    void editWorkspaceUserUnverifiedTest()
    {
        Workspace workspace = new Workspace();
        workspace.setId(UUID.randomUUID());
        workspace.setName("workspace1");
        workspace.setcompanyEmail("email@email.com");
        workspace.setCountry("morocco");
        UserAccount user = new UserAccount();
        user.setId(UUID.randomUUID());
        user.setName("user1");
        user.setPassword("pass123");
        user.setEmail("email@email.com");
        UserAccount admin = new UserAccount();
        admin.setId(UUID.randomUUID());
        admin.setName("admin");
        admin.setPassword("pass123");
        admin.setEmail("email1@email.com");
        user.setWorkspace(workspace);
        when(workspaceRepository.findById(workspace.getId())).thenReturn(Optional.of(workspace));
        Authentication authentication = new UsernamePasswordAuthenticationToken("emai@email.com",null,
                List.of(new SimpleGrantedAuthority("ROLE_" + "WORKSPACEADMIN")));
        when(userAccountRepository.findByEmailAndWorkspace(authentication.getName(),workspace)).thenReturn(Optional.of(admin));
        when(userAccountRepository.findByIdAndWorkspace(user.getId(),workspace)).thenReturn(Optional.of(user));
        SecurityContextHolder.getContext().setAuthentication(authentication);
        EditUserPrivilegedRequest editUserPrivilegedRequest = new EditUserPrivilegedRequest("team2");
        assertThrows(VerificationException.class,()->
        {
            userAccountService.editWorkspaceUser(workspace.getId(),user.getId(), editUserPrivilegedRequest);
        });


    }
    @Test
    void editWorkspaceTest()
    {
        Workspace workspace = new Workspace();
        workspace.setId(UUID.randomUUID());
        workspace.setName("workspace1");
        workspace.setcompanyEmail("email@email.com");
        workspace.setCountry("morocco");
        Team team = new Team();
        team.setName("team");
        team.setId(UUID.randomUUID());
        team.setWorkspace(workspace);
        UserAccount user = new UserAccount();
        user.setId(UUID.randomUUID());
        user.setName("user1");
        user.setVerified(true);
        user.setRole(UserRole.EMPLOYEE);
        user.setWorkspace(workspace);
        user.setPassword("pass123");
        user.setEmail("email@email.com");
        UserAccount admin = new UserAccount();
        admin.setId(UUID.randomUUID());
        admin.setName("admin");
        admin.setPassword("pass123");
        admin.setRole(UserRole.WORKSPACEADMIN);
        admin.setEmail("email1@email.com");
        admin.setWorkspace(workspace);
        when(workspaceRepository.findById(workspace.getId())).thenReturn(Optional.of(workspace));
        Authentication authentication = new UsernamePasswordAuthenticationToken("emai@email.com",null,
                List.of(new SimpleGrantedAuthority("ROLE_" + "WORKSPACEADMIN")));
        when(userAccountRepository.findByEmailAndWorkspace(authentication.getName(),workspace)).thenReturn(Optional.of(admin));
        when(userAccountRepository.findByIdAndWorkspace(user.getId(),workspace)).thenReturn(Optional.of(user));
        SecurityContextHolder.getContext().setAuthentication(authentication);
        EditUserPrivilegedRequest editUserPrivilegedRequest = new EditUserPrivilegedRequest("team2");
        when(teamRepository.findByNameAndWorkspace(editUserPrivilegedRequest.getNewTeamName(),workspace)).thenReturn(Optional.of(team));
        when(userAccountRepository.save(any(UserAccount.class))).thenReturn(user);
        UserAccount u  = userAccountService.editWorkspaceUser(workspace.getId(),user.getId(), editUserPrivilegedRequest);
        assertEquals(team.getName(),u.getTeam().getName());

    }
    @Test
    void removeAdmin()
    {

        UserAccount admin = new UserAccount();
        admin.setId(UUID.randomUUID());
        admin.setName("admin");
        admin.setPassword("pass123");
        admin.setRole(UserRole.PLATFORMADMIN);
        admin.setEmail("email@email.com");


        Authentication authentication = new UsernamePasswordAuthenticationToken("email@email.com",null,
                List.of(new SimpleGrantedAuthority("ROLE_" + "PLATFORMADMIN")));
        SecurityContextHolder.getContext().setAuthentication(authentication);
        when(userAccountRepository.findByEmail(authentication.getName())).thenReturn(Optional.of(admin));
        when(userAccountRepository.findById(admin.getId()))
                .thenReturn(Optional.of(admin));
        assertThrows(DeletionRejectedException.class,
                ()->
                {
                    userAccountService.removeUser(admin.getId());
                });

    }
    @Test
    void removeUser()
    {
        Workspace workspace = new Workspace();
        workspace.setId(UUID.randomUUID());
        workspace.setName("workspace1");
        workspace.setcompanyEmail("email@email.com");
        workspace.setCountry("morocco");

        UserAccount user = new UserAccount();
        user.setId(UUID.randomUUID());
        user.setName("user1");
        user.setVerified(true);
        user.setRole(UserRole.EMPLOYEE);
        user.setWorkspace(workspace);
        user.setPassword("pass123");
        user.setEmail("email@email.com");
        UserAccount admin = new UserAccount();
        admin.setId(UUID.randomUUID());
        admin.setName("admin");
        admin.setPassword("pass123");
        admin.setRole(UserRole.PLATFORMADMIN);
        admin.setEmail("email1@email.com");
        admin.setWorkspace(workspace);
        when(userAccountRepository.findByEmail(admin.getEmail())).thenReturn(Optional.of(admin));
        when(userAccountRepository.findById(user.getId())).thenReturn(Optional.of(user));

        Authentication authentication = new UsernamePasswordAuthenticationToken("email1@email.com",null,
                List.of(new SimpleGrantedAuthority("ROLE_" + "PLATFORMADMIN")));
        SecurityContextHolder.getContext().setAuthentication(authentication);
        Boolean removed = userAccountService.removeUser(user.getId());
        assertEquals(true,removed);

    }
    @Test
    void getWorkspaceUsersUnauthorizedTest()
    {
        Workspace workspace = new Workspace();
        workspace.setId(UUID.randomUUID());
        workspace.setName("workspace1");
        workspace.setcompanyEmail("email@email.com");
        workspace.setCountry("morocco");
        assertThrows(LoginException.class,()->
        {
            userAccountService.getWorkspaceUsers(workspace.getId());
        });

    }
    @Test
    void getWorkspaceUsers()
    {
        Workspace workspace = new Workspace();
        workspace.setId(UUID.randomUUID());
        workspace.setName("workspace1");
        workspace.setcompanyEmail("email@email.com");
        workspace.setCountry("morocco");
        UserAccount admin = new UserAccount();
        admin.setId(UUID.randomUUID());
        admin.setName("admin");
        admin.setPassword("pass123");
        admin.setRole(UserRole.WORKSPACEADMIN);
        admin.setEmail("email1@email.com");
        admin.setWorkspace(workspace);
        when(workspaceRepository.findById(workspace.getId())).thenReturn(Optional.of(workspace));
        when(userAccountRepository.findByWorkspace(workspace)).thenReturn(List.of(admin));
        Authentication authentication = new UsernamePasswordAuthenticationToken("email1@email.com",null,
                List.of(new SimpleGrantedAuthority("ROLE_" + "WORKSPACEADMIN")));
        when(userAccountRepository.findByEmailAndWorkspace(authentication.getName(),workspace)).thenReturn(Optional.of(admin));
        SecurityContextHolder.getContext().setAuthentication(authentication);
        List <UserAccount> users  = userAccountService.getWorkspaceUsers(workspace.getId());
        assertFalse(users.isEmpty());

    }
    @Test
    void getTeamUsersUnauthorizedTest()
    {
        Workspace workspace = new Workspace();
        workspace.setId(UUID.randomUUID());
        workspace.setName("workspace1");
        workspace.setcompanyEmail("email@email.com");
        workspace.setCountry("morocco");
        Team team = new Team();
        team.setId(UUID.randomUUID());
        team.setName("team1");
        assertThrows(UnauthorizedAccessException.class,()->
        {
            userAccountService.getTeamUsers(workspace.getId(),team.getId());
        });

    }
    @Test
    void getTeamUsers()
    {
        Workspace workspace = new Workspace();
        workspace.setId(UUID.randomUUID());
        workspace.setName("workspace1");
        workspace.setcompanyEmail("email@email.com");
        workspace.setCountry("morocco");
        Team team = new Team();
        team.setId(UUID.randomUUID());
        team.setName("team1");
        team.setWorkspace(workspace);
        UserAccount admin = new UserAccount();
        admin.setId(UUID.randomUUID());
        admin.setName("admin");
        admin.setPassword("pass123");
        admin.setRole(UserRole.WORKSPACEADMIN);
        admin.setEmail("email1@email.com");
        admin.setWorkspace(workspace);
        when(workspaceRepository.findById(workspace.getId())).thenReturn(Optional.of(workspace));

        Authentication authentication = new UsernamePasswordAuthenticationToken("email1@email.com",null,
                List.of(new SimpleGrantedAuthority("ROLE_" + "WORKSPACEADMIN")));

        SecurityContextHolder.getContext().setAuthentication(authentication);
        when(userAccountRepository.findByEmailAndWorkspace(authentication.getName(),workspace)).thenReturn(Optional.of(admin));
        when(teamRepository.findByIdAndWorkspace(team.getId(),workspace)).thenReturn(Optional.of(team));
        when(userAccountRepository.findByTeam(team)).thenReturn(List.of(admin));

            List <UserAccount> users = userAccountService.getTeamUsers(workspace.getId(),team.getId());
            assertFalse(users.isEmpty());

    }
    @Test
    void getProfileUnauthorized()
    {
        Workspace workspace = new Workspace();
        workspace.setId(UUID.randomUUID());
        workspace.setName("workspace1");
        workspace.setcompanyEmail("email@email.com");
        workspace.setCountry("morocco");
        UserAccount user = new UserAccount();
        user.setId(UUID.randomUUID());
        user.setName("user1");
        user.setVerified(true);
        user.setRole(UserRole.EMPLOYEE);
        user.setWorkspace(workspace);
        user.setPassword("pass123");
        user.setEmail("email@email.com");
        when(workspaceRepository.findById(workspace.getId())).thenReturn(Optional.of(workspace));
        when(userAccountRepository.findById(user.getId())).thenReturn(Optional.of(user));
        assertThrows(UnauthorizedAccessException.class,()->
        {
            userAccountService.getProfile(workspace.getId(),user.getId());
        });
    }
    @Test
    void getProfile()
    {
        Workspace workspace = new Workspace();
        workspace.setId(UUID.randomUUID());
        workspace.setName("workspace1");
        workspace.setcompanyEmail("email@email.com");
        workspace.setCountry("morocco");
        UserAccount user = new UserAccount();
        user.setId(UUID.randomUUID());
        user.setName("user1");
        user.setVerified(true);
        user.setRole(UserRole.EMPLOYEE);
        user.setWorkspace(workspace);
        user.setPassword("pass123");
        user.setEmail("email@email.com");
        when(workspaceRepository.findById(workspace.getId())).thenReturn(Optional.of(workspace));
        when(userAccountRepository.findById(user.getId())).thenReturn(Optional.of(user));

        Authentication authentication = new UsernamePasswordAuthenticationToken("email@email.com",null,
                List.of(new SimpleGrantedAuthority("ROLE_" + "EMPLOYEE")));

        SecurityContextHolder.getContext().setAuthentication(authentication);
        when(userAccountRepository.findByEmailAndWorkspace(authentication.getName(),workspace)).thenReturn(Optional.of(user));
        when(userAccountRepository.findByIdAndWorkspace(user.getId(),workspace)).thenReturn(Optional.of(user));

        UserAccount u = userAccountService.getProfile(workspace.getId(),user.getId());
        assertEquals(user.getName(),u.getName());
    }
}
