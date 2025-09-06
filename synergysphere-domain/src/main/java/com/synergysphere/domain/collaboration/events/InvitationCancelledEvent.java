package com.synergysphere.domain.collaboration.events;

import com.synergysphere.domain.shared.DomainEvent;

import java.util.UUID;

/**
 * Domain event fired when an invitation is cancelled
 */
public class InvitationCancelledEvent extends DomainEvent {
    private final UUID invitationId;
    private final String inviteeEmail;
    private final UUID teamId;

    public InvitationCancelledEvent(UUID invitationId, String inviteeEmail, UUID teamId) {
        super(invitationId);
        this.invitationId = invitationId;
        this.inviteeEmail = inviteeEmail;
        this.teamId = teamId;
    }

    public UUID getInvitationId() { return invitationId; }
    public String getInviteeEmail() { return inviteeEmail; }
    public UUID getTeamId() { return teamId; }

    @Override
    public String toString() {
        return "InvitationCancelledEvent{" +
                "invitationId=" + invitationId +
                ", inviteeEmail='" + inviteeEmail + '\'' +
                ", teamId=" + teamId +
                ", occurredOn=" + getOccurredOn() +
                '}';
    }
}
