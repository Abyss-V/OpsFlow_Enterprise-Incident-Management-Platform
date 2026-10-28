package com.opsflow.backend.workspace;


import com.opsflow.backend.exception.NotFoundException;
import com.opsflow.backend.incident.IncidentRepository;
import com.opsflow.backend.user.UserAccount;
import com.opsflow.backend.user.UserAccountRepository;
import com.opsflow.backend.user.UserRole;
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


import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class WorkspaceServiceTest {
    @Mock
    IncidentRepository incidentRepository;
    @Mock
    WorkspaceRepository workspaceRepository;
    @Mock
    UserAccountRepository userAccountRepository;
    @InjectMocks
    WorkspacesService workspacesService;
    @AfterEach
    void clearContext()
    {
        SecurityContextHolder.clearContext();
    }
    @Test
    void joinWorkspace_rejectsUserAlreadyInWorkspace() throws Exception
    {
        Workspace workspace = new Workspace();
        workspace.setName("workspace1");
        workspace.setcompanyEmail("email@email.com");
        workspace.setCountry("morocco");
        workspace.setCompanyName("capgemini");
        UserAccount user = new UserAccount();
        user.setEmail("email@email.com");
        user.setWorkspace(workspace);
        when(userAccountRepository.findByEmail(user.getEmail())).thenReturn(Optional.of(user));
        Authentication authentication = new UsernamePasswordAuthenticationToken("email1@email.com",null,
                List.of(new SimpleGrantedAuthority("ROLE_" + "WORKSPACEADMIN")));
        SecurityContextHolder.getContext().setAuthentication(authentication);
        assertThrows(RuntimeException.class,()->
        workspacesService.joinWorkspace(UUID.randomUUID(),"email@email.com"));
        SecurityContextHolder.clearContext();
        verify(userAccountRepository,never()).save(any());
    }
    @Test
    void joinWorkspace_rejectsUnknownWorkspace()
    {

        UserAccount user = new UserAccount();
        user.setRole(UserRole.VISITOR);
        user.setVerified(true);
        user.setEmail("email@email.com");
        user.setWorkspace(null);
        UUID workspaceId = UUID.randomUUID();
        Authentication authentication = new UsernamePasswordAuthenticationToken("email1@email.com",null,
                List.of(new SimpleGrantedAuthority("ROLE_" + "WORKSPACEADMIN")));
        SecurityContextHolder.getContext().setAuthentication(authentication);

        when(userAccountRepository.findByEmail("email@email.com"))
                .thenReturn(Optional.of(user));
        when(workspaceRepository.findById(workspaceId)).thenReturn(Optional.empty());
        assertThrows(NotFoundException.class,
                ()->
                        workspacesService.joinWorkspace(workspaceId,"email@email.com"));
        SecurityContextHolder.clearContext();
        verify(userAccountRepository,never()).save(any());
    }
    @Test
    void verifyWorkspace_rejectsAdminFromDifferentWorkspace() throws Exception
    {
        Workspace workspaceA = new Workspace();
        workspaceA.setName("workspace1");
        workspaceA.setcompanyEmail("email@email.com");
        workspaceA.setCountry("morocco");
        workspaceA.setCompanyName("capgemini");
        Workspace workspaceB = new Workspace();
        workspaceB.setName("workspace2");
        workspaceB.setcompanyEmail("email1@email.com");
        workspaceB.setCountry("morocco");
        workspaceB.setCompanyName("capgemini");
        workspaceA.setId(UUID.randomUUID());
        workspaceB.setId(UUID.randomUUID());
        UserAccount user = new UserAccount();
        user.setEmail("email@email.com");
        user.setRole(UserRole.WORKSPACEADMIN);
        user.setWorkspace(workspaceA);
        when(userAccountRepository.findByEmail(user.getEmail())).thenReturn(Optional.of(user));
        when(workspaceRepository.findById(workspaceB.getId())).thenReturn(Optional.of(workspaceB));
        Authentication authentication = new UsernamePasswordAuthenticationToken("email@email.com",null);
        SecurityContextHolder.getContext().setAuthentication(authentication);
        assertThrows(RuntimeException.class,()->
                workspacesService.verifyWorkspace(workspaceB.getId(),UUID.randomUUID()));
        SecurityContextHolder.clearContext();
        verify(userAccountRepository,never()).save(any());
    }
    @Test
    void verifyWorkspace_rejectsInvalidUserState() throws Exception
    {
        Workspace workspace = new Workspace();
        workspace.setName("workspace1");
        workspace.setcompanyEmail("email@email.com");
        workspace.setCountry("morocco");
        workspace.setCompanyName("capgemini");
        UserAccount adminA = new UserAccount();
        adminA.setRole(UserRole.EMPLOYEE);
        adminA.setVerified(true);
        adminA.setWorkspace(workspace);
        adminA.setEmail("email@email.com");
        adminA.setWorkspace(workspace);
        UserAccount adminB = new UserAccount();
        adminB.setRole(UserRole.WORKSPACEADMIN);
        adminB.setVerified(true);
        adminB.setWorkspace(workspace);
        adminB.setEmail("email1@email.com");
        adminB.setWorkspace(workspace);
        Authentication authentication = new UsernamePasswordAuthenticationToken("email1@email.com",null,
                List.of(new SimpleGrantedAuthority("ROLE_" + "WORKSPACEADMIN")));
        SecurityContextHolder.getContext().setAuthentication(authentication);
        when(workspaceRepository.findById(workspace.getId())).thenReturn(Optional.of(workspace));
        when(userAccountRepository.findByIdAndWorkspace(adminA.getId(),workspace)).thenReturn(Optional.of(adminA));
        when(userAccountRepository.findByEmail("email1@email.com"))
                .thenReturn(Optional.of(adminB));



        assertThrows(RuntimeException.class,
                ()->
        workspacesService.verifyWorkspace(workspace.getId(),adminA.getId()));
        SecurityContextHolder.clearContext();
        verify(userAccountRepository,never()).save(any());
    }
    @Test
    void kickFromWorkspace_resetsAllMembershipState() throws Exception
    {
        Workspace workspace = new Workspace();
        workspace.setName("workspace1");
        workspace.setcompanyEmail("email@email.com");
        workspace.setCountry("morocco");
        workspace.setCompanyName("capgemini");
        UserAccount user = new UserAccount();
        user.setRole(UserRole.EMPLOYEE);
        user.setVerified(true);
        user.setEmail("email@email.com");
        user.setWorkspace(workspace);
        Authentication authentication = new UsernamePasswordAuthenticationToken("email@email.com",null,
                List.of(new SimpleGrantedAuthority("ROLE_" + "WORKSPACEADMIN")));
        SecurityContextHolder.getContext().setAuthentication(authentication);
        when(workspaceRepository.findById(workspace.getId())).thenReturn(Optional.of(workspace));
        when(userAccountRepository.findByIdAndWorkspace(user.getId(),workspace)).thenReturn(Optional.of(user));
        when(userAccountRepository.findByEmail("email@email.com"))
                .thenReturn(Optional.of(user));
        workspacesService.kickFromWorkspace(workspace.getId(),user.getId());
        assertEquals(UserRole.VISITOR, user.getRole());
        assertEquals(false, user.getVerified());
        assertEquals(null, user.getWorkspace());
        assertEquals(null, user.getTeam());
        SecurityContextHolder.clearContext();
    }
    @Test
    void kickFromWorkspace_rejectsWorkspaceAdmin() throws Exception
    {
        Workspace workspace = new Workspace();
        workspace.setName("workspace1");
        workspace.setcompanyEmail("email@email.com");
        workspace.setCountry("morocco");
        workspace.setCompanyName("capgemini");
        UserAccount user = new UserAccount();
        user.setRole(UserRole.WORKSPACEADMIN);
        user.setVerified(true);
        user.setEmail("email@email.com");
        user.setWorkspace(workspace);
        Authentication authentication = new UsernamePasswordAuthenticationToken("email@email.com",null,
                List.of(new SimpleGrantedAuthority("ROLE_" + "WORKSPACEADMIN")));
        SecurityContextHolder.getContext().setAuthentication(authentication);
        when(workspaceRepository.findById(workspace.getId())).thenReturn(Optional.of(workspace));
        when(userAccountRepository.findByIdAndWorkspace(user.getId(),workspace)).thenReturn(Optional.of(user));
        when(userAccountRepository.findByEmail("email@email.com"))
                .thenReturn(Optional.of(user));
        assertThrows(RuntimeException.class,
                ()->
        workspacesService.kickFromWorkspace(workspace.getId(),user.getId()));
        SecurityContextHolder.clearContext();
        verify(userAccountRepository,never()).save(any());

    }
}
