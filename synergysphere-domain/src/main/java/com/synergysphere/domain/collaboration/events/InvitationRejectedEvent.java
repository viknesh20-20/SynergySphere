package com.synergysphere.domain.collaboration.events;

import com.synergysphere.domain.shared.DomainEvent;

import java.util.UUID;

/**
 * Domain event fired when an invitation is rejected
 */
public class InvitationRejectedEvent extends DomainEvent {
    private final UUID invitationId;
    private final String inviteeEmail;
    private final UUID teamId;
    private final String reason;

    public InvitationRejectedEvent(UUID invitationId, String inviteeEmail, UUID teamId, String reason) {
        super(invitationId);
        this.invitationId = invitationId;
        this.inviteeEmail = inviteeEmail;
        this.teamId = teamId;
        this.reason = reason;
    }

    public UUID getInvitationId() { return invitationId; }
    public String getInviteeEmail() { return inviteeEmail; }
    public UUID getTeamId() { return teamId; }
    public String getReason() { return reason; }

    @Override
    public String toString() {
        return "InvitationRejectedEvent{" +
                "invitationId=" + invitationId +
                ", inviteeEmail='" + inviteeEmail + '\'' +
                ", teamId=" + teamId +
                ", reason='" + reason + '\'' +
                ", occurredOn=" + getOccurredOn() +
                '}';
    }
}
