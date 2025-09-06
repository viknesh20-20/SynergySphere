package com.synergysphere.application.ports;

import com.synergysphere.domain.collaboration.Team;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository port for Team aggregate
 */
public interface TeamRepository {
    Team save(Team team);
    Optional<Team> findById(UUID id);
    List<Team> findByOwnerId(UUID ownerId);
    List<Team> findByMemberUserId(UUID userId);
    void delete(Team team);
}
