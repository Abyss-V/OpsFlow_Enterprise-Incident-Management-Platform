package com.opsflow.backend.user;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@CrossOrigin(origins = "http://localhost:5173")
@RestController

public class UserAccountController {
    private UserAccountService userAccountService;

    public UserAccountController(UserAccountService userAccountService) {
        this.userAccountService = userAccountService;
    }
    @GetMapping("/api/users/roles")
    public UserRole[] getRoles()
    {
        return userAccountService.getRoles();
    }

    @GetMapping("/api/workspaces/{workspaceId}/users/{userId}")
    public UserResponse getProfile(@PathVariable UUID workspaceId,@PathVariable UUID userId)
    {
        UserAccount user = userAccountService.getProfile(workspaceId,userId);
        return new UserResponse(user.getId(),user.getName(),user.getWorkspace()!=null?user.getWorkspace().getId():null,user.getEmail(),user.getTeam()!=null?user.getTeam().getId():null,user.getRole(),user.getVerified(),user.getCreatedAt());

    }
    @GetMapping("/api/users/profile")
    public UserResponse getPlatformProfile()
    {
        UserAccount user = userAccountService.getPlatformProfile();
        return new UserResponse(user.getId(),user.getName(),user.getWorkspace()!=null?user.getWorkspace().getId():null,user.getEmail(),user.getTeam()!=null?user.getTeam().getId():null,user.getRole(),user.getVerified(),user.getCreatedAt());

    }
    @GetMapping("/api/users/{userId}")
    public UserResponse getProfilePrivileged(@PathVariable UUID userId)
    {
        UserAccount user = userAccountService.getProfilePrivileged(userId);
        return new UserResponse(user.getId(),user.getName(),user.getWorkspace()!=null?user.getWorkspace().getId():null,user.getEmail(),user.getTeam()!=null?user.getTeam().getId():null,user.getRole(),user.getVerified(),user.getCreatedAt());

    }
    @PutMapping("/api/users/{userId}")
    public UserResponse editProfile(@PathVariable UUID userId,@Valid @RequestBody  EditUserRequest editUserRequest)
    {
        UserAccount user = userAccountService.editProfile(userId,editUserRequest);
        return new UserResponse(user.getId(),user.getName(),user.getWorkspace()!=null?user.getWorkspace().getId():null,user.getEmail(),user.getTeam()!=null?user.getTeam().getId():null,user.getRole(),user.getVerified(),user.getCreatedAt());

    }
    @GetMapping("/api/users")
    public List<UserResponse> getUsers()
    {
        List <UserAccount> users = userAccountService.getUsers();
        return users.stream().map(user-> new UserResponse(user.getId(),user.getName(),user.getWorkspace()!=null?user.getWorkspace().getId():null,user.getEmail(),user.getTeam()!=null?user.getTeam().getId():null,user.getRole(),user.getVerified(),user.getCreatedAt())).toList();
    }
    @PutMapping("/api/workspaces/{workspaceId}/users/{userId}")
    public UserResponse editWorkspaceUser(@PathVariable UUID workspaceId,@PathVariable  UUID userId,@Valid @RequestBody  EditUserPrivilegedRequest editUserPrivilegedRequest)
    {
        UserAccount user = userAccountService.editWorkspaceUser(workspaceId,userId,editUserPrivilegedRequest);
        return new UserResponse(user.getId(),user.getName(),user.getWorkspace()!=null?user.getWorkspace().getId():null,user.getEmail(),user.getTeam()!=null?user.getTeam().getId():null,user.getRole(),user.getVerified(),user.getCreatedAt());
    }
    @GetMapping("/api/workspaces/{workspaceId}/users")
    public List<UserResponse> getWorkspaceUsers(@PathVariable UUID workspaceId)
    {
        List <UserAccount> users = userAccountService.getWorkspaceUsers(workspaceId);
        return users.stream().map(user-> new UserResponse(user.getId(),user.getName(),user.getWorkspace()!=null?user.getWorkspace().getId():null,user.getEmail(),user.getTeam()!=null?user.getTeam().getId():null,user.getRole(),user.getVerified(),user.getCreatedAt())).toList();
    }
    @GetMapping("/api/workspaces/{workspaceId}/teams/{teamId}/users")
    public List<UserResponse> getTeamUsers(@PathVariable UUID workspaceId,@PathVariable UUID teamId)
    {
        List <UserAccount> users = userAccountService.getTeamUsers(workspaceId,teamId);
        return users.stream().map(user-> new UserResponse(user.getId(),user.getName(),user.getWorkspace()!=null?user.getWorkspace().getId():null,user.getEmail(),user.getTeam()!=null?user.getTeam().getId():null,user.getRole(),user.getVerified(),user.getCreatedAt())).toList();
    }
    @DeleteMapping("/api/users/{userId}")
    public ResponseEntity removeUser(@PathVariable UUID userId)
    {
        Boolean removed = userAccountService.removeUser(userId);
        if(removed)
        {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
    @PutMapping("/api/workspaces/{workspaceId}/users/{userId}/role")
    public UserResponse switchRole(@PathVariable UUID userId,@PathVariable UUID workspaceId,@RequestBody String role)
    {
        UserAccount user = userAccountService.editProfileRolePrivileged(userId,workspaceId,role);
        return new UserResponse(user.getId(),user.getName(),user.getWorkspace()!=null?user.getWorkspace().getId():null,user.getEmail(),user.getTeam()!=null?user.getTeam().getId():null,user.getRole(),user.getVerified(),user.getCreatedAt());

    }

}



