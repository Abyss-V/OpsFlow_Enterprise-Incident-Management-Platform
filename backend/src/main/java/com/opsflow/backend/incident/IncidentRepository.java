package com.opsflow.backend.incident;

import com.opsflow.backend.service.OperationalService;
import com.opsflow.backend.team.Team;
import com.opsflow.backend.user.UserAccount;
import com.opsflow.backend.workspace.Workspace;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.security.core.parameters.P;


import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;


public interface IncidentRepository extends JpaRepository<Incident, UUID> {
    public Boolean existsByassignedTeam(Team team);
    public Optional<Incident> findByService(OperationalService service);
    boolean existsByService(OperationalService service);
    public Optional<List<Incident>> findByWorkspace(Workspace workspace);
    public Optional<Incident> findByIdAndWorkspace(UUID incidentId,Workspace workspace);
    public List<Incident> findByOwner(UserAccount userAccount);
    public List<Incident> findByReporter(UserAccount userAccount);
    public Boolean existsByReporter(UserAccount userAccount);
    @Query(value= """
    SELECT * FROM incidents WHERE workspace_id = :workspaceId AND reporter_id = :userId
    ORDER BY created_at DESC, id DESC
    LIMIT :limit
""",nativeQuery = true)
    List<Incident> findUserFirstPage(@Param("workspaceId") UUID workspaceId,@Param("userId") UUID userId, @Param("limit") int limit);
    @Query(value= """
    SELECT * FROM incidents WHERE workspace_id = :workspaceId AND reporter_id = :userId
    AND (created_at < :createdAt OR (created_at = :createdAt and id < :incidentId ))
    ORDER BY created_at DESC, id DESC
    LIMIT :limit
""",nativeQuery = true)
    List<Incident> findUserNextPage(@Param("workspaceId") UUID workspaceId,@Param("userId") UUID userId, @Param("createdAt") Instant createdAt,@Param("incidentId") UUID incidentId, @Param("limit") int limit);
    @Query(value= """
    SELECT * FROM incidents WHERE workspace_id = :workspaceId
    ORDER BY created_at DESC, id DESC
    LIMIT :limit
""",nativeQuery = true)
    List<Incident> findFirstPage(@Param("workspaceId") UUID workspaceId, @Param("limit") int limit);
    @Query(value= """
    SELECT * FROM incidents WHERE workspace_id = :workspaceId
    AND (created_at < :createdAt OR (created_at = :createdAt and id < :incidentId ))
    ORDER BY created_at DESC, id DESC
    LIMIT :limit
""",nativeQuery = true)
    List<Incident> findNextPage(@Param("workspaceId") UUID workspaceId, @Param("createdAt") Instant createdAt,@Param("incidentId") UUID incidentId, @Param("limit") int limit);
    @Modifying(flushAutomatically = true,clearAutomatically = true)
    @Query("""
UPDATE Incident i  SET i.owner = :owner, i.status = :newStatus, i.version = i.version + 1 WHERE i.id = :incidentId
AND i.workspace = :workspace AND i.owner IS NULL AND i.status = :expectedStatus
AND i.assignedTeam = :team
""")
int claimIncident(@Param("incidentId") UUID incidentId,@Param("workspace") Workspace workspace,@Param("team") Team team,@Param("owner") UserAccount owner,@Param("expectedStatus") Status expectedStatus,@Param("newStatus") Status newStatus);
    Boolean existsByIdAndWorkspace(UUID incidentId,Workspace workspace);
    List<Incident> findAllByService(OperationalService service);
}
