package com.opsflow.backend.incident;

import com.opsflow.backend.service.OperationalService;
import com.opsflow.backend.team.Team;
import com.opsflow.backend.user.UserAccount;
import com.opsflow.backend.workspace.Workspace;
import org.springframework.data.jpa.repository.JpaRepository;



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
}
