package com.opsflow.backend.user;

import com.opsflow.backend.team.Team;
import com.opsflow.backend.workspace.Workspace;
import org.springframework.data.jpa.repository.JpaRepository;


import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserAccountRepository
        extends JpaRepository<UserAccount, UUID> {
        public List<UserAccount> findByTeamAndRole(Team team, UserRole role );
        public Optional<UserAccount> findByEmail(String email);
        public Optional<UserAccount> findByIdAndTeam(UUID userId,Team team);
        public Optional<UserAccount> findByIdAndWorkspace(UUID userId, Workspace workspace);
        public List<UserAccount> findByWorkspace(Workspace workspace);
        public List<UserAccount> findByTeam(Team team);
        public Optional<UserAccount> findByEmailAndWorkspace(String email,Workspace workspace);

}