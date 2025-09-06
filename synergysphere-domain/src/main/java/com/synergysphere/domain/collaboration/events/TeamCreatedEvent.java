package com.synergysphere.domain.collaboration.events;

import com.synergysphere.domain.shared.DomainEvent;

import java.util.UUID;

/**
 * Domain event fired when a team is created
 */
public class TeamCreatedEvent extends DomainEvent {
    private final String teamName;
    private final UUID ownerId;

    public TeamCreatedEvent(UUID teamId, String teamName, UUID ownerId) {
        super(teamId);
        this.teamName = teamName;
        this.ownerId = ownerId;
    }

    public String getTeamName() {
        return teamName;
    }

    public UUID getOwnerId() {
        return ownerId;
    }
}
