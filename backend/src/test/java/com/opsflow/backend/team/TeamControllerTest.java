package com.opsflow.backend.team;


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

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TeamController.class)
public class TeamControllerTest {
    @Autowired
    MockMvc mockMvc;
    @MockitoBean
    TeamService teamService;
    @Test
    void createTeam() throws Exception {
        Authentication authentication = new UsernamePasswordAuthenticationToken("email@email.com",null,
                List.of(new SimpleGrantedAuthority("ROLE_" + "WORKSPACEADMIN")));
        SecurityContextHolder.getContext().setAuthentication(authentication);
        mockMvc.perform(post("/api/workspaces/{workspaceId}/teams", UUID.randomUUID()).content("""
                {}""").contentType(MediaType.APPLICATION_JSON)).andExpect(status().is(400)).andExpect(jsonPath("$.status").value(400)).andExpect(jsonPath("$.detail").value("Request Validation Error"));
    }
    @Test
    void editTeam() throws Exception {
        String name = "a".repeat(256);
        String payload = String.format("{\"teamName\":\"%s\"}",name);
        Authentication authentication = new UsernamePasswordAuthenticationToken("email@email.com",null,
                List.of(new SimpleGrantedAuthority("ROLE_" + "WORKSPACEADMIN")));
        SecurityContextHolder.getContext().setAuthentication(authentication);
        mockMvc.perform(put("/api/workspaces/{workspaceId}/teams/{teamId}", UUID.randomUUID(),UUID.randomUUID()).content(payload).contentType(MediaType.APPLICATION_JSON)).andExpect(status().is(400)).andExpect(jsonPath("$.status").value(400)).andExpect(jsonPath("$.detail").value("Request Validation Error"));
    }
    @Test
    void editTeamUser() throws Exception {
        String name = "a".repeat(256);
        String payload = String.format("{\"teamName\":\"%s\"}",name);
        Authentication authentication = new UsernamePasswordAuthenticationToken("email@email.com",null,
                List.of(new SimpleGrantedAuthority("ROLE_" + "WORKSPACEADMIN")));
        SecurityContextHolder.getContext().setAuthentication(authentication);
        mockMvc.perform(put("/api/workspaces/{workspaceId}/teams/{teamId}/users/{userId}", UUID.randomUUID(),UUID.randomUUID(),UUID.randomUUID()).content(payload).contentType(MediaType.APPLICATION_JSON)).andExpect(status().is(400)).andExpect(jsonPath("$.status").value(400)).andExpect(jsonPath("$.detail").value("Request Validation Error"));
    }


}
