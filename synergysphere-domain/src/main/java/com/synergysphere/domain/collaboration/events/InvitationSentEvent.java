package com.synergysphere.domain.collaboration.events;

import java.util.UUID;

import com.synergysphere.domain.shared.DomainEvent;

/**
 * Domain event fired when an invitation is sent
 */
public class InvitationSentEvent extends DomainEvent {
    private final UUID invitationId;
    private final String inviteeEmail;
    private final UUID teamId;
    private final String teamName;

    public InvitationSentEvent(UUID invitationId, String inviteeEmail, UUID teamId, String teamName) {
        super(invitationId);
        this.invitationId = invitationId;
        this.inviteeEmail = inviteeEmail;
        this.teamId = teamId;
        this.teamName = teamName;
    }

    public UUID getInvitationId() { return invitationId; }
    public String getInviteeEmail() { return inviteeEmail; }
    public UUID getTeamId() { return teamId; }
    public String getTeamName() { return teamName; }

    @Override
    public String toString() {
        return "InvitationSentEvent{" +
                "invitationId=" + invitationId +
                ", inviteeEmail='" + inviteeEmail + '\'' +
                ", teamName='" + teamName + '\'' +
                ", occurredOn=" + getOccurredOn() +
                '}';
    }
}
