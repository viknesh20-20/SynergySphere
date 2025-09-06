package com.synergysphere.infrastructure.persistence.adapters;

import com.synergysphere.application.ports.ProjectRepository;
import com.synergysphere.domain.collaboration.Project;
import com.synergysphere.infrastructure.persistence.repositories.JpaProjectRepository;
import com.synergysphere.infrastructure.persistence.mappers.ProjectMapper;
import com.synergysphere.infrastructure.persistence.entities.ProjectEntity;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
public class ProjectRepositoryImpl implements ProjectRepository {

    private final JpaProjectRepository jpaProjectRepository;
    private final ProjectMapper projectMapper;

    public ProjectRepositoryImpl(JpaProjectRepository jpaProjectRepository, ProjectMapper projectMapper) {
        this.jpaProjectRepository = jpaProjectRepository;
        this.projectMapper = projectMapper;
    }

    @Override
    public Project save(Project project) {
        ProjectEntity entity = projectMapper.toEntity(project);
        ProjectEntity savedEntity = jpaProjectRepository.save(entity);
        return projectMapper.toDomain(savedEntity);
    }

    @Override
    public Optional<Project> findById(UUID id) {
        return jpaProjectRepository.findById(id)
            .map(projectMapper::toDomain);
    }

    @Override
    public List<Project> findByTeamId(UUID teamId) {
        return jpaProjectRepository.findByTeamId(teamId).stream()
            .map(projectMapper::toDomain)
            .collect(Collectors.toList());
    }

    @Override
    public List<Project> findByOwnerId(UUID ownerId) {
        return jpaProjectRepository.findByOwnerId(ownerId).stream()
            .map(projectMapper::toDomain)
            .collect(Collectors.toList());
    }

    @Override
    public void delete(Project project) {
        if (project.getId() != null) {
            jpaProjectRepository.deleteById(project.getId());
        }
    }
}
