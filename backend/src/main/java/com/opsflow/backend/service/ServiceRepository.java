package com.opsflow.backend.service;


import com.opsflow.backend.workspace.Workspace;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ServiceRepository extends JpaRepository<OperationalService, UUID> {
    public Optional<OperationalService> findByNameAndWorkspace(String name, Workspace workspace);
    public Optional<List<OperationalService>> findByWorkspace(Workspace workspace);
    public Optional<OperationalService> findByIdAndWorkspace(UUID serviceId, Workspace workspace);
}
