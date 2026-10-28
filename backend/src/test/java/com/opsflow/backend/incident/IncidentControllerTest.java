package com.opsflow.backend.incident;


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

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
@WebMvcTest(IncidentController.class)
public class IncidentControllerTest {
    @Autowired
    MockMvc mockMvc;
    @MockitoBean
    IncidentService incidentService;
    @Test
    void createIncident() throws Exception {
        Authentication authentication = new UsernamePasswordAuthenticationToken("email@email.com",null,
                List.of(new SimpleGrantedAuthority("ROLE_" + "WORKSPACEADMIN")));
        SecurityContextHolder.getContext().setAuthentication(authentication);
        mockMvc.perform(post("/api/workspaces/{workspaceId}/incidents", UUID.randomUUID()).content("""
                {}""").contentType(MediaType.APPLICATION_JSON)).andExpect(status().is(400)).andExpect(jsonPath("$.status").value(400)).andExpect(jsonPath("$.detail").value("Request Validation Error"));
    }
    @Test
    void editIncident() throws Exception {
        String name = "a".repeat(256);
        String payload = String.format("{\"title\":\"%s\"}",name);
        Authentication authentication = new UsernamePasswordAuthenticationToken("email@email.com",null,
                List.of(new SimpleGrantedAuthority("ROLE_" + "WORKSPACEADMIN")));
        SecurityContextHolder.getContext().setAuthentication(authentication);
        mockMvc.perform(put("/api/workspaces/{workspaceId}/incidents/{incidentId}",
                UUID.randomUUID(), UUID.randomUUID()).content(payload).contentType(MediaType.APPLICATION_JSON)).andExpect(status().is(400)).andExpect(jsonPath("$.status").value(400)).andExpect(jsonPath("$.detail").value("Request Validation Error"));
    }
}
