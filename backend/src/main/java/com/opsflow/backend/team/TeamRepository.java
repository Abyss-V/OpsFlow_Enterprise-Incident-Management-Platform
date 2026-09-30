package com.opsflow.backend.team;

import com.opsflow.backend.workspace.Workspace;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TeamRepository extends JpaRepository<Team, UUID> {
    public Optional<Team> findByIdAndWorkspace(UUID teamId,Workspace workspace);
    public Optional<Team> findByName(String name);
    public List<Team> findByWorkspace(Workspace workspace);
    public Optional<Team> findByNameAndWorkspace(String name,Workspace workspace);

}
