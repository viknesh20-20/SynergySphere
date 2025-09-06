package com.synergysphere.application.usecases.collaboration;

import com.synergysphere.application.ports.TeamRepository;
import com.synergysphere.application.ports.UserRepository;
import com.synergysphere.domain.collaboration.Team;
import com.synergysphere.domain.identity.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Use case for creating a team
 */
@Service
@Transactional
public class CreateTeamUseCase {
    
    private final TeamRepository teamRepository;
    private final UserRepository userRepository;

    public CreateTeamUseCase(TeamRepository teamRepository, UserRepository userRepository) {
        this.teamRepository = teamRepository;
        this.userRepository = userRepository;
    }

    public CreateTeamResult execute(CreateTeamCommand command) {
        // Verify owner exists
        User owner = userRepository.findById(command.ownerId())
            .orElseThrow(() -> new IllegalArgumentException("Owner not found: " + command.ownerId()));

        // Create team
        Team team = new Team(
            command.name(),
            command.description(),
            command.ownerId()
        );

        // Save team
        Team savedTeam = teamRepository.save(team);

        return new CreateTeamResult(
            savedTeam.getId(),
            savedTeam.getName(),
            savedTeam.getDescription(),
            savedTeam.getOwnerId(),
            savedTeam.isActive()
        );
    }

    public record CreateTeamCommand(
        String name,
        String description,
        UUID ownerId
    ) {}

    public record CreateTeamResult(
        UUID teamId,
        String name,
        String description,
        UUID ownerId,
        boolean isActive
    ) {}
}
