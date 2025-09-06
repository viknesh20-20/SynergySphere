package com.synergysphere.domain.collaboration.events;

import com.synergysphere.domain.shared.DomainEvent;

import java.util.UUID;

/**
 * Domain event fired when an invitation link is deactivated
 */
public class InvitationLinkDeactivatedEvent extends DomainEvent {
    private final UUID invitationLinkId;
    private final UUID teamId;

    public InvitationLinkDeactivatedEvent(UUID invitationLinkId, UUID teamId) {
        super(invitationLinkId);
        this.invitationLinkId = invitationLinkId;
        this.teamId = teamId;
    }

    public UUID getInvitationLinkId() { return invitationLinkId; }
    public UUID getTeamId() { return teamId; }

    @Override
    public String toString() {
        return "InvitationLinkDeactivatedEvent{" +
                "invitationLinkId=" + invitationLinkId +
                ", teamId=" + teamId +
                ", occurredOn=" + getOccurredOn() +
                '}';
    }
}
