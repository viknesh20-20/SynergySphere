package com.synergysphere.infrastructure.persistence.adapters;

import com.synergysphere.application.ports.TeamRepository;
import com.synergysphere.domain.collaboration.Team;
import com.synergysphere.infrastructure.persistence.repositories.JpaTeamRepository;
import com.synergysphere.infrastructure.persistence.mappers.TeamMapper;
import com.synergysphere.infrastructure.persistence.entities.TeamEntity;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
public class TeamRepositoryImpl2 implements TeamRepository {

    private final JpaTeamRepository jpaTeamRepository;
    private final TeamMapper teamMapper;

    public TeamRepositoryImpl2(JpaTeamRepository jpaTeamRepository, TeamMapper teamMapper) {
        this.jpaTeamRepository = jpaTeamRepository;
        this.teamMapper = teamMapper;
    }

    @Override
    public Team save(Team team) {
        TeamEntity entity = teamMapper.toEntity(team);
        TeamEntity savedEntity = jpaTeamRepository.save(entity);
        return teamMapper.toDomain(savedEntity);
    }

    @Override
    public Optional<Team> findById(UUID id) {
        return jpaTeamRepository.findById(id)
            .map(teamMapper::toDomain);
    }

    @Override
    public List<Team> findByOwnerId(UUID ownerId) {
        return jpaTeamRepository.findByOwnerId(ownerId).stream()
            .map(teamMapper::toDomain)
            .collect(Collectors.toList());
    }

    @Override
    public List<Team> findByMemberUserId(UUID userId) {
        return jpaTeamRepository.findByMemberUserId(userId).stream()
            .map(teamMapper::toDomain)
            .collect(Collectors.toList());
    }

    @Override
    public void delete(Team team) {
        if (team.getId() != null) {
            jpaTeamRepository.deleteById(team.getId());
        }
    }
}
