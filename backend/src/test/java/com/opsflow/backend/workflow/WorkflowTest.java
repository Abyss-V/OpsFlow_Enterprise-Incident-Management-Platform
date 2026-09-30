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
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class WorkflowTest {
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
        mockMvc.perform(put("/api/workspaces/{workspaceId}/join",returnedWorkspace.getId()).header("Authorization","Bearer " + jsonResponse)).andExpect(status().isOk());
        mockMvc.perform(put("/api/workspaces/{workspaceId}/join",returnedWorkspace.getId()).header("Authorization","Bearer " + jsonAgentResponse)).andExpect(status().isOk());

        UserAccount user = userAccountRepository.findByEmailAndWorkspace("yassine@gmail.com",returnedWorkspace).orElseThrow(()-> new NotFoundException("user Not found"));
        UserAccount agentUser = userAccountRepository.findByEmail("yassine1@gmail.com").orElseThrow(()-> new NotFoundException("user Not found"));

        mockMvc.perform(post("/api/auth/signup").contentType(MediaType.APPLICATION_JSON).content("""
               {
                "name":"ad",
                "email":"ad@gmail.com",
                "password":"test123"
               }
               
                """)).andExpect(status().isOk());

        UserAccount promoteuser = userAccountRepository.findByEmail("ad@gmail.com").orElseThrow(()->new NotFoundException("user Not found"));

        MvcResult result4 =  mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content("""
               {
                "email":"ad@gmail.com",
                "password":"test123"
               }
               
                """)).andExpect(status().isOk()).andReturn();

        String workspaceAdminJsonResponse = result4.getResponse().getContentAsString();
        mockMvc.perform(put("/api/workspaces/{workspaceId}/join",returnedWorkspace.getId()).header("Authorization","Bearer " + workspaceAdminJsonResponse)).andExpect(status().isOk());
        mockMvc.perform(put("/api/users/{userId}/role",promoteuser.getId()).contentType(MediaType.TEXT_PLAIN).content("WORKSPACEADMIN").header("Authorization","Bearer " + adminJsonResponse)).andExpect(status().isOk());
        result4 =  mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content("""
               {
                "email":"ad@gmail.com",
                "password":"test123"
               }
               
                """)).andExpect(status().isOk()).andReturn();

        workspaceAdminJsonResponse = result4.getResponse().getContentAsString();

        mockMvc.perform(put("/api/workspaces/{workspaceId}/users/{userId}/verify",returnedWorkspace.getId(),user.getId()).header("Authorization","Bearer " + workspaceAdminJsonResponse)).andExpect(status().isOk());
        result2 =  mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content("""
               {
                "email":"yassine@gmail.com",
                "password":"test123"
               }
               
                """)).andExpect(status().isOk()).andReturn();
        jsonResponse = result2.getResponse().getContentAsString();
        mockMvc.perform(put("/api/workspaces/{workspaceId}/users/{userId}/verify",returnedWorkspace.getId(),agentUser.getId()).header("Authorization","Bearer " + workspaceAdminJsonResponse)).andExpect(status().isOk());

        mockMvc.perform(post("/api/workspaces/{workspaceId}/teams",returnedWorkspace.getId()).contentType(MediaType.APPLICATION_JSON).content("""
                {
                  "name": "IT Support"
                }""").header("Authorization","Bearer " + workspaceAdminJsonResponse)).andExpect(status().isCreated());
        Team team = teamRepository.findByNameAndWorkspace("IT Support",returnedWorkspace).orElseThrow(()->new NotFoundException("team Not found"));
        mockMvc.perform(post("/api/workspaces/{workspaceId}/teams/{teamId}/users",returnedWorkspace.getId(),team.getId()).contentType(MediaType.TEXT_PLAIN).content("yassine1@gmail.com").header("Authorization","Bearer " + workspaceAdminJsonResponse)).andExpect(status().isOk());
        mockMvc.perform(put("/api/users/{userId}/role",agentUser.getId()).contentType(MediaType.TEXT_PLAIN).content("AGENT").header("Authorization","Bearer " + adminJsonResponse)).andExpect(status().isOk());
        result3 =  mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content("""
               {
                "email":"yassine1@gmail.com",
                "password":"test123"
               }
               
                """)).andExpect(status().isOk()).andReturn();
        jsonAgentResponse = result3.getResponse().getContentAsString();
        OperationalService service = new OperationalService();
        service.setName("service1");
        service.setWorkspace(returnedWorkspace);
        service.setResponsibleTeam(team);
        ServiceRepository.save(service);

        MvcResult incidentRes =  mockMvc.perform(post("/api/workspaces/{workspaceId}/incidents",returnedWorkspace.getId()).contentType(MediaType.APPLICATION_JSON).content("""
                {
                  "title": "Database connection failure",
                  "description": "Employees cannot access the internal application because the database connection is failing.",
                  "service": "%s",
                  "severity": "HIGH"
                }""".formatted(service.getId())).header("Authorization","Bearer " + jsonResponse)).andExpect(status().isCreated()).andReturn();

        String incidentContent = incidentRes.getResponse().getContentAsString();
        String incidentId = JsonPath.read(incidentContent, "$.id");
        Incident incident = incidentRepository.findByIdAndWorkspace(UUID.fromString(incidentId),returnedWorkspace).orElseThrow(()->new NotFoundException("incident Not found"));
        mockMvc.perform(put("/api/workspaces/{workspaceId}/incidents/{incidentId}/ownership/assign",returnedWorkspace.getId(),incident.getId()).header("Authorization","Bearer " + jsonAgentResponse)).andExpect(status().isOk());


        mockMvc.perform(put("/api/workspaces/{workspaceId}/incidents/{incidentId}/solve",returnedWorkspace.getId(),incident.getId()).contentType(MediaType.TEXT_PLAIN)
                .content("Restarted the database service and verified connectivity.").header("Authorization","Bearer " + jsonAgentResponse)).andExpect(status().isOk());


    }

}