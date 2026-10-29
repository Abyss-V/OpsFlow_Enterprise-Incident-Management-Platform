package com.opsflow.backend.workspace;


import com.opsflow.backend.service.ServiceRepository;

import com.opsflow.backend.team.TeamRepository;
import com.opsflow.backend.user.UserAccount;
import com.opsflow.backend.user.UserAccountRepository;
import com.opsflow.backend.user.UserRole;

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


import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@Testcontainers
public class WorkspaceIntegrationTest {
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
    ServiceRepository ServiceRepository;
    @Test
    void visitorCannotJoinWorkspace() throws Exception
    {
        Workspace workspace = new Workspace();
        workspace.setName("workspace1");
        workspace.setcompanyEmail("email@email.com");
        workspace.setCountry("morocco");
        workspace.setCompanyName("capgemini");
        Workspace returnedWorkspace =  workspaceRepository.save(workspace);

        mockMvc.perform(post("/api/auth/signup").contentType(MediaType.APPLICATION_JSON).content("""
               {
                "name":"yassine",
                "email":"yassine@gmail.com",
                "password":"test123"
               }
               
                """)).andExpect(status().isOk());
        MvcResult result =  mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content("""
               {
                "email":"yassine@gmail.com",
                "password":"test123"
               }
               
                """)).andExpect(status().isOk()).andReturn();
        String jsonResponse = result.getResponse().getContentAsString();

        mockMvc.perform(put("/api/workspaces/{workspaceId}/join",returnedWorkspace.getId()).header("Authorization","Bearer " + jsonResponse)).andExpect(status().isForbidden());
        UserAccount user = userAccountRepository.findByEmail("yassine@gmail.com").orElseThrow();
        assertNull(user.getWorkspace());
        assertEquals(UserRole.VISITOR,user.getRole());
        assertFalse(user.getVerified());

    }
    void visitorAddedToWorkspace() throws Exception
    {
        Workspace workspace = new Workspace();
        workspace.setName("workspace1");
        workspace.setcompanyEmail("email@email.com");
        workspace.setCountry("morocco");
        workspace.setCompanyName("capgemini");
        Workspace returnedWorkspace =  workspaceRepository.save(workspace);
        UserAccount admin = new UserAccount();
        admin.setName("admin");
        admin.setWorkspace(workspace);
        admin.setEmail("yassine2@gmail.com");
        admin.setVerified(true);
        admin.setRole(UserRole.WORKSPACEADMIN);
        admin.setPassword(passwordEncoder.encode("yassine123"));
        UserAccount returnedadmin= userAccountRepository.save(admin);
        mockMvc.perform(post("/api/auth/signup").contentType(MediaType.APPLICATION_JSON).content("""
               {
                "name":"yassine",
                "email":"yassine@gmail.com",
                "password":"test123"
               }
               
                """)).andExpect(status().isOk());
        MvcResult result =  mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content("""
               {
                "email":"yassine2@gmail.com",
                "password":"yassine123"
               }
               
                """)).andExpect(status().isForbidden()).andReturn();
        String jsonResponse = result.getResponse().getContentAsString();

        mockMvc.perform(put("/api/workspaces/{workspaceId}/join",returnedWorkspace.getId()).header("Authorization","Bearer " + jsonResponse)).andExpect(status().isOk());
        UserAccount user = userAccountRepository.findByEmail("yassine@gmail.com").orElseThrow();
        assertEquals(UserRole.VISITOR,user.getRole());
        assertFalse(user.getVerified());

    }
    @Test
    void userAlreadyInWorkspaceCannotJoinAnotherWorkspace() throws Exception
    {
        Workspace workspaceA = new Workspace();
        workspaceA.setName("workspace1");
        workspaceA.setcompanyEmail("email1@email.com");
        workspaceA.setCountry("morocco");
        workspaceA.setCompanyName("capgemini");
        Workspace returnedWorkspaceA =  workspaceRepository.save(workspaceA);

        UserAccount user = new UserAccount();
        user.setName("user");
        user.setWorkspace(workspaceA);
        user.setEmail("yassine@gmail.com");
        user.setVerified(true);
        user.setRole(UserRole.EMPLOYEE);
        user.setPassword(passwordEncoder.encode("yassine123"));
        UserAccount returnedUser= userAccountRepository.save(user);
        Workspace workspaceB = new Workspace();
        workspaceB.setName("workspace2");
        workspaceB.setcompanyEmail("email2@email.com");
        workspaceB.setCountry("morocco");
        workspaceB.setCompanyName("bcg");
        Workspace returnedWorkspaceB =  workspaceRepository.save(workspaceB);
        UserAccount admin = new UserAccount();
        admin.setName("admin");
        admin.setWorkspace(workspaceB);
        admin.setEmail("yassine2@gmail.com");
        admin.setVerified(true);
        admin.setRole(UserRole.WORKSPACEADMIN);
        admin.setPassword(passwordEncoder.encode("yassine123"));
        UserAccount returnedadmin= userAccountRepository.save(admin);
        UserAccount adminB = new UserAccount();
        adminB.setName("adminB");
        adminB.setEmail("adminb@gmail.com");
        adminB.setPassword(passwordEncoder.encode("admin123"));
        adminB.setRole(UserRole.WORKSPACEADMIN);
        adminB.setVerified(true);
        adminB.setWorkspace(returnedWorkspaceB);
        userAccountRepository.save(adminB);

        MvcResult result = mockMvc.perform(
                post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
            {
                "email": "adminb@gmail.com",
                "password": "admin123"
            }
            """)
        ).andExpect(status().isOk()).andReturn();

        String adminToken = result.getResponse().getContentAsString();

        mockMvc.perform(
                put("/api/workspaces/{workspaceId}/join", returnedWorkspaceB.getId())
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("yassine@gmail.com")
        ).andExpect(status().isConflict());

        user = userAccountRepository
                .findByEmail("yassine@gmail.com")
                .orElseThrow();

        assertEquals(returnedWorkspaceA.getId(), user.getWorkspace().getId());

    }

    @Test
    void nonPendingUserCannotBeVerified() throws Exception
    {
        Workspace workspace = new Workspace();
        workspace.setName("workspace1");
        workspace.setcompanyEmail("email@email.com");
        workspace.setCountry("morocco");
        workspace.setCompanyName("capgemini");
        Workspace returnedWorkspace =  workspaceRepository.save(workspace);

        UserAccount admin = new UserAccount();
        admin.setName("admin");
        admin.setEmail("email@email.com");
        admin.setVerified(true);
        admin.setWorkspace(workspace);
        admin.setRole(UserRole.WORKSPACEADMIN);
        admin.setPassword(passwordEncoder.encode("admin123"));
        UserAccount returnedAdmin = userAccountRepository.save(admin);

        UserAccount user = new UserAccount();
        user.setName("user");
        user.setEmail("yassine@gmail.com");
        user.setVerified(true);
        user.setWorkspace(workspace);
        user.setRole(UserRole.EMPLOYEE);
        user.setPassword(passwordEncoder.encode("yassine123"));
        UserAccount returnedUser= userAccountRepository.save(user);



        MvcResult resultAdmin =  mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content("""
               {
                "email":"email@email.com",
                "password":"admin123"
               }
               
                """)).andExpect(status().isOk()).andReturn();
        String jsonAdminResponse = resultAdmin.getResponse().getContentAsString();



            mockMvc.perform(put("/api/workspaces/{workspaceId}/users/{userId}/verify",returnedWorkspace.getId(),returnedUser.getId()).header("Authorization","Bearer " + jsonAdminResponse)).andExpect(status().is(409));






    }
    @Test
    void workspaceAdminCannotManageUserFromAnotherWorkspace() throws  Exception
    {
        Workspace workspace = new Workspace();
        workspace.setName("workspace1");
        workspace.setcompanyEmail("email@email.com");
        workspace.setCountry("morocco");
        workspace.setCompanyName("capgemini");
        Workspace returnedWorkspace =  workspaceRepository.save(workspace);
        Workspace workspaceSecond = new Workspace();
        workspaceSecond.setName("workspace2");
        workspaceSecond.setcompanyEmail("email2@email.com");
        workspaceSecond.setCountry("morocco");
        workspaceSecond.setCompanyName("BCG");
        Workspace returnedSecondWorkspace =  workspaceRepository.save(workspaceSecond);
        UserAccount admin = new UserAccount();
        admin.setName("admin");
        admin.setEmail("email@email.com");
        admin.setVerified(true);
        admin.setWorkspace(workspace);
        admin.setRole(UserRole.WORKSPACEADMIN);
        admin.setPassword(passwordEncoder.encode("admin123"));
        UserAccount returnedAdmin = userAccountRepository.save(admin);



        UserAccount user = new UserAccount();
        user.setName("user");
        user.setEmail("yassine@gmail.com");
        user.setVerified(true);
        user.setWorkspace(workspaceSecond);
        user.setRole(UserRole.EMPLOYEE);
        user.setPassword(passwordEncoder.encode("yassine123"));
        UserAccount returnedUser= userAccountRepository.save(user);
        MvcResult result =  mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content("""
               {
                "email":"yassine@gmail.com",
                "password":"yassine123"
               }
               
                """)).andExpect(status().isOk()).andReturn();
        String jsonResponse = result.getResponse().getContentAsString();

        MvcResult resultAdmin =  mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content("""
               {
                "email":"email@email.com",
                "password":"admin123"
               }
               
                """)).andExpect(status().isOk()).andReturn();
        String jsonAdminResponse = resultAdmin.getResponse().getContentAsString();

            mockMvc.perform(delete("/api/workspaces/{workspaceId}/users/{userId}",returnedSecondWorkspace.getId(),returnedUser.getId()).header("Authorization","Bearer " + jsonAdminResponse)).andExpect(status().is(403));




    }
    @Test
    void workspaceAdminCanKickEmployee() throws Exception
    {
        Workspace workspace = new Workspace();
        workspace.setName("workspace1");
        workspace.setcompanyEmail("email@email.com");
        workspace.setCountry("morocco");
        workspace.setCompanyName("capgemini");
        Workspace returnedWorkspace =  workspaceRepository.save(workspace);

        UserAccount admin = new UserAccount();
        admin.setName("admin");
        admin.setEmail("email@email.com");
        admin.setVerified(true);
        admin.setWorkspace(workspace);
        admin.setRole(UserRole.WORKSPACEADMIN);
        admin.setPassword(passwordEncoder.encode("admin123"));
        UserAccount returnedAdmin = userAccountRepository.save(admin);


        UserAccount user = new UserAccount();
        user.setName("user");
        user.setEmail("yassine@gmail.com");
        user.setVerified(true);
        user.setWorkspace(workspace);
        user.setRole(UserRole.EMPLOYEE);
        user.setPassword(passwordEncoder.encode("yassine123"));
        UserAccount returnedUser= userAccountRepository.save(user);
        MvcResult result =  mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content("""
               {
                "email":"yassine@gmail.com",
                "password":"yassine123"
               }
               
                """)).andExpect(status().isOk()).andReturn();
        String jsonResponse = result.getResponse().getContentAsString();

        MvcResult resultAdmin =  mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content("""
               {
                "email":"email@email.com",
                "password":"admin123"
               }
               
                """)).andExpect(status().isOk()).andReturn();
        String jsonAdminResponse = resultAdmin.getResponse().getContentAsString();


        mockMvc.perform(delete("/api/workspaces/{workspaceId}/users/{userId}",returnedWorkspace.getId(),user.getId()).header("Authorization","Bearer " + jsonAdminResponse)).andExpect(status().isOk());
        UserAccount kickedUser = userAccountRepository.findByEmail("yassine@gmail.com").orElseThrow();
        assertNull(kickedUser.getWorkspace());
        assertNull(kickedUser.getTeam());
        assertFalse(kickedUser.getVerified());
        assertEquals(UserRole.VISITOR, kickedUser.getRole());
    }
    @Test
    void workspaceAdminCannotKickWorkspaceAdmin() throws  Exception
    {

        Workspace workspace = new Workspace();
        workspace.setName("workspace1");
        workspace.setcompanyEmail("email@email.com");
        workspace.setCountry("morocco");
        workspace.setCompanyName("capgemini");
        Workspace returnedWorkspace =  workspaceRepository.save(workspace);
        UserAccount adminFirst = new UserAccount();
        adminFirst.setName("admin1");
        adminFirst.setEmail("admin1@gmail.com");
        adminFirst.setVerified(true);
        adminFirst.setWorkspace(workspace);
        adminFirst.setRole(UserRole.WORKSPACEADMIN);
        adminFirst.setPassword(passwordEncoder.encode("admin123"));
        UserAccount returnedFirstAdmin = userAccountRepository.save(adminFirst);


        UserAccount adminSecond = new UserAccount();
        adminSecond.setName("admin2");
        adminSecond.setEmail("admin2@gmail.com");
        adminSecond.setVerified(true);
        adminSecond.setWorkspace(workspace);
        adminSecond.setRole(UserRole.WORKSPACEADMIN);
        adminSecond.setPassword(passwordEncoder.encode("admin123"));
        UserAccount returnedSecondAdmin= userAccountRepository.save(adminSecond);
        MvcResult result =  mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content("""
               {
                "email":"admin1@gmail.com",
                "password":"admin123"
               }
               
                """)).andExpect(status().isOk()).andReturn();
        String jsonFirstAdminResponse = result.getResponse().getContentAsString();

        MvcResult resultAdmin =  mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content("""
               {
                "email":"admin2@gmail.com",
                "password":"admin123"
               }
               
                """)).andExpect(status().isOk()).andReturn();


            mockMvc.perform(delete("/api/workspaces/{workspaceId}/users/{userId}",returnedWorkspace.getId(),returnedSecondAdmin.getId()).header("Authorization","Bearer " + jsonFirstAdminResponse)).andExpect(status().is(409));



    }
    @Test
    void platformAdminCanManageWorkspaces() throws Exception
    {
        Workspace workspace = new Workspace();
        workspace.setName("workspace1");
        workspace.setcompanyEmail("email@email.com");
        workspace.setCountry("morocco");
        workspace.setCompanyName("capgemini");
        Workspace returnedWorkspace =  workspaceRepository.save(workspace);

        UserAccount adminFirst = new UserAccount();
        adminFirst.setName("admin1");
        adminFirst.setEmail("admin1@gmail.com");
        adminFirst.setVerified(true);

        adminFirst.setRole(UserRole.PLATFORMADMIN);
        adminFirst.setPassword(passwordEncoder.encode("admin123"));
        UserAccount returnedFirstAdmin = userAccountRepository.save(adminFirst);


        MvcResult result =  mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content("""
               {
                "email":"admin1@gmail.com",
                "password":"admin123"
               }
               
                """)).andExpect(status().isOk()).andReturn();
        String jsonFirstAdminResponse = result.getResponse().getContentAsString();



        mockMvc.perform(put("/api/workspaces/{workspaceId}",returnedWorkspace.getId()).header("Authorization","Bearer " + jsonFirstAdminResponse).content("""
                    {
                      "name": "updated-workspace",
                      "companyName": "updated-company",
                      "companyEmail": "updated@email.com",
                      "country": "morocco"
                    }
                    """).contentType(MediaType.APPLICATION_JSON)).andExpect(status().isOk());

    }
    @Test
    void nonPlatformAdminCannotManageWorkspaces() throws Exception
    {
        Workspace workspace = new Workspace();
        workspace.setName("workspace1");
        workspace.setcompanyEmail("email@email.com");
        workspace.setCountry("morocco");
        workspace.setCompanyName("capgemini");
        Workspace returnedWorkspace =  workspaceRepository.save(workspace);

        UserAccount adminFirst = new UserAccount();
        adminFirst.setName("admin1");
        adminFirst.setEmail("admin1@gmail.com");
        adminFirst.setVerified(true);

        adminFirst.setRole(UserRole.WORKSPACEADMIN);
        adminFirst.setPassword(passwordEncoder.encode("admin123"));
        UserAccount returnedFirstAdmin = userAccountRepository.save(adminFirst);


        MvcResult result =  mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content("""
               {
                "email":"admin1@gmail.com",
                "password":"admin123"
               }
               
                """)).andExpect(status().isOk()).andReturn();
        String jsonFirstAdminResponse = result.getResponse().getContentAsString();



        mockMvc.perform(put("/api/workspaces/{workspaceId}",returnedWorkspace.getId()).header("Authorization","Bearer " + jsonFirstAdminResponse).content("""
            {
              "name": "updated-workspace",
              "companyName": "capgemini",
              "companyEmail": "email@email.com",
              "country": "morocco"
            }
            """).contentType(MediaType.APPLICATION_JSON)).andExpect(status().isForbidden());

    }
    @Test
    void unauthenticatedUserCannotAccessProtectedWorkspaceEndpoint() throws Exception
    {
        Workspace workspace = new Workspace();
        workspace.setName("workspace1");
        workspace.setcompanyEmail("email@email.com");
        workspace.setCountry("morocco");
        workspace.setCompanyName("capgemini");
        Workspace returnedWorkspace =  workspaceRepository.save(workspace);

        UserAccount user = new UserAccount();
        user.setName("user");
        user.setEmail("yassine@gmail.com");
        user.setVerified(true);
        user.setRole(UserRole.EMPLOYEE);
        user.setPassword(passwordEncoder.encode("yassine123"));



        mockMvc.perform(put("/api/workspaces/{workspaceId}/",returnedWorkspace.getId()).header("Authorization","Bearer " + "token")).andExpect(status().is(401));

    }
}
