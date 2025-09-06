package com.synergysphere.application.ports;

import com.synergysphere.domain.collaboration.Project;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository port for Project aggregate
 */
public interface ProjectRepository {
    Project save(Project project);
    Optional<Project> findById(UUID id);
    List<Project> findByTeamId(UUID teamId);
    List<Project> findByOwnerId(UUID ownerId);
    void delete(Project project);
}
