package com.opsflow.backend.workspace;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface WorkspaceRepository
        extends JpaRepository<Workspace, UUID> {
    public Optional<Workspace> findByName(String name);
    Optional<Workspace> findByCompanyName(String companyName);

    Optional<Workspace> findByCompanyEmail(String companyEmail);

}