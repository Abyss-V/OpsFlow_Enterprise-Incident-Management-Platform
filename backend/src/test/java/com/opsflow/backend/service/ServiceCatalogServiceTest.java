package com.opsflow.backend.service;

import com.opsflow.backend.exception.*;
import com.opsflow.backend.incident.IncidentRepository;
import com.opsflow.backend.team.Team;
import com.opsflow.backend.team.TeamRepository;
import com.opsflow.backend.user.UserAccount;
import com.opsflow.backend.user.UserAccountRepository;
import com.opsflow.backend.user.UserRole;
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

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ServiceCatalogServiceTest {
    @Mock
    ServiceRepository ServiceRepository;
    @Mock
    WorkspaceRepository workspaceRepository;
    @Mock
    UserAccountRepository userAccountRepository;
    @Mock
    IncidentRepository incidentRepository;
    @Mock
    TeamRepository teamRepository;
    @InjectMocks
    ServiceCatalogService serviceCatalogService;
    @AfterEach
    void clearContext()
    {
        SecurityContextHolder.clearContext();
    }
    @Test
    void createServiceTestUnauthorizedAccess()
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
        CreateServiceRequest createServiceRequest = new CreateServiceRequest("service1",team1.getId());
        when(userAccountRepository.findByEmail(admin.getEmail())).thenReturn(Optional.of(admin));
        Authentication authentication = new UsernamePasswordAuthenticationToken("email1@email.com",null,
                List.of(new SimpleGrantedAuthority("ROLE_" + "WORKSPACEADMIN")));

        SecurityContextHolder.getContext().setAuthentication(authentication);
        assertThrows(UnauthorizedAccessException.class,()->
                {
                    serviceCatalogService.createService(workspace.getId(),createServiceRequest);
                }
        );
    }
    @Test
    void createServiceTakenTest()
    {
        Workspace workspace = new Workspace();
        workspace.setId(UUID.randomUUID());
        workspace.setName("workspace1");
        workspace.setCountry("morocco");
        workspace.setCompanyName("BCG X");
        workspace.setcompanyEmail("email@email.com");
        when(workspaceRepository.findById(workspace.getId())).thenReturn(Optional.of(workspace));
        OperationalService service = new OperationalService();
        service.setName("serv1");
        UserAccount admin = new UserAccount();
        admin.setRole(UserRole.WORKSPACEADMIN);
        admin.setVerified(true);
        admin.setWorkspace(workspace);
        admin.setEmail("email1@email.com");
        Team team1 = new Team();
        team1.setId(UUID.randomUUID());
        team1.setWorkspace(workspace);
        team1.setService(service);
        team1.setName("team1");
        CreateServiceRequest createServiceRequest = new CreateServiceRequest("service1",team1.getId());
        when(teamRepository.findByIdAndWorkspace(team1.getId(),workspace)).thenReturn(Optional.of(team1));
        when(userAccountRepository.findByEmail(admin.getEmail())).thenReturn(Optional.of(admin));
        Authentication authentication = new UsernamePasswordAuthenticationToken("email1@email.com",null,
                List.of(new SimpleGrantedAuthority("ROLE_" + "WORKSPACEADMIN")));

        SecurityContextHolder.getContext().setAuthentication(authentication);
        assertThrows( ServiceTakenException.class,()->
                {
                    serviceCatalogService.createService(workspace.getId(),createServiceRequest);
                }
        );
    }
    @Test
    void createServiceDuplicateTest()
    {
        Workspace workspace = new Workspace();
        workspace.setId(UUID.randomUUID());
        workspace.setName("workspace1");
        workspace.setCountry("morocco");
        workspace.setCompanyName("BCG X");
        workspace.setcompanyEmail("email@email.com");
        when(workspaceRepository.findById(workspace.getId())).thenReturn(Optional.of(workspace));
        OperationalService service = new OperationalService();
        service.setId(UUID.randomUUID());
        service.setName("service1");
        UserAccount admin = new UserAccount();
        admin.setRole(UserRole.WORKSPACEADMIN);
        admin.setVerified(true);
        admin.setWorkspace(workspace);
        admin.setEmail("email1@email.com");
        Team team1 = new Team();
        team1.setId(UUID.randomUUID());
        team1.setWorkspace(workspace);
        team1.setName("team1");

        CreateServiceRequest createServiceRequest = new CreateServiceRequest("service1",team1.getId());
        when(ServiceRepository.findByNameAndWorkspace(createServiceRequest.getName(),workspace)).thenReturn(Optional.of(service));
        when(teamRepository.findByIdAndWorkspace(team1.getId(),workspace)).thenReturn(Optional.of(team1));
        when(userAccountRepository.findByEmail(admin.getEmail())).thenReturn(Optional.of(admin));
        Authentication authentication = new UsernamePasswordAuthenticationToken("email1@email.com",null,
                List.of(new SimpleGrantedAuthority("ROLE_" + "WORKSPACEADMIN")));

        SecurityContextHolder.getContext().setAuthentication(authentication);
        assertThrows(DuplicateException.class,()->
                {
                    serviceCatalogService.createService(workspace.getId(),createServiceRequest);
                }
        );
    }
    @Test
    void createService()
    {
        Workspace workspace = new Workspace();
        workspace.setId(UUID.randomUUID());
        workspace.setName("workspace1");
        workspace.setCountry("morocco");
        workspace.setCompanyName("BCG X");
        workspace.setcompanyEmail("email@email.com");
        when(workspaceRepository.findById(workspace.getId())).thenReturn(Optional.of(workspace));
        OperationalService service = new OperationalService();
        service.setId(UUID.randomUUID());
        service.setName("serv1");
        UserAccount admin = new UserAccount();
        admin.setRole(UserRole.WORKSPACEADMIN);
        admin.setVerified(true);
        admin.setWorkspace(workspace);
        admin.setEmail("email1@email.com");
        Team team1 = new Team();
        team1.setId(UUID.randomUUID());
        team1.setWorkspace(workspace);
        team1.setName("team1");

        CreateServiceRequest createServiceRequest = new CreateServiceRequest("service1",team1.getId());
        when(ServiceRepository.findByNameAndWorkspace(createServiceRequest.getName(),workspace)).thenReturn(Optional.empty());
        when(teamRepository.findByIdAndWorkspace(team1.getId(),workspace)).thenReturn(Optional.of(team1));
        when(userAccountRepository.findByEmail(admin.getEmail())).thenReturn(Optional.of(admin));
        Authentication authentication = new UsernamePasswordAuthenticationToken("email1@email.com",null,
                List.of(new SimpleGrantedAuthority("ROLE_" + "WORKSPACEADMIN")));

        SecurityContextHolder.getContext().setAuthentication(authentication);
        when(ServiceRepository.save(any(OperationalService.class))).thenReturn(service);
        OperationalService serv = serviceCatalogService.createService(workspace.getId(),createServiceRequest);
        assertEquals("serv1",service.getName());

    }
    @Test
    void editServiceTestUnauthorizedAccess()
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
        OperationalService service = new OperationalService();
        service.setId(UUID.randomUUID());
        Team team1 = new Team();
        team1.setId(UUID.randomUUID());
        team1.setWorkspace(workspace);
        team1.setName("team1");
        EditServiceRequest editServiceRequest = new EditServiceRequest("serv",null);
        when(userAccountRepository.findByEmail(admin.getEmail())).thenReturn(Optional.of(admin));
        Authentication authentication = new UsernamePasswordAuthenticationToken("email1@email.com",null,
                List.of(new SimpleGrantedAuthority("ROLE_" + "WORKSPACEADMIN")));

        SecurityContextHolder.getContext().setAuthentication(authentication);
        assertThrows(UnauthorizedAccessException.class,()->
                {
                    serviceCatalogService.editService(workspace.getId(),service.getId(),editServiceRequest);
                }
        );
    }
    @Test
    void editServiceTakenTest()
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
        OperationalService service = new OperationalService();
        service.setId(UUID.randomUUID());
        service.setWorkspace(otherWorkspace);
        service.setName("serv1");
        UserAccount admin = new UserAccount();
        admin.setRole(UserRole.WORKSPACEADMIN);
        admin.setVerified(true);
        admin.setWorkspace(workspace);
        admin.setEmail("email1@email.com");
        Team team1 = new Team();
        team1.setId(UUID.randomUUID());
        team1.setWorkspace(workspace);
        team1.setService(service);
        team1.setName("team1");
        EditServiceRequest editServiceRequest = new EditServiceRequest("service1",team1.getId());
        when(userAccountRepository.findByEmail(admin.getEmail())).thenReturn(Optional.of(admin));
        when(ServiceRepository.findByIdAndWorkspaceForUpdate(
                service.getId(), workspace
        )).thenReturn(Optional.of(service));
        Authentication authentication = new UsernamePasswordAuthenticationToken("email1@email.com",null,
                List.of(new SimpleGrantedAuthority("ROLE_" + "WORKSPACEADMIN")));

        SecurityContextHolder.getContext().setAuthentication(authentication);
        assertThrows(ConflictException.class,()->
                {
                    serviceCatalogService.editService(workspace.getId(),service.getId(),editServiceRequest);
                }
        );
    }
    @Test
    void editServiceTeamAlreadyResponsibleTest()
    {

            Workspace workspace = new Workspace();
            workspace.setId(UUID.randomUUID());
            workspace.setName("workspace1");
            workspace.setCountry("morocco");
            workspace.setCompanyName("BCG X");
            workspace.setcompanyEmail("email@email.com");
            when(workspaceRepository.findById(workspace.getId())).thenReturn(Optional.of(workspace));
            OperationalService service = new OperationalService();
            service.setId(UUID.randomUUID());
            service.setName("service1");
            service.setWorkspace(workspace);
            OperationalService service2 = new OperationalService();
            service2.setId(UUID.randomUUID());
            service2.setWorkspace(workspace);
            service2.setName("service2");
            UserAccount admin = new UserAccount();
            admin.setRole(UserRole.WORKSPACEADMIN);
            admin.setVerified(true);
            admin.setWorkspace(workspace);
            admin.setEmail("email1@email.com");
            Team team1 = new Team();
            team1.setId(UUID.randomUUID());
            team1.setWorkspace(workspace);
            team1.setService(service2);
            team1.setName("team1");
            EditServiceRequest editServiceRequest = new EditServiceRequest("servi1",team1.getId());
            when(teamRepository.findByIdAndWorkspace(editServiceRequest.getTeam(),workspace)).thenReturn(Optional.of(team1));
            when(userAccountRepository.findByEmail(admin.getEmail())).thenReturn(Optional.of(admin));
        when(ServiceRepository.findByIdAndWorkspaceForUpdate(
                service.getId(), workspace
        )).thenReturn(Optional.of(service));
        Authentication authentication = new UsernamePasswordAuthenticationToken("email1@email.com",null,
                    List.of(new SimpleGrantedAuthority("ROLE_" + "WORKSPACEADMIN")));

            SecurityContextHolder.getContext().setAuthentication(authentication);
            assertThrows( ServiceTakenException.class,()->
                    {
                        serviceCatalogService.editService(workspace.getId(),service.getId(),editServiceRequest);
                    }
            );
        }
    @Test
    void editServiceTeamDupTest()
    {

        Workspace workspace = new Workspace();
        workspace.setId(UUID.randomUUID());
        workspace.setName("workspace1");
        workspace.setCountry("morocco");
        workspace.setCompanyName("BCG X");
        workspace.setcompanyEmail("email@email.com");
        when(workspaceRepository.findById(workspace.getId())).thenReturn(Optional.of(workspace));
        OperationalService service = new OperationalService();
        service.setId(UUID.randomUUID());
        service.setName("service1");
        service.setWorkspace(workspace);
        OperationalService service2 = new OperationalService();
        service2.setId(UUID.randomUUID());
        service2.setWorkspace(workspace);
        service2.setName("service2");
        UserAccount admin = new UserAccount();
        admin.setRole(UserRole.WORKSPACEADMIN);
        admin.setVerified(true);
        admin.setWorkspace(workspace);
        admin.setEmail("email1@email.com");
        Team team1 = new Team();
        team1.setId(UUID.randomUUID());
        team1.setWorkspace(workspace);

        team1.setName("team1");
        EditServiceRequest editServiceRequest = new EditServiceRequest("service2",team1.getId());
        when(teamRepository.findByIdAndWorkspace(editServiceRequest.getTeam(),workspace)).thenReturn(Optional.of(team1));
        when(userAccountRepository.findByEmail(admin.getEmail())).thenReturn(Optional.of(admin));
        when(ServiceRepository.findByIdAndWorkspaceForUpdate(
                service.getId(), workspace
        )).thenReturn(Optional.of(service));
        when(ServiceRepository.findByNameAndWorkspace(service2.getName(),workspace)).thenReturn(Optional.of(service2));
        Authentication authentication = new UsernamePasswordAuthenticationToken("email1@email.com",null,
                List.of(new SimpleGrantedAuthority("ROLE_" + "WORKSPACEADMIN")));

        SecurityContextHolder.getContext().setAuthentication(authentication);
        assertThrows( DuplicateException.class,()->
                {
                    serviceCatalogService.editService(workspace.getId(),service.getId(),editServiceRequest);
                }
        );
    }
    @Test
    void editService()
    {

        Workspace workspace = new Workspace();
        workspace.setId(UUID.randomUUID());
        workspace.setName("workspace1");
        workspace.setCountry("morocco");
        workspace.setCompanyName("BCG X");
        workspace.setcompanyEmail("email@email.com");
        when(workspaceRepository.findById(workspace.getId())).thenReturn(Optional.of(workspace));
        OperationalService service = new OperationalService();
        service.setId(UUID.randomUUID());
        service.setName("service1");
        service.setWorkspace(workspace);
        OperationalService service2 = new OperationalService();
        service2.setId(UUID.randomUUID());
        service2.setWorkspace(workspace);
        service2.setName("service2");
        UserAccount admin = new UserAccount();
        admin.setRole(UserRole.WORKSPACEADMIN);
        admin.setVerified(true);
        admin.setWorkspace(workspace);
        admin.setEmail("email1@email.com");
        Team team1 = new Team();
        team1.setId(UUID.randomUUID());
        team1.setWorkspace(workspace);

        team1.setName("team1");
        EditServiceRequest editServiceRequest = new EditServiceRequest("service2",team1.getId());
        when(teamRepository.findByIdAndWorkspace(editServiceRequest.getTeam(),workspace)).thenReturn(Optional.of(team1));
        when(userAccountRepository.findByEmail(admin.getEmail())).thenReturn(Optional.of(admin));
        when(ServiceRepository.findByIdAndWorkspaceForUpdate(
                service.getId(), workspace
        )).thenReturn(Optional.of(service));
        when(ServiceRepository.findByNameAndWorkspace(service2.getName(),workspace)).thenReturn(Optional.empty());
        Authentication authentication = new UsernamePasswordAuthenticationToken("email1@email.com",null,
                List.of(new SimpleGrantedAuthority("ROLE_" + "WORKSPACEADMIN")));

        SecurityContextHolder.getContext().setAuthentication(authentication);

        when(ServiceRepository.save(any(OperationalService.class))).thenReturn(service);
        serviceCatalogService.editService(workspace.getId(),service.getId(),editServiceRequest);
        assertEquals(service.getName(),service2.getName());

    }
    @Test
    void removeService()
    {

        Workspace workspace = new Workspace();
        workspace.setId(UUID.randomUUID());
        workspace.setName("workspace1");
        workspace.setCountry("morocco");
        workspace.setCompanyName("BCG X");
        workspace.setcompanyEmail("email@email.com");
        when(workspaceRepository.findById(workspace.getId())).thenReturn(Optional.of(workspace));
        OperationalService service = new OperationalService();
        service.setId(UUID.randomUUID());
        service.setName("service1");
        service.setWorkspace(workspace);

        UserAccount admin = new UserAccount();
        admin.setRole(UserRole.WORKSPACEADMIN);
        admin.setVerified(true);
        admin.setWorkspace(workspace);
        admin.setEmail("email1@email.com");
        Team team1 = new Team();
        team1.setId(UUID.randomUUID());
        team1.setWorkspace(workspace);

        team1.setName("team1");
        when(incidentRepository.existsByService(service)).thenReturn(false);
        when(userAccountRepository.findByEmail(admin.getEmail())).thenReturn(Optional.of(admin));
        when(ServiceRepository.findByIdAndWorkspace(service.getId(),workspace)).thenReturn(Optional.of(service));
        Authentication authentication = new UsernamePasswordAuthenticationToken("email1@email.com",null,
                List.of(new SimpleGrantedAuthority("ROLE_" + "WORKSPACEADMIN")));

        SecurityContextHolder.getContext().setAuthentication(authentication);


        Boolean removed = serviceCatalogService.removeService(workspace.getId(),service.getId());
        assertEquals(true,removed);

    }

    @Test
    void removeBoundedService()
    {

        Workspace workspace = new Workspace();
        workspace.setId(UUID.randomUUID());
        workspace.setName("workspace1");
        workspace.setCountry("morocco");
        workspace.setCompanyName("BCG X");
        workspace.setcompanyEmail("email@email.com");
        when(workspaceRepository.findById(workspace.getId())).thenReturn(Optional.of(workspace));
        OperationalService service = new OperationalService();
        service.setId(UUID.randomUUID());
        service.setName("service1");
        service.setWorkspace(workspace);

        UserAccount admin = new UserAccount();
        admin.setRole(UserRole.WORKSPACEADMIN);
        admin.setVerified(true);
        admin.setWorkspace(workspace);
        admin.setEmail("email1@email.com");
        Team team1 = new Team();
        team1.setId(UUID.randomUUID());
        team1.setWorkspace(workspace);

        team1.setName("team1");
        when(incidentRepository.existsByService(service)).thenReturn(true);
        when(userAccountRepository.findByEmail(admin.getEmail())).thenReturn(Optional.of(admin));
        when(ServiceRepository.findByIdAndWorkspace(service.getId(),workspace)).thenReturn(Optional.of(service));
        Authentication authentication = new UsernamePasswordAuthenticationToken("email1@email.com",null,
                List.of(new SimpleGrantedAuthority("ROLE_" + "WORKSPACEADMIN")));

        SecurityContextHolder.getContext().setAuthentication(authentication);
        assertThrows( DeletionRejectedException.class,()->
        {

            serviceCatalogService.removeService(workspace.getId(), service.getId());

        });
    }
    @Test
    void removeServiceUnauthorized()
    {

        Workspace workspace = new Workspace();
        workspace.setId(UUID.randomUUID());
        workspace.setName("workspace1");
        workspace.setCountry("morocco");
        workspace.setCompanyName("BCG X");
        workspace.setcompanyEmail("email@email.com");
        when(workspaceRepository.findById(workspace.getId())).thenReturn(Optional.of(workspace));
        OperationalService service = new OperationalService();
        service.setId(UUID.randomUUID());
        service.setName("service1");
        service.setWorkspace(workspace);
        Workspace workspace2 = new Workspace();
        workspace2.setId(UUID.randomUUID());
        workspace2.setName("workspace2");
        workspace2.setCountry("morocco");
        workspace2.setCompanyName("capegemini");
        workspace2.setcompanyEmail("email1@email.com");
        UserAccount admin = new UserAccount();
        admin.setRole(UserRole.WORKSPACEADMIN);
        admin.setVerified(true);
        admin.setWorkspace(workspace2);
        admin.setEmail("email1@email.com");
        when(userAccountRepository.findByEmail(admin.getEmail())).thenReturn(Optional.of(admin));
        Authentication authentication = new UsernamePasswordAuthenticationToken("email1@email.com",null,
                List.of(new SimpleGrantedAuthority("ROLE_" + "WORKSPACEADMIN")));

        SecurityContextHolder.getContext().setAuthentication(authentication);
        assertThrows(UnauthorizedAccessException.class,()->
        {

            serviceCatalogService.removeService(workspace.getId(), service.getId());

        });
    }

    @Test
    void getServices()
    {
        OperationalService service = new OperationalService();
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
        when(userAccountRepository.findByEmailAndWorkspace(authentication.getName(),workspace)).thenReturn(Optional.of(admin));
        when(workspaceRepository.findById(workspace.getId())).thenReturn(Optional.of(workspace));
        when(ServiceRepository.findByWorkspace(workspace)).thenReturn(Optional.of(List.of(service)));
        List <OperationalService> services = serviceCatalogService.getServices(workspace.getId());
        assertFalse(services.isEmpty());
    }
    @Test
    void getService()
    {

        Workspace workspace = new Workspace();
        workspace.setId(UUID.randomUUID());
        workspace.setName("workspace1");
        workspace.setCountry("morocco");
        workspace.setCompanyName("BCG X");
        workspace.setcompanyEmail("email@email.com");
        Team team = new Team();
        team.setId(UUID.randomUUID());
        team.setName("team1");
        OperationalService service = new OperationalService();
        service.setId(UUID.randomUUID());
        service.setName("serv1");
        service.setResponsibleTeam(team);
        UserAccount admin = new UserAccount();
        admin.setRole(UserRole.WORKSPACEADMIN);
        admin.setVerified(true);
        admin.setWorkspace(workspace);
        admin.setEmail("email1@email.com");
        Authentication authentication = new UsernamePasswordAuthenticationToken("email1@email.com",null,
                List.of(new SimpleGrantedAuthority("ROLE_" + "WORKSPACEADMIN")));

        SecurityContextHolder.getContext().setAuthentication(authentication);
        when(userAccountRepository.findByEmailAndWorkspace(authentication.getName(),workspace)).thenReturn(Optional.of(admin));
        when(workspaceRepository.findById(workspace.getId())).thenReturn(Optional.of(workspace));
        when(ServiceRepository.findByIdAndWorkspace(service.getId(),workspace)).thenReturn(Optional.of(service));
        OperationalService s = serviceCatalogService.getService(workspace.getId(),service.getId());
        assertEquals(service.getId(),s.getId());
    }
}
