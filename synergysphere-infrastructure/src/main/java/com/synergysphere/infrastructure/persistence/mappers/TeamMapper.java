package com.synergysphere.infrastructure.persistence.mappers;

import com.synergysphere.domain.collaboration.Team;
import com.synergysphere.domain.collaboration.TeamMember;
import com.synergysphere.infrastructure.persistence.entities.TeamEntity;
import com.synergysphere.infrastructure.persistence.entities.TeamMemberEntity;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.stream.Collectors;

/**
 * Mapper between Team domain model and TeamEntity
 */
@Component
public class TeamMapper {

    public TeamEntity toEntity(Team team) {
        TeamEntity entity = new TeamEntity(
            team.getId(),
            team.getName(),
            team.getDescription(),
            team.getOwnerId()
        );
        
        entity.setIsActive(team.isActive());
        entity.setCreatedAt(team.getCreatedAt());
        entity.setUpdatedAt(team.getUpdatedAt());
        entity.setVersion(team.getVersion());
        
        // Map members
        Set<TeamMemberEntity> memberEntities = team.getMembers().stream()
            .map(member -> toMemberEntity(member, entity))
            .collect(Collectors.toSet());
        entity.setMembers(memberEntities);
        
        return entity;
    }

    public Team toDomain(TeamEntity entity) {
        Team team = new Team(
            entity.getId(),
            entity.getName(),
            entity.getDescription(),
            entity.getOwnerId(),
            entity.getIsActive() != null ? entity.getIsActive() : true
        );

        // Map members
        Set<TeamMember> members = entity.getMembers().stream()
            .map(this::toMemberDomain)
            .collect(Collectors.toSet());

        // Add members to team (this would require a method in Team to set members)
        // For now, we'll assume the Team constructor handles the owner as admin

        return team;
    }

    private TeamMemberEntity toMemberEntity(TeamMember member, TeamEntity team) {
        return new TeamMemberEntity(
            member.getId(),
            member.getUserId(),
            team,
            member.getRole(),
            member.getJoinedAt()
        );
    }

    private TeamMember toMemberDomain(TeamMemberEntity entity) {
        return new TeamMember(
            entity.getUserId(),
            entity.getRole()
        );
    }
}
