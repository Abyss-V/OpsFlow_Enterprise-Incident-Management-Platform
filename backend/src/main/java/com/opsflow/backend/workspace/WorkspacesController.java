package com.opsflow.backend.workspace;


import com.opsflow.backend.team.*;
import com.opsflow.backend.user.UserAccount;
import com.opsflow.backend.user.UserResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@CrossOrigin
@RequestMapping("/api/workspaces")
public class WorkspacesController {
    private WorkspacesService workspaceservice;


    public WorkspacesController(WorkspacesService workspaceservice) {
        this.workspaceservice = workspaceservice;
    }
    @GetMapping
    private List<WorkspaceResponse> getWorkspaces()
    {
        return workspaceservice.getWorkspaces().stream().map(workspace -> new WorkspaceResponse(workspace.getId(),workspace.getName(), workspace.getCompanyName(),workspace.getcompanyEmail(),workspace.getCountry())).toList();
    }
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    private WorkspaceResponse createWorkspace(@Valid @RequestBody CreateWorkspaceRequest createWorkspaceRequest)
    {
        Workspace workspace = workspaceservice.createWorkspace(createWorkspaceRequest);
        return new WorkspaceResponse(workspace.getId(),workspace.getName(), workspace.getCompanyName(),workspace.getcompanyEmail(),workspace.getCountry());

    }
    @DeleteMapping("{workspaceId}")
    private ResponseEntity deleteWorkspace(@PathVariable UUID workspaceId)
    {
        Boolean removed = workspaceservice.removeWorkspace(workspaceId);
        if (removed)
        {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();

    }
    @PutMapping("{workspaceId}")
    private WorkspaceResponse editWorkspace(@PathVariable UUID workspaceId ,@Valid @RequestBody EditWorkspacePrivilegedRequest editWorkspaceRequest)
    {
        Workspace workspace = workspaceservice.editWorkspace(workspaceId,editWorkspaceRequest);
        return new WorkspaceResponse(workspace.getId(),workspace.getName(), workspace.getCompanyName(),workspace.getcompanyEmail(),workspace.getCountry());

    }
    @PutMapping("{workspaceId}/join")
    private UserResponse editWorkspace(@PathVariable UUID workspaceId)
    {
        UserAccount user = workspaceservice.joinWorkspace(workspaceId);
        return new UserResponse(user.getId(),user.getName(),user.getWorkspace()!=null?user.getWorkspace().getId():null,user.getEmail(),user.getTeam()!=null?user.getTeam().getId():null,user.getRole(),user.getVerified());

    }
    @DeleteMapping("{workspaceId}/users/{userId}")
    public UserResponse kickFromWorkspace(@PathVariable UUID workspaceId,@PathVariable UUID userId)
    {
        UserAccount user = workspaceservice.kickFromWorkspace(workspaceId,userId);
        return new UserResponse(user.getId(),user.getName(),user.getWorkspace()!=null?user.getWorkspace().getId():null,user.getEmail(),user.getTeam()!=null?user.getTeam().getId():null,user.getRole(),user.getVerified());

    }
    @PutMapping("{workspaceId}/users/{userId}/verify")
    public UserResponse verifyWorkspace(@PathVariable UUID workspaceId,@PathVariable UUID userId)
    {
        UserAccount user = workspaceservice.verifyWorkspace(workspaceId,userId);
        return new UserResponse(user.getId(),user.getName(),user.getWorkspace()!=null?user.getWorkspace().getId():null,user.getEmail(),user.getTeam()!=null?user.getTeam().getId():null,user.getRole(),user.getVerified());

    }



}
