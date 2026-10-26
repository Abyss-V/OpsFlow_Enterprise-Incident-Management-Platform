package com.opsflow.backend.team;

import com.opsflow.backend.user.UserAccount;
import com.opsflow.backend.user.UserResponse;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import java.util.UUID;
@CrossOrigin(origins = "http://localhost:5173")
@RestController
@RequestMapping("/api/workspaces")
public class TeamController {
    private TeamService teamService;

    public TeamController(TeamService teamService) {
        this.teamService = teamService;
    }


    @PostMapping("{workspaceId}/teams")
    @ResponseStatus(HttpStatus.CREATED)
    public TeamResponse CreateTeam(@PathVariable UUID workspaceId, @Valid @RequestBody CreateTeamRequest createTeamRequest)
    {
        Team team = teamService.createTeam(workspaceId,createTeamRequest);
        return new TeamResponse(team.getId(),team.getWorkspace().getId(),team.getName(),team.getService()!=null?team.getService().getId():null,team.getCreatedAt());

    }
    @GetMapping("{workspaceId}/teams")
    public List<TeamResponse> getTeams(@PathVariable UUID workspaceId)
    {
        List<Team> teams = teamService.getTeams(workspaceId);
        return teams.stream().map((team)->new TeamResponse(team.getId(),team.getWorkspace().getId(),team.getName(),team.getService()!=null?team.getService().getId():null,team.getCreatedAt())).toList();

    }
    @GetMapping("{workspaceId}/teams/{teamId}")
    public TeamResponse getTeam(@PathVariable UUID workspaceId,@PathVariable UUID teamId)
    {
        Team team = teamService.getTeam(workspaceId,teamId);
        return new TeamResponse(team.getId(),team.getWorkspace().getId(),team.getName(),team.getService()!=null?team.getService().getId():null,team.getCreatedAt());

    }
    @PutMapping("{workspaceId}/teams/{teamId}")
    public TeamResponse editTeam(@PathVariable UUID workspaceId,@PathVariable UUID teamId,@Valid @RequestBody EditTeamRequest editTeamRequest)
    {
        Team team = teamService.editTeam(workspaceId,teamId,editTeamRequest);
        return new TeamResponse(team.getId(),team.getWorkspace().getId(),team.getName(),team.getService()!=null?team.getService().getId():null,team.getCreatedAt());

    }
    @DeleteMapping("{workspaceId}/teams/{teamId}")
    public ResponseEntity removeTeam(@PathVariable UUID workspaceId, @PathVariable UUID teamId)
    {
        Boolean removed = teamService.removeTeam(workspaceId,teamId);
        if (removed)
        {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
    @PostMapping("{workspaceId}/teams/{teamId}/users")
    public UserResponse addUserToTeam(@PathVariable UUID workspaceId, @PathVariable UUID teamId, @RequestBody String email)
    {
        UserAccount user = teamService.addUserToTeam(workspaceId,teamId,email);
        return new UserResponse(user.getId(),user.getName(),user.getWorkspace()!=null?user.getWorkspace().getId():null,user.getEmail(),user.getTeam()!=null?user.getTeam().getId():null,user.getRole(),user.getVerified(),user.getCreatedAt());

    }
    @PutMapping("{workspaceId}/teams/{teamId}/users/{userId}")
    public UserResponse editTeamUser(@PathVariable UUID workspaceId, @PathVariable  UUID teamId,@PathVariable UUID userId,@Valid @RequestBody EditTeamUserRequest editTeamUserRequest)
    {
        UserAccount user =  teamService.editTeamUser(workspaceId,teamId,userId,editTeamUserRequest);
        return new UserResponse(user.getId(),user.getName(),user.getWorkspace()!=null?user.getWorkspace().getId():null,user.getEmail(),user.getTeam()!=null?user.getTeam().getId():null,user.getRole(),user.getVerified(),user.getCreatedAt());
    }
    @DeleteMapping("{workspaceId}/teams/{teamId}/users/{userId}")
    public UserResponse kickTeamUser(@PathVariable UUID workspaceId, @PathVariable  UUID teamId,@PathVariable UUID userId)
    {
        UserAccount user =  teamService.kickfromteam(workspaceId,teamId,userId);
        return new UserResponse(user.getId(),user.getName(),user.getWorkspace()!=null?user.getWorkspace().getId():null,user.getEmail(),user.getTeam()!=null?user.getTeam().getId():null,user.getRole(),user.getVerified(),user.getCreatedAt());
    }
}
