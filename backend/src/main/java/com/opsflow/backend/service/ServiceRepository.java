package com.opsflow.backend.service;


import com.opsflow.backend.workspace.Workspace;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ServiceRepository extends JpaRepository<OperationalService, UUID> {
    public Optional<OperationalService> findByNameAndWorkspace(String name, Workspace workspace);
    public Optional<List<OperationalService>> findByWorkspace(Workspace workspace);
    public Optional<OperationalService> findByIdAndWorkspace(UUID serviceId, Workspace workspace);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
    SELECT s FROM OperationalService s
    WHERE s.id =:serviceId
    AND s.workspace = :workspace
""")
    Optional <OperationalService> findByIdAndWorkspaceForUpdate(@Param("serviceId")UUID serviceId,@Param("workspace") Workspace workspace);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
    SELECT s FROM OperationalService s
    WHERE s.name = :name
    AND s.workspace = :workspace
""")
    Optional <OperationalService> findByNameAndWorkspaceForUpdate(@Param("name") String name,@Param("workspace") Workspace workspace);
}
