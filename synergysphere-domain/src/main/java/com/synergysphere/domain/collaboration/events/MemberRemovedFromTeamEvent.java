package com.synergysphere.domain.collaboration.events;

import com.synergysphere.domain.shared.DomainEvent;

import java.util.UUID;

/**
 * Domain event fired when a member is removed from a team
 */
public class MemberRemovedFromTeamEvent extends DomainEvent {
    private final UUID userId;

    public MemberRemovedFromTeamEvent(UUID teamId, UUID userId) {
        super(teamId);
        this.userId = userId;
    }

    public UUID getUserId() {
        return userId;
    }
}
