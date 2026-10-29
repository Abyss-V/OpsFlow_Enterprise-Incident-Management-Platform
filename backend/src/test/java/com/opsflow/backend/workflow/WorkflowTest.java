package com.opsflow.backend.workflow;

import com.jayway.jsonpath.JsonPath;
import com.opsflow.backend.exception.NotFoundException;
import com.opsflow.backend.incident.Incident;
import com.opsflow.backend.incident.IncidentRepository;
import com.opsflow.backend.service.OperationalService;
import com.opsflow.backend.service.ServiceRepository;
import com.opsflow.backend.team.Team;
import com.opsflow.backend.team.TeamRepository;
import com.opsflow.backend.user.UserAccount;
import com.opsflow.backend.user.UserAccountRepository;
import com.opsflow.backend.user.UserRole;
import com.opsflow.backend.workspace.Workspace;
import com.opsflow.backend.workspace.WorkspaceRepository;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
@Transactional
public class WorkflowTest {
    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:16");
    @Autowired
    MockMvc mockMvc;
    @Autowired
    WorkspaceRepository workspaceRepository;
    @Autowired
    UserAccountRepository userAccountRepository;
    @Autowired
    PasswordEncoder passwordEncoder;
    @Autowired
    TeamRepository teamRepository;
    @Autowired
    IncidentRepository incidentRepository;
    @Autowired
    ServiceRepository ServiceRepository;
    @Test
    void Workflow() throws Exception {

        UserAccount platformadmin = new UserAccount();
        platformadmin.setName("platformadmin");
        platformadmin.setRole(UserRole.PLATFORMADMIN);
        platformadmin.setEmail("email@email.com");
        platformadmin.setVerified(true);
        platformadmin.setPassword(passwordEncoder.encode("pass123"));
        userAccountRepository.save(platformadmin);
        MvcResult result = mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content("""
                {
                 "email":"email@email.com",
                 "password":"pass123"
                }
                
                """)).andExpect(status().isOk()).andReturn();
        mockMvc.perform(post("/api/auth/signup").contentType(MediaType.APPLICATION_JSON).content("""
               {
                "name":"yassine",
                "email":"yassine@gmail.com",
                "password":"test123"
               }
               
                """)).andExpect(status().isOk());
        MvcResult result2 =  mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content("""
               {
                "email":"yassine@gmail.com",
                "password":"test123"
               }
               
                """)).andExpect(status().isOk()).andReturn();
        mockMvc.perform(post("/api/auth/signup").contentType(MediaType.APPLICATION_JSON).content("""
               {
                "name":"yassine1",
                "email":"yassine1@gmail.com",
                "password":"test123"
               }
               
                """)).andExpect(status().isOk());
        MvcResult result3 =  mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content("""
               {
                "email":"yassine1@gmail.com",
                "password":"test123"
               }
               
                """)).andExpect(status().isOk()).andReturn();
        String jsonAgentResponse = result3.getResponse().getContentAsString();
        String jsonResponse = result2.getResponse().getContentAsString();
        String adminJsonResponse = result.getResponse().getContentAsString();
        MvcResult workspaceRes = mockMvc.perform(post("/api/workspaces").contentType(MediaType.APPLICATION_JSON).content("""
                {
                  "name": "BCG-X-Workspace",
                  "companyName": "BCG X",
                  "companyEmail": "contact@bcgx.com",
                  "country": "Morocco"
                } """).header("Authorization","Bearer " + adminJsonResponse)).andExpect(status().isCreated()).andReturn();
        String workspaceContent = workspaceRes.getResponse().getContentAsString();
        String workspaceId = JsonPath.read(workspaceContent, "$.id");
        Workspace returnedWorkspace = workspaceRepository.findById(UUID.fromString(workspaceId)).orElseThrow(()->new NotFoundException("workspace Not found"));

        // Get the users created earlier
        UserAccount user = userAccountRepository
                .findByEmail("yassine@gmail.com")
                .orElseThrow();

        UserAccount agentUser = userAccountRepository
                .findByEmail("yassine1@gmail.com")
                .orElseThrow();

        // 1. Sign up the future workspace admin
        mockMvc.perform(
                post("/api/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "name": "ad",
                                "email": "ad@gmail.com",
                                "password": "test123"
                            }
                            """)
        ).andExpect(status().isOk());

        UserAccount promoteuser = userAccountRepository
                .findByEmail("ad@gmail.com")
                .orElseThrow();

        // 2. PLATFORMADMIN promotes the user to WORKSPACEADMIN
        // This also links the user to the workspace.
        mockMvc.perform(
                put("/api/workspaces/{workspaceId}/users/{userId}/role",
                        returnedWorkspace.getId(), promoteuser.getId())
                        .header("Authorization", "Bearer " + adminJsonResponse)
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("WORKSPACEADMIN")
        ).andExpect(status().isOk());

        // 3. Log in as the new WORKSPACEADMIN
        MvcResult result4 = mockMvc.perform(
                post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "email": "ad@gmail.com",
                                "password": "test123"
                            }
                            """)
        ).andExpect(status().isOk()).andReturn();

        String workspaceAdminJsonResponse =
                result4.getResponse().getContentAsString();

        // 4. WORKSPACEADMIN adds the employee to the workspace
        mockMvc.perform(
                put("/api/workspaces/{workspaceId}/join",
                        returnedWorkspace.getId())
                        .header("Authorization", "Bearer " + workspaceAdminJsonResponse)
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("yassine@gmail.com")
        ).andExpect(status().isOk());

        // 5. WORKSPACEADMIN adds the future agent
        mockMvc.perform(
                put("/api/workspaces/{workspaceId}/join",
                        returnedWorkspace.getId())
                        .header("Authorization", "Bearer " + workspaceAdminJsonResponse)
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("yassine1@gmail.com")
        ).andExpect(status().isOk());

        // 6. Promote the first member to EMPLOYEE
        mockMvc.perform(
                put("/api/workspaces/{workspaceId}/users/{userId}/role",
                        returnedWorkspace.getId(), user.getId())
                        .header("Authorization", "Bearer " + workspaceAdminJsonResponse)
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("EMPLOYEE")
        ).andExpect(status().isOk());

        // 7. Create the team
        mockMvc.perform(
                post("/api/workspaces/{workspaceId}/teams",
                        returnedWorkspace.getId())
                        .header("Authorization", "Bearer " + workspaceAdminJsonResponse)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "name": "IT Support"
                            }
                            """)
        ).andExpect(status().isCreated());

        Team team = teamRepository
                .findByNameAndWorkspace("IT Support", returnedWorkspace)
                .orElseThrow();

        // 8. Add the future agent to the team
        mockMvc.perform(
                post("/api/workspaces/{workspaceId}/teams/{teamId}/users",
                        returnedWorkspace.getId(), team.getId())
                        .header("Authorization", "Bearer " + workspaceAdminJsonResponse)
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("yassine1@gmail.com")
        ).andExpect(status().isOk());

        // 9. Promote the team member to AGENT
        mockMvc.perform(
                put("/api/workspaces/{workspaceId}/users/{userId}/role",
                        returnedWorkspace.getId(), agentUser.getId())
                        .header("Authorization", "Bearer " + workspaceAdminJsonResponse)
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("AGENT")
        ).andExpect(status().isOk());

        // 10. Log in again as EMPLOYEE to refresh JWT roles
        result2 = mockMvc.perform(
                post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "email": "yassine@gmail.com",
                                "password": "test123"
                            }
                            """)
        ).andExpect(status().isOk()).andReturn();

        jsonResponse = result2.getResponse().getContentAsString();

        // 11. Log in again as AGENT to refresh JWT roles
        result3 = mockMvc.perform(
                post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "email": "yassine1@gmail.com",
                                "password": "test123"
                            }
                            """)
        ).andExpect(status().isOk()).andReturn();

        jsonAgentResponse = result3.getResponse().getContentAsString();

        // 12. Create an operational service assigned to the team
        OperationalService service = new OperationalService();
        service.setName("service1");
        service.setWorkspace(returnedWorkspace);
        service.setResponsibleTeam(team);
        ServiceRepository.save(service);

        // 13. EMPLOYEE reports an incident
        MvcResult incidentRes = mockMvc.perform(
                post("/api/workspaces/{workspaceId}/incidents",
                        returnedWorkspace.getId())
                        .header("Authorization", "Bearer " + jsonResponse)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "title": "Database connection failure",
                                "description": "Employees cannot access the internal application because the database connection is failing.",
                                "service": "%s",
                                "severity": "HIGH"
                            }
                            """.formatted(service.getId()))
        ).andExpect(status().isCreated()).andReturn();

        String incidentContent =
                incidentRes.getResponse().getContentAsString();

        String incidentId = JsonPath.read(incidentContent, "$.id");

        Incident incident = incidentRepository
                .findByIdAndWorkspace(UUID.fromString(incidentId), returnedWorkspace)
                .orElseThrow();

        // 14. AGENT claims the incident
        mockMvc.perform(
                put("/api/workspaces/{workspaceId}/incidents/{incidentId}/ownership/assign",
                        returnedWorkspace.getId(), incident.getId())
                        .header("Authorization", "Bearer " + jsonAgentResponse)
        ).andExpect(status().isOk());

        // 15. AGENT solves the incident
        mockMvc.perform(
                put("/api/workspaces/{workspaceId}/incidents/{incidentId}/solve",
                        returnedWorkspace.getId(), incident.getId())
                        .header("Authorization", "Bearer " + jsonAgentResponse)
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("Restarted the database service and verified connectivity.")
        ).andExpect(status().isOk());


    }

}