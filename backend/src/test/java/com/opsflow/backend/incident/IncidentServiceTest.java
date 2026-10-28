package com.opsflow.backend.incident;

import com.opsflow.backend.exception.ConflictException;
import com.opsflow.backend.exception.IncidentException;
import com.opsflow.backend.exception.NotFoundException;
import com.opsflow.backend.exception.UnauthorizedAccessException;
import com.opsflow.backend.service.OperationalService;
import com.opsflow.backend.service.ServiceRepository;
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
public class IncidentServiceTest {
    @Mock
    IncidentRepository incidentRepository;
    @Mock
    UserAccountRepository userAccountRepository;
    @Mock
    WorkspaceRepository workspaceRepository;
    @Mock
    ServiceRepository ServiceRepository;
    @Mock
    TeamRepository teamRepository;

    @InjectMocks
    IncidentService incidentService;
    @AfterEach
    void clearContext()
    {
        SecurityContextHolder.clearContext();
    }
    @Test
    void createIncidentWrongWorkspaceTest()
    {
        Workspace otherWorkspace = new Workspace();
        otherWorkspace.setId(UUID.randomUUID());
        otherWorkspace.setName("otherWorkspace1");
        otherWorkspace.setCountry("morocco");
        otherWorkspace.setCompanyName("capegemini");
        otherWorkspace.setcompanyEmail("email3@email.com");
        Workspace workspace = new Workspace();
        workspace.setId(UUID.randomUUID());
        workspace.setName("workspace1");
        workspace.setCountry("morocco");
        workspace.setCompanyName("BCG X");
        workspace.setcompanyEmail("email@email.com");
        UserAccount user = new UserAccount();
        user.setRole(UserRole.EMPLOYEE);
        user.setVerified(true);
        user.setWorkspace(workspace);
        user.setEmail("email1@email.com");
        OperationalService service = new OperationalService();
        service.setId(UUID.randomUUID());
        service.setName("service1");
        service.setWorkspace(otherWorkspace);
        Incident incident = new Incident();
        incident.setTitle("title");
        incident.setDescription("description");
        incident.setStatus(Status.OPEN);
        incident.setService(service);
        incident.setSeverity(Severity.LOW);
        incident.setPriority(Priority.valueOf(Severity.LOW.name()));
        incident.setAssignedTeam(service.getResponsibleTeam());
        incident.setWorkspace(service.getWorkspace());
        CreateIncidentRequest createIncidentRequest = new CreateIncidentRequest();
        createIncidentRequest.setTitle("title");
        createIncidentRequest.setDescription("description");
        createIncidentRequest.setService(service.getId());
        createIncidentRequest.setSeverity(Severity.LOW);

        when(workspaceRepository.findById(workspace.getId())).thenReturn(Optional.of(workspace));

        Authentication authentication = new UsernamePasswordAuthenticationToken("email1@email.com",null,
                List.of(new SimpleGrantedAuthority("ROLE_" + "EMPLOYEE")));

        SecurityContextHolder.getContext().setAuthentication(authentication);
        when(userAccountRepository.findByEmailAndWorkspace(authentication.getName(),workspace)).thenReturn(Optional.of(user));
        when(ServiceRepository.findByIdAndWorkspaceForUpdate(
                service.getId(), workspace
        )).thenReturn(Optional.empty());
        assertThrows(NotFoundException.class,()->
                {
                  incidentService.createIncident(workspace.getId(),createIncidentRequest);
                }
                );
    }

    @Test
    void createIncident()
    {

        Workspace workspace = new Workspace();
        workspace.setId(UUID.randomUUID());
        workspace.setName("workspace1");
        workspace.setCountry("morocco");
        workspace.setCompanyName("BCG X");
        workspace.setcompanyEmail("email@email.com");
        UserAccount user = new UserAccount();
        user.setRole(UserRole.EMPLOYEE);
        user.setVerified(true);
        user.setWorkspace(workspace);
        user.setEmail("email1@email.com");
        OperationalService service = new OperationalService();
        service.setId(UUID.randomUUID());
        service.setName("service1");
        service.setWorkspace(workspace);
        Incident incident = new Incident();
        incident.setTitle("title");
        incident.setDescription("description");
        incident.setStatus(Status.OPEN);
        incident.setService(service);
        incident.setSeverity(Severity.LOW);
        incident.setPriority(Priority.valueOf(Severity.LOW.name()));
        incident.setAssignedTeam(service.getResponsibleTeam());
        incident.setWorkspace(service.getWorkspace());
        CreateIncidentRequest createIncidentRequest = new CreateIncidentRequest();
        createIncidentRequest.setTitle("title");
        createIncidentRequest.setDescription("description");
        createIncidentRequest.setService(service.getId());
        createIncidentRequest.setSeverity(Severity.LOW);

        when(workspaceRepository.findById(workspace.getId())).thenReturn(Optional.of(workspace));

        Authentication authentication = new UsernamePasswordAuthenticationToken("email1@email.com",null,
                List.of(new SimpleGrantedAuthority("ROLE_" + "EMPLOYEE")));

        SecurityContextHolder.getContext().setAuthentication(authentication);
        when(userAccountRepository.findByEmailAndWorkspace(authentication.getName(),workspace)).thenReturn(Optional.of(user));
        when(ServiceRepository.findByIdAndWorkspaceForUpdate(
                service.getId(), workspace
        )).thenReturn(Optional.of(service));
        when(incidentRepository.save(any(Incident.class))).thenReturn(incident);

        Incident inc = incidentService.createIncident(workspace.getId(),createIncidentRequest);
        assertEquals(incident.getTitle(),inc.getTitle());
    }
    @Test
    void editIncident()
    {

        Workspace workspace = new Workspace();
        workspace.setId(UUID.randomUUID());
        workspace.setName("workspace1");
        workspace.setCountry("morocco");
        workspace.setCompanyName("BCG X");
        workspace.setcompanyEmail("email@email.com");
        UserAccount user = new UserAccount();
        user.setRole(UserRole.EMPLOYEE);
        user.setVerified(true);
        user.setWorkspace(workspace);
        user.setEmail("email1@email.com");
        OperationalService service = new OperationalService();
        service.setId(UUID.randomUUID());
        service.setName("service1");
        service.setWorkspace(workspace);
        Incident incident = new Incident();
        incident.setTitle("title");
        incident.setDescription("description");
        incident.setStatus(Status.OPEN);
        incident.setService(service);
        incident.setSeverity(Severity.LOW);
        incident.setPriority(Priority.valueOf(Severity.LOW.name()));
        incident.setAssignedTeam(service.getResponsibleTeam());
        incident.setWorkspace(service.getWorkspace());
        EditIncidentRequest editIncidentRequest = new EditIncidentRequest();
        editIncidentRequest.setTitle("title2");
        editIncidentRequest.setDescription("description");
        editIncidentRequest.setSeverity(Severity.LOW);

        when(workspaceRepository.findById(workspace.getId())).thenReturn(Optional.of(workspace));

        Authentication authentication = new UsernamePasswordAuthenticationToken("email1@email.com",null,
                List.of(new SimpleGrantedAuthority("ROLE_" + "EMPLOYEE")));

        SecurityContextHolder.getContext().setAuthentication(authentication);
        when(userAccountRepository.findByEmailAndWorkspace(authentication.getName(),workspace)).thenReturn(Optional.of(user));

        when(incidentRepository.findByIdAndWorkspace(incident.getId(),workspace)).thenReturn(Optional.of(incident));
        when(incidentRepository.save(any(Incident.class))).thenReturn(incident);

        Incident inc = incidentService.editIncident(workspace.getId(),incident.getId(),editIncidentRequest);
        assertEquals("title2",inc.getTitle());
    }
    @Test
    void addOwnershipUnauthorizedAccess()
    {
        Workspace workspace = new Workspace();
        workspace.setId(UUID.randomUUID());
        workspace.setName("workspace1");
        workspace.setCountry("morocco");
        workspace.setCompanyName("BCG X");
        workspace.setcompanyEmail("email@email.com");
        UserAccount user = new UserAccount();
        user.setId(UUID.randomUUID());
        user.setRole(UserRole.EMPLOYEE);
        user.setVerified(true);
        user.setWorkspace(workspace);
        user.setEmail("email1@email.com");
        OperationalService service = new OperationalService();
        service.setId(UUID.randomUUID());
        service.setName("service1");
        service.setWorkspace(workspace);
        Incident incident = new Incident();
        incident.setTitle("title");
        incident.setDescription("description");
        incident.setStatus(Status.OPEN);
        incident.setService(service);
        incident.setSeverity(Severity.LOW);
        incident.setPriority(Priority.valueOf(Severity.LOW.name()));
        incident.setAssignedTeam(service.getResponsibleTeam());
        incident.setWorkspace(service.getWorkspace());
        UserAccount reporter = new UserAccount();
        reporter.setId(UUID.randomUUID());
        reporter.setWorkspace(workspace);
        reporter.setRole(UserRole.EMPLOYEE);

        incident.setReporter(reporter);
        when(workspaceRepository.findById(workspace.getId())).thenReturn(Optional.of(workspace));
        when(incidentRepository.findByIdAndWorkspace(incident.getId(),workspace)).thenReturn(Optional.of(incident));
        Authentication authentication = new UsernamePasswordAuthenticationToken("email1@email.com",null,
                List.of(new SimpleGrantedAuthority("ROLE_" + "EMPLOYEE")));

        SecurityContextHolder.getContext().setAuthentication(authentication);
        when(userAccountRepository.findByEmailAndWorkspace(authentication.getName(),workspace)).thenReturn(Optional.of(user));
        assertThrows(UnauthorizedAccessException.class,()->
        {
            incidentService.addOwnership(workspace.getId(),incident.getId());
        });
    }
    @Test
    void addOwnershipAgentNotInTeam()
    {
        Workspace workspace = new Workspace();
        workspace.setId(UUID.randomUUID());
        workspace.setName("workspace1");
        workspace.setCountry("morocco");
        workspace.setCompanyName("BCG X");
        workspace.setcompanyEmail("email@email.com");
        UserAccount user = new UserAccount();
        user.setId(UUID.randomUUID());
        user.setRole(UserRole.AGENT);
        user.setVerified(true);
        user.setWorkspace(workspace);
        user.setEmail("email1@email.com");
        OperationalService service = new OperationalService();
        service.setId(UUID.randomUUID());
        service.setName("service1");
        service.setWorkspace(workspace);
        Incident incident = new Incident();
        incident.setTitle("title");
        incident.setDescription("description");
        incident.setStatus(Status.OPEN);
        incident.setService(service);
        incident.setSeverity(Severity.LOW);
        incident.setPriority(Priority.valueOf(Severity.LOW.name()));
        incident.setAssignedTeam(service.getResponsibleTeam());
        incident.setWorkspace(service.getWorkspace());
        UserAccount reporter = new UserAccount();
        reporter.setId(UUID.randomUUID());
        reporter.setWorkspace(workspace);
        reporter.setRole(UserRole.EMPLOYEE);

        incident.setReporter(reporter);
        when(workspaceRepository.findById(workspace.getId())).thenReturn(Optional.of(workspace));
        when(incidentRepository.findByIdAndWorkspace(incident.getId(),workspace)).thenReturn(Optional.of(incident));
        Authentication authentication = new UsernamePasswordAuthenticationToken("email1@email.com",null,
                List.of(new SimpleGrantedAuthority("ROLE_" + "AGENT")));

        SecurityContextHolder.getContext().setAuthentication(authentication);
        when(userAccountRepository.findByEmailAndWorkspace(authentication.getName(),workspace)).thenReturn(Optional.of(user));
        assertThrows(ConflictException.class,()->
        {
            incidentService.addOwnership(workspace.getId(),incident.getId());
        });
    }
    @Test
    void addOwnershipAgentNotAssignedInTeam()
    {
        Team team1 = new Team();
        team1.setId(UUID.randomUUID());
        Team team2 = new Team();
        team2.setId(UUID.randomUUID());
        Workspace workspace = new Workspace();
        workspace.setId(UUID.randomUUID());
        workspace.setName("workspace1");
        workspace.setCountry("morocco");
        workspace.setCompanyName("BCG X");
        workspace.setcompanyEmail("email@email.com");
        UserAccount user = new UserAccount();
        user.setId(UUID.randomUUID());
        user.setRole(UserRole.AGENT);
        user.setVerified(true);
        user.setTeam(team1);
        user.setWorkspace(workspace);
        user.setEmail("email1@email.com");
        OperationalService service = new OperationalService();

        service.setId(UUID.randomUUID());
        service.setName("service1");
        service.setResponsibleTeam(team2);
        service.setWorkspace(workspace);

        Incident incident = new Incident();
        incident.setTitle("title");
        incident.setDescription("description");
        incident.setStatus(Status.OPEN);
        incident.setService(service);
        incident.setSeverity(Severity.LOW);
        incident.setAssignedTeam(team2);
        incident.setPriority(Priority.valueOf(Severity.LOW.name()));
        incident.setAssignedTeam(service.getResponsibleTeam());
        incident.setWorkspace(service.getWorkspace());
        incident.setId(UUID.randomUUID());
        UserAccount reporter = new UserAccount();
        reporter.setId(UUID.randomUUID());
        reporter.setWorkspace(workspace);
        reporter.setRole(UserRole.EMPLOYEE);

        incident.setReporter(reporter);
        when(workspaceRepository.findById(workspace.getId())).thenReturn(Optional.of(workspace));
        when(incidentRepository.findByIdAndWorkspace(incident.getId(),workspace)).thenReturn(Optional.of(incident));
        Authentication authentication = new UsernamePasswordAuthenticationToken("email1@email.com",null,
                List.of(new SimpleGrantedAuthority("ROLE_" + "AGENT")));

        SecurityContextHolder.getContext().setAuthentication(authentication);
        when(userAccountRepository.findByEmailAndWorkspace(authentication.getName(),workspace)).thenReturn(Optional.of(user));



        when(incidentRepository.claimIncident(
                incident.getId(), workspace, team1, user,
                Status.OPEN, Status.IN_PROGRESS
        )).thenReturn(0);
        when(incidentRepository.existsByIdAndWorkspace(
                incident.getId(), workspace
        )).thenReturn(true);
        assertThrows(ConflictException.class,()->
        {
            incidentService.addOwnership(workspace.getId(),incident.getId());
        });
    }
    @Test
    void addOwnershipAgentNotInSameWorkspace()
    {
        Team team1 = new Team();
        team1.setId(UUID.randomUUID());

        Workspace workspace = new Workspace();
        workspace.setId(UUID.randomUUID());
        workspace.setName("workspace1");
        workspace.setCountry("morocco");
        workspace.setCompanyName("BCG X");
        workspace.setcompanyEmail("email@email.com");
        Workspace otherWorkspace = new Workspace();
        otherWorkspace.setId(UUID.randomUUID());
        otherWorkspace.setName("otherWorkspace1");
        otherWorkspace.setCountry("morocco");
        otherWorkspace.setCompanyName("BCG X");
        otherWorkspace.setcompanyEmail("email@email.com");
        UserAccount user = new UserAccount();
        user.setId(UUID.randomUUID());
        user.setRole(UserRole.AGENT);
        user.setVerified(true);
        user.setTeam(team1);
        user.setWorkspace(otherWorkspace);
        user.setEmail("email1@email.com");
        OperationalService service = new OperationalService();

        service.setId(UUID.randomUUID());
        service.setName("service1");
        service.setResponsibleTeam(team1);
        service.setWorkspace(workspace);

        Incident incident = new Incident();
        incident.setTitle("title");
        incident.setDescription("description");
        incident.setStatus(Status.OPEN);
        incident.setService(service);
        incident.setSeverity(Severity.LOW);
        incident.setAssignedTeam(team1);
        incident.setPriority(Priority.valueOf(Severity.LOW.name()));
        incident.setAssignedTeam(service.getResponsibleTeam());
        incident.setWorkspace(service.getWorkspace());
        UserAccount reporter = new UserAccount();
        reporter.setId(UUID.randomUUID());
        reporter.setWorkspace(workspace);
        reporter.setRole(UserRole.EMPLOYEE);

        incident.setReporter(reporter);
        when(workspaceRepository.findById(workspace.getId())).thenReturn(Optional.of(workspace));
        when(incidentRepository.findByIdAndWorkspace(incident.getId(),workspace)).thenReturn(Optional.of(incident));
        Authentication authentication = new UsernamePasswordAuthenticationToken("email1@email.com",null,
                List.of(new SimpleGrantedAuthority("ROLE_" + "AGENT")));

        SecurityContextHolder.getContext().setAuthentication(authentication);
        when(userAccountRepository.findByEmailAndWorkspace(
                authentication.getName(), workspace
        )).thenReturn(Optional.empty());

        assertThrows(UnauthorizedAccessException.class, () ->
                incidentService.addOwnership(workspace.getId(), incident.getId()));
    }
    @Test
    void addOwnershipIncidentFinished()
    {
        Team team1 = new Team();
        team1.setId(UUID.randomUUID());

        Workspace workspace = new Workspace();
        workspace.setId(UUID.randomUUID());
        workspace.setName("workspace1");
        workspace.setCountry("morocco");
        workspace.setCompanyName("BCG X");
        workspace.setcompanyEmail("email@email.com");

        UserAccount user = new UserAccount();
        user.setId(UUID.randomUUID());
        user.setRole(UserRole.AGENT);
        user.setVerified(true);
        user.setTeam(team1);
        user.setWorkspace(workspace);
        user.setEmail("email1@email.com");
        OperationalService service = new OperationalService();

        service.setId(UUID.randomUUID());
        service.setName("service1");
        service.setResponsibleTeam(team1);
        service.setWorkspace(workspace);

        Incident incident = new Incident();
        incident.setId(UUID.randomUUID());
        incident.setTitle("title");
        incident.setDescription("description");
        incident.setStatus(Status.CLOSED);
        incident.setService(service);
        incident.setSeverity(Severity.LOW);
        incident.setAssignedTeam(team1);
        incident.setPriority(Priority.valueOf(Severity.LOW.name()));
        incident.setAssignedTeam(service.getResponsibleTeam());
        incident.setWorkspace(service.getWorkspace());
        UserAccount reporter = new UserAccount();
        reporter.setId(UUID.randomUUID());
        reporter.setWorkspace(workspace);
        reporter.setRole(UserRole.EMPLOYEE);

        incident.setReporter(reporter);

        when(workspaceRepository.findById(workspace.getId())).thenReturn(Optional.of(workspace));
        when(incidentRepository.findByIdAndWorkspace(incident.getId(),workspace)).thenReturn(Optional.of(incident));
        Authentication authentication = new UsernamePasswordAuthenticationToken("email1@email.com",null,
                List.of(new SimpleGrantedAuthority("ROLE_" + "AGENT")));

        SecurityContextHolder.getContext().setAuthentication(authentication);
        when(userAccountRepository.findByEmailAndWorkspace(
                authentication.getName(), workspace
        )).thenReturn(Optional.of(user));

        when(incidentRepository.claimIncident(
                incident.getId(), workspace, team1, user,
                Status.OPEN, Status.IN_PROGRESS
        )).thenReturn(0);
        when(incidentRepository.existsByIdAndWorkspace(
                incident.getId(), workspace
        )).thenReturn(true);

        assertThrows(ConflictException.class, () ->
                incidentService.addOwnership(workspace.getId(), incident.getId()));
    }
    @Test
    void addOwnership()
    {
        Team team1 = new Team();
        team1.setId(UUID.randomUUID());

        Workspace workspace = new Workspace();
        workspace.setId(UUID.randomUUID());
        workspace.setName("workspace1");
        workspace.setCountry("morocco");
        workspace.setCompanyName("BCG X");
        workspace.setcompanyEmail("email@email.com");

        UserAccount user = new UserAccount();
        user.setId(UUID.randomUUID());
        user.setName("user1");
        user.setRole(UserRole.AGENT);
        user.setVerified(true);
        user.setTeam(team1);
        user.setWorkspace(workspace);
        user.setEmail("email1@email.com");
        OperationalService service = new OperationalService();

        service.setId(UUID.randomUUID());
        service.setName("service1");
        service.setResponsibleTeam(team1);
        service.setWorkspace(workspace);

        Incident incident = new Incident();
        incident.setTitle("title");
        incident.setDescription("description");
        incident.setStatus(Status.OPEN);
        incident.setService(service);
        incident.setSeverity(Severity.LOW);
        incident.setAssignedTeam(team1);
        incident.setPriority(Priority.valueOf(Severity.LOW.name()));
        incident.setAssignedTeam(service.getResponsibleTeam());
        incident.setWorkspace(service.getWorkspace());
        incident.setId(UUID.randomUUID());
        UserAccount reporter = new UserAccount();
        reporter.setId(UUID.randomUUID());
        reporter.setWorkspace(workspace);
        reporter.setRole(UserRole.EMPLOYEE);

        incident.setReporter(reporter);
        when(workspaceRepository.findById(workspace.getId())).thenReturn(Optional.of(workspace));
        when(incidentRepository.findByIdAndWorkspace(incident.getId(),workspace)).thenReturn(Optional.of(incident));
        Authentication authentication = new UsernamePasswordAuthenticationToken("email1@email.com",null,
                List.of(new SimpleGrantedAuthority("ROLE_" + "AGENT")));

        SecurityContextHolder.getContext().setAuthentication(authentication);
        when(userAccountRepository.findByEmailAndWorkspace(authentication.getName(),workspace)).thenReturn(Optional.of(user));



        when(incidentRepository.claimIncident(
                incident.getId(), workspace, team1, user,
                Status.OPEN, Status.IN_PROGRESS
        )).thenReturn(1);


        UserAccount result = incidentService.addOwnership(
                workspace.getId(), incident.getId());
        assertSame(user, result);
    }
    @Test
    void reclassifyIncidentNotInWorkspace()
    {
        Team team1 = new Team();
        team1.setId(UUID.randomUUID());

        Workspace workspace = new Workspace();
        workspace.setId(UUID.randomUUID());
        workspace.setName("workspace1");
        workspace.setCountry("morocco");
        workspace.setCompanyName("BCG X");
        workspace.setcompanyEmail("email@email.com");
        Workspace otherWorkspace = new Workspace();
        otherWorkspace.setId(UUID.randomUUID());
        otherWorkspace.setName("otherWorkspace1");
        otherWorkspace.setCountry("morocco");
        otherWorkspace.setCompanyName("BCG X");
        otherWorkspace.setcompanyEmail("email@email.com");
        UserAccount user = new UserAccount();
        user.setRole(UserRole.AGENT);
        user.setVerified(true);
        user.setTeam(team1);
        user.setWorkspace(workspace);
        user.setEmail("email1@email.com");
        OperationalService service = new OperationalService();

        service.setId(UUID.randomUUID());
        service.setName("service1");
        service.setResponsibleTeam(team1);
        service.setWorkspace(workspace);

        Incident incident = new Incident();
        incident.setTitle("title");
        incident.setDescription("description");
        incident.setStatus(Status.OPEN);
        incident.setService(service);
        incident.setSeverity(Severity.LOW);
        incident.setAssignedTeam(team1);
        incident.setPriority(Priority.valueOf(Severity.LOW.name()));
        incident.setAssignedTeam(service.getResponsibleTeam());
        incident.setWorkspace(otherWorkspace);
        when(workspaceRepository.findById(workspace.getId())).thenReturn(Optional.of(workspace));
        when(incidentRepository.findByIdAndWorkspace(incident.getId(),workspace)).thenReturn(Optional.of(incident));
        when(ServiceRepository.findByNameAndWorkspaceForUpdate(
                service.getName(), incident.getWorkspace()
        )).thenReturn(Optional.empty());
        Authentication authentication = new UsernamePasswordAuthenticationToken("email1@email.com",null,
                List.of(new SimpleGrantedAuthority("ROLE_" + "AGENT")));

        SecurityContextHolder.getContext().setAuthentication(authentication);
        when(userAccountRepository.findByEmailAndWorkspace(authentication.getName(),workspace)).thenReturn(Optional.of(user));
        assertThrows(
                NotFoundException.class,()->
        {
            incidentService.reclassifyService(workspace.getId(), incident.getId(), service.getName());
        });

    }
    @Test
    void reclassifyIncident()
    {
        Team team1 = new Team();
        team1.setId(UUID.randomUUID());
        Team team2 = new Team();
        team2.setId(UUID.randomUUID());

        Workspace workspace = new Workspace();
        workspace.setId(UUID.randomUUID());
        workspace.setName("workspace1");
        workspace.setCountry("morocco");
        workspace.setCompanyName("BCG X");
        workspace.setcompanyEmail("email@email.com");

        UserAccount user = new UserAccount();
        user.setRole(UserRole.AGENT);
        user.setVerified(true);
        user.setTeam(team1);
        user.setWorkspace(workspace);
        user.setEmail("email1@email.com");
        OperationalService service = new OperationalService();

        service.setId(UUID.randomUUID());
        service.setName("service1");
        service.setResponsibleTeam(team1);
        service.setWorkspace(workspace);
        OperationalService service2 = new OperationalService();
        service2.setId(UUID.randomUUID());
        service2.setName("service2");
        service2.setResponsibleTeam(team2);
        service2.setWorkspace(workspace);
        Incident incident = new Incident();
        incident.setTitle("title");
        incident.setDescription("description");
        incident.setStatus(Status.OPEN);
        incident.setService(service);
        incident.setSeverity(Severity.LOW);
        incident.setAssignedTeam(team1);
        incident.setOwner(user);
        incident.setPriority(Priority.valueOf(Severity.LOW.name()));
        incident.setAssignedTeam(service.getResponsibleTeam());
        incident.setWorkspace(workspace);
        when(workspaceRepository.findById(workspace.getId())).thenReturn(Optional.of(workspace));
        when(incidentRepository.findByIdAndWorkspace(incident.getId(),workspace)).thenReturn(Optional.of(incident));
        when(ServiceRepository.findByNameAndWorkspaceForUpdate(
                service2.getName(), incident.getWorkspace()
        )).thenReturn(Optional.of(service2));
        Authentication authentication = new UsernamePasswordAuthenticationToken("email1@email.com",null,
                List.of(new SimpleGrantedAuthority("ROLE_" + "AGENT")));

        SecurityContextHolder.getContext().setAuthentication(authentication);
        when(userAccountRepository.findByEmailAndWorkspace(authentication.getName(),workspace)).thenReturn(Optional.of(user));
        when(incidentRepository.save(any(Incident.class))).thenReturn(incident);
        Incident inc = incidentService.reclassifyService(workspace.getId(), incident.getId(), service2.getName());
        assertEquals(service2,inc.getService());
        assertNull(inc.getOwner());
        assertEquals(team2,inc.getAssignedTeam());

    }
    @Test
    void getIncidentsUnauthorized()
    {
        Team team1 = new Team();
        team1.setId(UUID.randomUUID());

        Workspace workspace = new Workspace();
        workspace.setId(UUID.randomUUID());
        workspace.setName("workspace1");
        workspace.setCountry("morocco");
        workspace.setCompanyName("BCG X");
        workspace.setcompanyEmail("email@email.com");
        Workspace otherWorkspace = new Workspace();
        otherWorkspace.setId(UUID.randomUUID());
        otherWorkspace.setName("otherWorkspace1");
        otherWorkspace.setCountry("morocco");
        otherWorkspace.setCompanyName("BCG X");
        otherWorkspace.setcompanyEmail("email@email.com");
        UserAccount user = new UserAccount();
        user.setRole(UserRole.AGENT);
        user.setVerified(true);
        user.setTeam(team1);
        user.setWorkspace(otherWorkspace);
        user.setEmail("email1@email.com");
        OperationalService service = new OperationalService();

        service.setId(UUID.randomUUID());
        service.setName("service1");
        service.setResponsibleTeam(team1);
        service.setWorkspace(workspace);

        Incident incident = new Incident();
        incident.setTitle("title");
        incident.setDescription("description");
        incident.setStatus(Status.OPEN);
        incident.setService(service);
        incident.setSeverity(Severity.LOW);
        incident.setAssignedTeam(team1);
        incident.setPriority(Priority.valueOf(Severity.LOW.name()));
        incident.setAssignedTeam(service.getResponsibleTeam());
        incident.setWorkspace(workspace);
        when(workspaceRepository.findById(workspace.getId())).thenReturn(Optional.of(workspace));
        Authentication authentication = new UsernamePasswordAuthenticationToken("email1@email.com",null,
                List.of(new SimpleGrantedAuthority("ROLE_" + "AGENT")));

        SecurityContextHolder.getContext().setAuthentication(authentication);
        when(userAccountRepository.findByEmailAndWorkspace(authentication.getName(),workspace)).thenReturn(Optional.empty());
        assertThrows(UnauthorizedAccessException.class,()->
        {
            incidentService.getIncidents(workspace.getId(),null,10);
        });

    }
    @Test
    void getIncidents()
    {
        Team team1 = new Team();
        team1.setId(UUID.randomUUID());

        Workspace workspace = new Workspace();
        workspace.setId(UUID.randomUUID());
        workspace.setName("workspace1");
        workspace.setCountry("morocco");
        workspace.setCompanyName("BCG X");
        workspace.setcompanyEmail("email@email.com");

        UserAccount user = new UserAccount();
        user.setRole(UserRole.AGENT);
        user.setVerified(true);
        user.setTeam(team1);
        user.setWorkspace(workspace);
        user.setEmail("email1@email.com");
        OperationalService service = new OperationalService();

        service.setId(UUID.randomUUID());
        service.setName("service1");
        service.setResponsibleTeam(team1);
        service.setWorkspace(workspace);

        Incident incident = new Incident();
        incident.setTitle("title");
        incident.setDescription("description");
        incident.setStatus(Status.OPEN);
        incident.setService(service);
        incident.setSeverity(Severity.LOW);
        incident.setAssignedTeam(team1);
        incident.setPriority(Priority.valueOf(Severity.LOW.name()));
        incident.setAssignedTeam(service.getResponsibleTeam());
        incident.setWorkspace(workspace);
        when(workspaceRepository.findById(workspace.getId())).thenReturn(Optional.of(workspace));
        when(incidentRepository.findFirstPage(workspace.getId(), 11))
                .thenReturn(List.of(incident));
        Authentication authentication = new UsernamePasswordAuthenticationToken("email1@email.com",null,
                List.of(new SimpleGrantedAuthority("ROLE_" + "AGENT")));

        SecurityContextHolder.getContext().setAuthentication(authentication);
        when(userAccountRepository.findByEmailAndWorkspace(authentication.getName(),workspace)).thenReturn(Optional.of(user));
        IncidentPage page = incidentService.getIncidents(workspace.getId(),null,10);
        assertEquals(1,page.items().size());
        assertSame(incident,page.items().get(0));
        assertNull(page.nextCursor());

    }
    @Test
    void getIncident()
    {
        Team team1 = new Team();
        team1.setId(UUID.randomUUID());

        Workspace workspace = new Workspace();
        workspace.setId(UUID.randomUUID());
        workspace.setName("workspace1");
        workspace.setCountry("morocco");
        workspace.setCompanyName("BCG X");
        workspace.setcompanyEmail("email@email.com");

        UserAccount user = new UserAccount();

        user.setRole(UserRole.AGENT);
        user.setVerified(true);
        user.setTeam(team1);
        user.setWorkspace(workspace);
        user.setEmail("email1@email.com");
        OperationalService service = new OperationalService();

        service.setId(UUID.randomUUID());
        service.setName("service1");
        service.setResponsibleTeam(team1);
        service.setWorkspace(workspace);

        Incident incident = new Incident();
        incident.setTitle("title");
        incident.setDescription("description");
        incident.setStatus(Status.OPEN);
        incident.setService(service);
        incident.setSeverity(Severity.LOW);
        incident.setAssignedTeam(team1);
        incident.setPriority(Priority.valueOf(Severity.LOW.name()));
        incident.setAssignedTeam(service.getResponsibleTeam());
        incident.setWorkspace(workspace);
        when(workspaceRepository.findById(workspace.getId())).thenReturn(Optional.of(workspace));
        when(incidentRepository.findByIdAndWorkspace(incident.getId(),workspace)).thenReturn(Optional.of(incident));
        Authentication authentication = new UsernamePasswordAuthenticationToken("email1@email.com",null,
                List.of(new SimpleGrantedAuthority("ROLE_" + "AGENT")));

        SecurityContextHolder.getContext().setAuthentication(authentication);
        when(userAccountRepository.findByEmailAndWorkspace(authentication.getName(),workspace)).thenReturn(Optional.of(user));
        Incident inc = incidentService.getIncident(workspace.getId(),incident.getId());
        assertEquals(inc.getTitle(),incident.getTitle());

    }
    @Test
    void getOwnerShip()
    {
        Team team1 = new Team();
        team1.setId(UUID.randomUUID());

        Workspace workspace = new Workspace();
        workspace.setId(UUID.randomUUID());
        workspace.setName("workspace1");
        workspace.setCountry("morocco");
        workspace.setCompanyName("BCG X");
        workspace.setcompanyEmail("email@email.com");

        UserAccount user = new UserAccount();
        user.setId(UUID.randomUUID());
        user.setRole(UserRole.AGENT);
        user.setVerified(true);
        user.setTeam(team1);
        user.setWorkspace(workspace);
        user.setEmail("email1@email.com");
        OperationalService service = new OperationalService();

        service.setId(UUID.randomUUID());
        service.setName("service1");
        service.setResponsibleTeam(team1);
        service.setWorkspace(workspace);

        Incident incident = new Incident();
        incident.setTitle("title");
        incident.setDescription("description");
        incident.setStatus(Status.OPEN);
        incident.setService(service);
        incident.setSeverity(Severity.LOW);
        incident.setAssignedTeam(team1);
        incident.setPriority(Priority.valueOf(Severity.LOW.name()));
        incident.setAssignedTeam(service.getResponsibleTeam());
        incident.setWorkspace(workspace);

        when(workspaceRepository.findById(workspace.getId())).thenReturn(Optional.of(workspace));
        when(incidentRepository.findByIdAndWorkspace(incident.getId(),workspace)).thenReturn(Optional.of(incident));
        Authentication authentication = new UsernamePasswordAuthenticationToken("email1@email.com",null,
                List.of(new SimpleGrantedAuthority("ROLE_" + "AGENT")));

        SecurityContextHolder.getContext().setAuthentication(authentication);
        when(userAccountRepository.findByEmailAndWorkspace(authentication.getName(),workspace)).thenReturn(Optional.of(user));
        when(userAccountRepository.findByTeamAndRole(incident.getAssignedTeam(),UserRole.AGENT)).thenReturn(List.of(user));

        List<UserAccount> users = incidentService.findOwnerShip(workspace.getId(),incident.getId());
        assertFalse(users.isEmpty());

    }
    @Test
    void  solveIncidentSolved()
    {
        Team team1 = new Team();
        team1.setId(UUID.randomUUID());

        Workspace workspace = new Workspace();
        workspace.setId(UUID.randomUUID());
        workspace.setName("workspace1");
        workspace.setCountry("morocco");
        workspace.setCompanyName("BCG X");
        workspace.setcompanyEmail("email@email.com");

        UserAccount user = new UserAccount();
        user.setRole(UserRole.AGENT);
        user.setVerified(true);
        user.setTeam(team1);
        user.setWorkspace(workspace);
        user.setEmail("email1@email.com");
        OperationalService service = new OperationalService();

        service.setId(UUID.randomUUID());
        service.setName("service1");
        service.setResponsibleTeam(team1);
        service.setWorkspace(workspace);

        Incident incident = new Incident();
        incident.setTitle("title");
        incident.setDescription("description");
        incident.setStatus(Status.SOLVED);
        incident.setService(service);
        incident.setSeverity(Severity.LOW);
        incident.setAssignedTeam(team1);
        incident.setPriority(Priority.valueOf(Severity.LOW.name()));
        incident.setAssignedTeam(service.getResponsibleTeam());
        incident.setWorkspace(workspace);
        user.setId(UUID.randomUUID());

        UserAccount reporter = new UserAccount();
        reporter.setId(UUID.randomUUID());
        incident.setReporter(reporter);
        when(workspaceRepository.findById(workspace.getId())).thenReturn(Optional.of(workspace));
        when(incidentRepository.findByIdAndWorkspace(incident.getId(),workspace)).thenReturn(Optional.of(incident));
        Authentication authentication = new UsernamePasswordAuthenticationToken("email1@email.com",null,
                List.of(new SimpleGrantedAuthority("ROLE_" + "AGENT")));

        SecurityContextHolder.getContext().setAuthentication(authentication);
        when(userAccountRepository.findByEmailAndWorkspace(authentication.getName(),workspace)).thenReturn(Optional.of(user));
        assertThrows(IncidentException.class,
                ()->
                {
                    incidentService.solveIncident(workspace.getId(), incident.getId(),"solved");
                });

    }
    @Test
    void  solveIncidentNotInProgress()
    {
        Team team1 = new Team();
        team1.setId(UUID.randomUUID());

        Workspace workspace = new Workspace();
        workspace.setId(UUID.randomUUID());
        workspace.setName("workspace1");
        workspace.setCountry("morocco");
        workspace.setCompanyName("BCG X");
        workspace.setcompanyEmail("email@email.com");

        UserAccount user = new UserAccount();
        user.setRole(UserRole.AGENT);
        user.setVerified(true);
        user.setTeam(team1);
        user.setWorkspace(workspace);
        user.setEmail("email1@email.com");
        OperationalService service = new OperationalService();

        service.setId(UUID.randomUUID());
        service.setName("service1");
        service.setResponsibleTeam(team1);
        service.setWorkspace(workspace);

        Incident incident = new Incident();
        incident.setTitle("title");
        incident.setDescription("description");
        incident.setStatus(Status.OPEN);
        incident.setService(service);
        incident.setSeverity(Severity.LOW);
        incident.setAssignedTeam(team1);
        incident.setPriority(Priority.valueOf(Severity.LOW.name()));
        incident.setAssignedTeam(service.getResponsibleTeam());
        incident.setWorkspace(workspace);
        user.setId(UUID.randomUUID());

        UserAccount reporter = new UserAccount();
        reporter.setId(UUID.randomUUID());
        incident.setReporter(reporter);
        when(workspaceRepository.findById(workspace.getId())).thenReturn(Optional.of(workspace));
        when(incidentRepository.findByIdAndWorkspace(incident.getId(),workspace)).thenReturn(Optional.of(incident));
        Authentication authentication = new UsernamePasswordAuthenticationToken("email1@email.com",null,
                List.of(new SimpleGrantedAuthority("ROLE_" + "AGENT")));

        SecurityContextHolder.getContext().setAuthentication(authentication);
        when(userAccountRepository.findByEmailAndWorkspace(authentication.getName(),workspace)).thenReturn(Optional.of(user));
        assertThrows(IncidentException.class,
                ()->
                {
                    incidentService.solveIncident(workspace.getId(), incident.getId(),"solved");
                });

    }
    @Test
    void  solveIncidentEmptySolution()
    {
        Team team1 = new Team();
        team1.setId(UUID.randomUUID());

        Workspace workspace = new Workspace();
        workspace.setId(UUID.randomUUID());
        workspace.setName("workspace1");
        workspace.setCountry("morocco");
        workspace.setCompanyName("BCG X");
        workspace.setcompanyEmail("email@email.com");

        UserAccount user = new UserAccount();
        user.setRole(UserRole.AGENT);
        user.setVerified(true);
        user.setTeam(team1);
        user.setWorkspace(workspace);
        user.setEmail("email1@email.com");
        OperationalService service = new OperationalService();

        service.setId(UUID.randomUUID());
        service.setName("service1");
        service.setResponsibleTeam(team1);
        service.setWorkspace(workspace);

        Incident incident = new Incident();
        incident.setTitle("title");
        incident.setDescription("description");
        incident.setStatus(Status.IN_PROGRESS);
        incident.setService(service);
        incident.setSeverity(Severity.LOW);
        incident.setAssignedTeam(team1);
        incident.setPriority(Priority.valueOf(Severity.LOW.name()));
        incident.setAssignedTeam(service.getResponsibleTeam());
        incident.setWorkspace(workspace);
        user.setId(UUID.randomUUID());

        UserAccount reporter = new UserAccount();
        reporter.setId(UUID.randomUUID());
        incident.setReporter(reporter);
        when(workspaceRepository.findById(workspace.getId())).thenReturn(Optional.of(workspace));
        when(incidentRepository.findByIdAndWorkspace(incident.getId(),workspace)).thenReturn(Optional.of(incident));
        Authentication authentication = new UsernamePasswordAuthenticationToken("email1@email.com",null,
                List.of(new SimpleGrantedAuthority("ROLE_" + "AGENT")));

        SecurityContextHolder.getContext().setAuthentication(authentication);
        when(userAccountRepository.findByEmailAndWorkspace(authentication.getName(),workspace)).thenReturn(Optional.of(user));
        assertThrows(IncidentException.class,
                ()->
                {
                    incidentService.solveIncident(workspace.getId(), incident.getId(),"");
                });

    }
    @Test
    void  solveIncident()
    {
        Team team1 = new Team();
        team1.setId(UUID.randomUUID());

        Workspace workspace = new Workspace();
        workspace.setId(UUID.randomUUID());
        workspace.setName("workspace1");
        workspace.setCountry("morocco");
        workspace.setCompanyName("BCG X");
        workspace.setcompanyEmail("email@email.com");

        UserAccount user = new UserAccount();
        user.setRole(UserRole.AGENT);
        user.setVerified(true);
        user.setTeam(team1);
        user.setWorkspace(workspace);
        user.setEmail("email1@email.com");
        OperationalService service = new OperationalService();

        service.setId(UUID.randomUUID());
        service.setName("service1");
        service.setResponsibleTeam(team1);
        service.setWorkspace(workspace);

        Incident incident = new Incident();
        incident.setTitle("title");
        incident.setDescription("description");
        incident.setStatus(Status.IN_PROGRESS);
        incident.setService(service);
        incident.setSeverity(Severity.LOW);
        incident.setAssignedTeam(team1);
        incident.setPriority(Priority.valueOf(Severity.LOW.name()));
        incident.setAssignedTeam(service.getResponsibleTeam());
        incident.setWorkspace(workspace);
        user.setId(UUID.randomUUID());

        UserAccount reporter = new UserAccount();
        reporter.setId(UUID.randomUUID());
        incident.setReporter(reporter);
        when(workspaceRepository.findById(workspace.getId())).thenReturn(Optional.of(workspace));
        when(incidentRepository.findByIdAndWorkspace(incident.getId(),workspace)).thenReturn(Optional.of(incident));
        Authentication authentication = new UsernamePasswordAuthenticationToken("email1@email.com",null,
                List.of(new SimpleGrantedAuthority("ROLE_" + "AGENT")));

        SecurityContextHolder.getContext().setAuthentication(authentication);
        when(userAccountRepository.findByEmailAndWorkspace(authentication.getName(),workspace)).thenReturn(Optional.of(user));
        when(incidentRepository.save(any(Incident.class))).thenReturn(incident);
        Incident inc = incidentService.solveIncident(workspace.getId(), incident.getId(),"solved");
        assertFalse(inc.getResolution().isEmpty());
        assertNotNull(inc.getResolvedAt());
        assertEquals(Status.SOLVED,inc.getStatus());

    }
    @Test
    void  closeAlreadySolvedIncident()
    {
        Team team1 = new Team();
        team1.setId(UUID.randomUUID());

        Workspace workspace = new Workspace();
        workspace.setId(UUID.randomUUID());
        workspace.setName("workspace1");
        workspace.setCountry("morocco");
        workspace.setCompanyName("BCG X");
        workspace.setcompanyEmail("email@email.com");

        UserAccount user = new UserAccount();
        user.setRole(UserRole.AGENT);
        user.setVerified(true);
        user.setTeam(team1);
        user.setWorkspace(workspace);
        user.setEmail("email1@email.com");
        OperationalService service = new OperationalService();

        service.setId(UUID.randomUUID());
        service.setName("service1");
        service.setResponsibleTeam(team1);
        service.setWorkspace(workspace);

        Incident incident = new Incident();
        incident.setTitle("title");
        incident.setDescription("description");
        incident.setStatus(Status.SOLVED);
        incident.setService(service);
        incident.setSeverity(Severity.LOW);
        incident.setAssignedTeam(team1);
        incident.setPriority(Priority.valueOf(Severity.LOW.name()));
        incident.setAssignedTeam(service.getResponsibleTeam());
        incident.setWorkspace(workspace);
        when(workspaceRepository.findById(workspace.getId())).thenReturn(Optional.of(workspace));
        when(incidentRepository.findByIdAndWorkspace(incident.getId(),workspace)).thenReturn(Optional.of(incident));
        Authentication authentication = new UsernamePasswordAuthenticationToken("email1@email.com",null,
                List.of(new SimpleGrantedAuthority("ROLE_" + "AGENT")));

        SecurityContextHolder.getContext().setAuthentication(authentication);
        when(userAccountRepository.findByEmailAndWorkspace(authentication.getName(),workspace)).thenReturn(Optional.of(user));
        assertThrows(IncidentException.class,
                ()->
                {
                    incidentService.closeIncident(workspace.getId(), incident.getId());
                });

    }
    @Test
    void  closeIncident()
    {
        Team team1 = new Team();
        team1.setId(UUID.randomUUID());

        Workspace workspace = new Workspace();
        workspace.setId(UUID.randomUUID());
        workspace.setName("workspace1");
        workspace.setCountry("morocco");
        workspace.setCompanyName("BCG X");
        workspace.setcompanyEmail("email@email.com");

        UserAccount user = new UserAccount();
        user.setRole(UserRole.AGENT);
        user.setVerified(true);
        user.setTeam(team1);
        user.setWorkspace(workspace);
        user.setEmail("email1@email.com");
        OperationalService service = new OperationalService();

        service.setId(UUID.randomUUID());
        service.setName("service1");
        service.setResponsibleTeam(team1);
        service.setWorkspace(workspace);

        Incident incident = new Incident();
        incident.setTitle("title");
        incident.setDescription("description");
        incident.setStatus(Status.IN_PROGRESS);
        incident.setService(service);
        incident.setSeverity(Severity.LOW);
        incident.setAssignedTeam(team1);
        incident.setPriority(Priority.valueOf(Severity.LOW.name()));
        incident.setAssignedTeam(service.getResponsibleTeam());
        incident.setWorkspace(workspace);
        when(workspaceRepository.findById(workspace.getId())).thenReturn(Optional.of(workspace));
        when(incidentRepository.findByIdAndWorkspace(incident.getId(),workspace)).thenReturn(Optional.of(incident));
        Authentication authentication = new UsernamePasswordAuthenticationToken("email1@email.com",null,
                List.of(new SimpleGrantedAuthority("ROLE_" + "AGENT")));

        SecurityContextHolder.getContext().setAuthentication(authentication);
        when(userAccountRepository.findByEmailAndWorkspace(authentication.getName(),workspace)).thenReturn(Optional.of(user));
        when(incidentRepository.save(any(Incident.class))).thenReturn(incident);
        Incident inc = incidentService.closeIncident(workspace.getId(), incident.getId());
        assertEquals(Status.CLOSED,inc.getStatus());

    }
}
