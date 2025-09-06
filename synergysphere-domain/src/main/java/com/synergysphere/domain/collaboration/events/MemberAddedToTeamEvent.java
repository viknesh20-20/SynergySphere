package com.synergysphere.domain.collaboration.events;

import com.synergysphere.domain.shared.DomainEvent;
import com.synergysphere.domain.collaboration.TeamRole;

import java.util.UUID;

/**
 * Domain event fired when a member is added to a team
 */
public class MemberAddedToTeamEvent extends DomainEvent {
    private final UUID userId;
    private final TeamRole role;

    public MemberAddedToTeamEvent(UUID teamId, UUID userId, TeamRole role) {
        super(teamId);
        this.userId = userId;
        this.role = role;
    }

    public UUID getUserId() {
        return userId;
    }

    public TeamRole getRole() {
        return role;
    }
}
