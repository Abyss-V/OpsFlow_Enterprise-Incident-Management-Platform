package com.opsflow.backend.workspace;


import com.opsflow.backend.exception.NotFoundException;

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

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(WorkspacesController.class)
public class WorkspaceControllerTest {
    @Autowired
    MockMvc mockMvc;
    @MockitoBean
    WorkspacesService workspacesService;
    @Test
    void createWorkspace_invalidRequest_returns400() throws Exception {
        Authentication authentication = new UsernamePasswordAuthenticationToken("email@email.com",null,
                List.of(new SimpleGrantedAuthority("ROLE_" + "PLATFORMADMIN")));
        SecurityContextHolder.getContext().setAuthentication(authentication);
        mockMvc.perform(post("/api/workspaces").content("""
                {}""").contentType(MediaType.APPLICATION_JSON)).andExpect(status().is(400)).andExpect(jsonPath("$.status").value(400)).andExpect(jsonPath("$.detail").value("Request Validation Error"));

    }
    @Test
    void workspaceNotFound_returns404() throws Exception {
        when(workspacesService.editWorkspace(any(),any())).thenThrow(NotFoundException.class);
        Authentication authentication = new UsernamePasswordAuthenticationToken("email@email.com",null,
                List.of(new SimpleGrantedAuthority("ROLE_" + "PLATFORMADMIN")));
        SecurityContextHolder.getContext().setAuthentication(authentication);
        mockMvc.perform(put("/api/workspaces/{workspaceId}", UUID.randomUUID()).content("""
                  {
              "name": "updated-workspace",
              "companyName": "capgemini",
              "companyEmail": "email@email.com",
              "country": "morocco"
            }""").contentType(MediaType.APPLICATION_JSON)).andExpect(status().is(404));

    }
}
