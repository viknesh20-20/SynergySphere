package com.synergysphere.domain.collaboration.events;

import com.synergysphere.domain.shared.DomainEvent;
import com.synergysphere.domain.collaboration.TeamRole;

import java.util.UUID;

/**
 * Domain event fired when an invitation is accepted
 */
public class InvitationAcceptedEvent extends DomainEvent {
    private final UUID invitationId;
    private final UUID acceptingUserId;
    private final UUID teamId;
    private final TeamRole role;

    public InvitationAcceptedEvent(UUID invitationId, UUID acceptingUserId, UUID teamId, TeamRole role) {
        super(invitationId);
        this.invitationId = invitationId;
        this.acceptingUserId = acceptingUserId;
        this.teamId = teamId;
        this.role = role;
    }

    public UUID getInvitationId() { return invitationId; }
    public UUID getAcceptingUserId() { return acceptingUserId; }
    public UUID getTeamId() { return teamId; }
    public TeamRole getRole() { return role; }

    @Override
    public String toString() {
        return "InvitationAcceptedEvent{" +
                "invitationId=" + invitationId +
                ", acceptingUserId=" + acceptingUserId +
                ", teamId=" + teamId +
                ", role=" + role +
                ", occurredOn=" + getOccurredOn() +
                '}';
    }
}
