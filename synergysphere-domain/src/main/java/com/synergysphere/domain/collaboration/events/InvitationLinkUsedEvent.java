package com.synergysphere.domain.collaboration.events;

import com.synergysphere.domain.shared.DomainEvent;
import com.synergysphere.domain.collaboration.TeamRole;

import java.util.UUID;

/**
 * Domain event fired when an invitation link is used
 */
public class InvitationLinkUsedEvent extends DomainEvent {
    private final UUID invitationLinkId;
    private final UUID userId;
    private final String userEmail;
    private final UUID teamId;
    private final TeamRole role;

    public InvitationLinkUsedEvent(UUID invitationLinkId, UUID userId, String userEmail, UUID teamId, TeamRole role) {
        super(invitationLinkId);
        this.invitationLinkId = invitationLinkId;
        this.userId = userId;
        this.userEmail = userEmail;
        this.teamId = teamId;
        this.role = role;
    }

    public UUID getInvitationLinkId() { return invitationLinkId; }
    public UUID getUserId() { return userId; }
    public String getUserEmail() { return userEmail; }
    public UUID getTeamId() { return teamId; }
    public TeamRole getRole() { return role; }

    @Override
    public String toString() {
        return "InvitationLinkUsedEvent{" +
                "invitationLinkId=" + invitationLinkId +
                ", userEmail='" + userEmail + '\'' +
                ", teamId=" + teamId +
                ", role=" + role +
                ", occurredOn=" + getOccurredOn() +
                '}';
    }
}
