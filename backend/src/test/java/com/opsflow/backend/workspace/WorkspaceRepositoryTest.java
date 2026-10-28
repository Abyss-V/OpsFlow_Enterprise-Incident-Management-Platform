package com.opsflow.backend.workspace;

import com.opsflow.backend.user.UserAccount;
import com.opsflow.backend.user.UserAccountRepository;
import com.opsflow.backend.user.UserRole;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;


import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
@Testcontainers
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)

public class WorkspaceRepositoryTest {
    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:16");
    @Autowired
    WorkspaceRepository workspaceRepository;
    @Autowired
    UserAccountRepository userAccountRepository;


    @Test
    void findByIdAndWorkspace_doesNotReturnUserFromDifferentWorkspace() throws  Exception
    {
        Workspace workspaceFirst = new Workspace();
        workspaceFirst.setName("workspace1");
        workspaceFirst.setCompanyName("capegemini");
        workspaceFirst.setCountry("morocco");
        workspaceFirst.setcompanyEmail("email1@email.com");

        Workspace workspaceSecond = new Workspace();
        workspaceSecond.setName("workspace2");
        workspaceSecond.setCompanyName("BCG");
        workspaceSecond.setCountry("morocco");
        workspaceSecond.setcompanyEmail("email2@email.com");


        workspaceRepository.save(workspaceFirst);
        workspaceRepository.save(workspaceSecond);
        UserAccount user = new UserAccount();
        user.setName("user");
        user.setWorkspace(workspaceFirst);
        user.setEmail("repository-test-1@example.com");
        user.setVerified(true);
        user.setRole(UserRole.EMPLOYEE);
        user.setPassword("password123");
         UserAccount returnedUser = userAccountRepository.save(user);
        assertTrue(userAccountRepository.findByIdAndWorkspace(returnedUser.getId(),workspaceSecond).isEmpty());

    }
    @Test
    void findByIdAndWorkspace_returnsUserFromCorrectWorkspace() throws  Exception
    {
        Workspace workspace = new Workspace();
        workspace.setName("workspace1");
        workspace.setCompanyName("capegemini");
        workspace.setCountry("morocco");
        workspace.setcompanyEmail("email1@email.com");


        workspaceRepository.save(workspace);

        UserAccount user = new UserAccount();
        user.setName("user");
        user.setWorkspace(workspace);
        user.setEmail("yassine@email.com");
        user.setVerified(true);
        user.setRole(UserRole.EMPLOYEE);
        user.setPassword("password123");
        UserAccount returnedUser = userAccountRepository.save(user);
        assertTrue(userAccountRepository.findByIdAndWorkspace(returnedUser.getId(),workspace).isPresent());
    }
}
