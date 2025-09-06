package com.synergysphere.domain.collaboration.events;

import com.synergysphere.domain.shared.DomainEvent;
import com.synergysphere.domain.collaboration.TeamRole;

import java.util.UUID;

/**
 * Domain event fired when an invitation link is created
 */
public class InvitationLinkCreatedEvent extends DomainEvent {
    private final UUID invitationLinkId;
    private final UUID teamId;
    private final String teamName;
    private final TeamRole role;

    public InvitationLinkCreatedEvent(UUID invitationLinkId, UUID teamId, String teamName, TeamRole role) {
        super(invitationLinkId);
        this.invitationLinkId = invitationLinkId;
        this.teamId = teamId;
        this.teamName = teamName;
        this.role = role;
    }

    public UUID getInvitationLinkId() { return invitationLinkId; }
    public UUID getTeamId() { return teamId; }
    public String getTeamName() { return teamName; }
    public TeamRole getRole() { return role; }

    @Override
    public String toString() {
        return "InvitationLinkCreatedEvent{" +
                "invitationLinkId=" + invitationLinkId +
                ", teamName='" + teamName + '\'' +
                ", role=" + role +
                ", occurredOn=" + getOccurredOn() +
                '}';
    }
}
