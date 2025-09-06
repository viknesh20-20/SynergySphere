package com.synergysphere.application.usecases.collaboration;

import com.synergysphere.application.ports.ProjectRepository;
import com.synergysphere.application.ports.TeamRepository;
import com.synergysphere.domain.collaboration.Project;
import com.synergysphere.domain.collaboration.Team;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Use case for creating a project
 */
@Service
@Transactional
public class CreateProjectUseCase {
    
    private final ProjectRepository projectRepository;
    private final TeamRepository teamRepository;

    public CreateProjectUseCase(ProjectRepository projectRepository, TeamRepository teamRepository) {
        this.projectRepository = projectRepository;
        this.teamRepository = teamRepository;
    }

    public CreateProjectResult execute(CreateProjectCommand command) {
        // Verify team exists and user has permission
        Team team = teamRepository.findById(command.teamId())
            .orElseThrow(() -> new IllegalArgumentException("Team not found: " + command.teamId()));

        // Check if user is team member or owner
        if (!team.hasMember(command.ownerId()) && !team.isOwner(command.ownerId())) {
            throw new IllegalArgumentException("User is not a member of the team");
        }

        // Create project
        Project project = new Project(
            command.name(),
            command.description(),
            command.teamId(),
            command.ownerId(),
            command.deadline()
        );

        // Save project
        Project savedProject = projectRepository.save(project);

        return new CreateProjectResult(
            savedProject.getId(),
            savedProject.getName(),
            savedProject.getDescription(),
            savedProject.getTeamId(),
            savedProject.getOwnerId(),
            savedProject.getStatus(),
            savedProject.getDeadline()
        );
    }

    public record CreateProjectCommand(
        String name,
        String description,
        UUID teamId,
        UUID ownerId,
        LocalDateTime deadline
    ) {}

    public record CreateProjectResult(
        UUID projectId,
        String name,
        String description,
        UUID teamId,
        UUID ownerId,
        com.synergysphere.domain.collaboration.valueobjects.ProjectStatus status,
        LocalDateTime deadline
    ) {}
}
