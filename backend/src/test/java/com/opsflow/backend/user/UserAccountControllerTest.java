package com.opsflow.backend.user;


import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.UUID;


import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
@WebMvcTest(UserAccountController.class)
public class UserAccountControllerTest {
    @Autowired
    MockMvc mockMvc;
    @MockitoBean
    UserAccountService userAccountService;
    @Test
    void editUser() throws Exception {
        String name = "a".repeat(256);
        String payload = String.format("{\"name\":\"%s\"}",name);
        Authentication authentication = new UsernamePasswordAuthenticationToken("email@email.com",null,
                List.of(new SimpleGrantedAuthority("ROLE_" + "WORKSPACEADMIN")));
        SecurityContextHolder.getContext().setAuthentication(authentication);
        mockMvc.perform(put("/api/users/{userId}", UUID.randomUUID()).content(payload).contentType(MediaType.APPLICATION_JSON)).andExpect(status().is(400)).andExpect(jsonPath("$.status").value(400)).andExpect(jsonPath("$.detail").value("Request Validation Error"));
    }
    @Test
    void editUserPrivileged() throws Exception {
        String name = "a".repeat(256);
        String payload = String.format("{\"newTeamName\":\"%s\"}",name);
        Authentication authentication = new UsernamePasswordAuthenticationToken("email@email.com",null,
                List.of(new SimpleGrantedAuthority("ROLE_" + "WORKSPACEADMIN")));
        SecurityContextHolder.getContext().setAuthentication(authentication);
        mockMvc.perform(put("/api/workspaces/{workspaceId}/users/{userId}", UUID.randomUUID(),UUID.randomUUID()).content(payload).contentType(MediaType.APPLICATION_JSON)).andExpect(status().is(400)).andExpect(jsonPath("$.status").value(400)).andExpect(jsonPath("$.detail").value("Request Validation Error"));
    }
}
