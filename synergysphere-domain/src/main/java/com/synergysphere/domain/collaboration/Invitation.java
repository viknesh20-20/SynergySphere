package com.synergysphere.domain.collaboration;

import com.synergysphere.domain.shared.AggregateRoot;
import com.synergysphere.domain.collaboration.events.InvitationSentEvent;
import com.synergysphere.domain.collaboration.events.InvitationAcceptedEvent;
import com.synergysphere.domain.collaboration.events.InvitationRejectedEvent;
import com.synergysphere.domain.collaboration.events.InvitationCancelledEvent;
import com.synergysphere.domain.collaboration.valueobjects.InvitationStatus;
import com.synergysphere.domain.identity.valueobjects.Email;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Invitation aggregate root for team invitations
 */
public class Invitation extends AggregateRoot {
    private UUID inviterUserId;
    private String inviterName;
    private Email inviterEmail;
    private Email inviteeEmail;
    private UUID teamId;
    private String teamName;
    private TeamRole role;
    private InvitationStatus status;
    private String invitationToken;
    private LocalDateTime expiresAt;
    private LocalDateTime acceptedAt;
    private LocalDateTime rejectedAt;
    private String message;
    private String rejectionReason;

    // Private constructor for JPA
    private Invitation() {
        super();
    }

    // Constructor for new invitations
    public Invitation(UUID inviterUserId, String inviterName, Email inviterEmail, 
                     Email inviteeEmail, UUID teamId, String teamName, TeamRole role,
                     String invitationToken, LocalDateTime expiresAt, String message) {
        super();
        this.inviterUserId = inviterUserId;
        this.inviterName = inviterName;
        this.inviterEmail = inviterEmail;
        this.inviteeEmail = inviteeEmail;
        this.teamId = teamId;
        this.teamName = teamName;
        this.role = role;
        this.status = InvitationStatus.PENDING;
        this.invitationToken = invitationToken;
        this.expiresAt = expiresAt;
        this.message = message;
        
        addDomainEvent(new InvitationSentEvent(getId(), inviteeEmail.getValue(), teamId, teamName));
    }

    // Constructor for reconstruction from database
    public Invitation(UUID id, UUID inviterUserId, String inviterName, Email inviterEmail,
                     Email inviteeEmail, UUID teamId, String teamName, TeamRole role,
                     InvitationStatus status, String invitationToken, LocalDateTime expiresAt,
                     LocalDateTime acceptedAt, LocalDateTime rejectedAt, String message, String rejectionReason) {
        super(id);
        this.inviterUserId = inviterUserId;
        this.inviterName = inviterName;
        this.inviterEmail = inviterEmail;
        this.inviteeEmail = inviteeEmail;
        this.teamId = teamId;
        this.teamName = teamName;
        this.role = role;
        this.status = status;
        this.invitationToken = invitationToken;
        this.expiresAt = expiresAt;
        this.acceptedAt = acceptedAt;
        this.rejectedAt = rejectedAt;
        this.message = message;
        this.rejectionReason = rejectionReason;
        // Don't add domain events for reconstruction
    }

    public void accept(UUID acceptingUserId) {
        if (status != InvitationStatus.PENDING) {
            throw new IllegalStateException("Only pending invitations can be accepted");
        }
        
        if (isExpired()) {
            throw new IllegalStateException("Cannot accept expired invitation");
        }
        
        this.status = InvitationStatus.ACCEPTED;
        this.acceptedAt = LocalDateTime.now();
        markAsUpdated();
        
        addDomainEvent(new InvitationAcceptedEvent(getId(), acceptingUserId, teamId, role));
    }

    public void reject(String reason) {
        if (status != InvitationStatus.PENDING) {
            throw new IllegalStateException("Only pending invitations can be rejected");
        }
        
        this.status = InvitationStatus.REJECTED;
        this.rejectedAt = LocalDateTime.now();
        this.rejectionReason = reason;
        markAsUpdated();
        
        addDomainEvent(new InvitationRejectedEvent(getId(), inviteeEmail.getValue(), teamId, reason));
    }

    public void cancel() {
        if (status != InvitationStatus.PENDING) {
            throw new IllegalStateException("Only pending invitations can be cancelled");
        }
        
        this.status = InvitationStatus.CANCELLED;
        markAsUpdated();
        
        addDomainEvent(new InvitationCancelledEvent(getId(), inviteeEmail.getValue(), teamId));
    }

    public void markAsExpired() {
        if (status == InvitationStatus.PENDING && isExpired()) {
            this.status = InvitationStatus.EXPIRED;
            markAsUpdated();
        }
    }

    public boolean isExpired() {
        return LocalDateTime.now().isAfter(expiresAt);
    }

    public boolean canBeResent() {
        return status == InvitationStatus.PENDING && !isExpired();
    }

    public boolean canBeCancelled() {
        return status == InvitationStatus.PENDING;
    }

    public void updateExpiration(LocalDateTime newExpiresAt) {
        if (status != InvitationStatus.PENDING) {
            throw new IllegalStateException("Cannot update expiration of non-pending invitation");
        }
        
        this.expiresAt = newExpiresAt;
        markAsUpdated();
    }

    // Getters
    public UUID getInviterUserId() { return inviterUserId; }
    public String getInviterName() { return inviterName; }
    public Email getInviterEmail() { return inviterEmail; }
    public Email getInviteeEmail() { return inviteeEmail; }
    public UUID getTeamId() { return teamId; }
    public String getTeamName() { return teamName; }
    public TeamRole getRole() { return role; }
    public InvitationStatus getStatus() { return status; }
    public String getInvitationToken() { return invitationToken; }
    public LocalDateTime getExpiresAt() { return expiresAt; }
    public LocalDateTime getAcceptedAt() { return acceptedAt; }
    public LocalDateTime getRejectedAt() { return rejectedAt; }
    public String getMessage() { return message; }
    public String getRejectionReason() { return rejectionReason; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Invitation that = (Invitation) o;
        return getId().equals(that.getId());
    }

    @Override
    public int hashCode() {
        return getId().hashCode();
    }

    @Override
    public String toString() {
        return "Invitation{" +
                "id=" + getId() +
                ", inviteeEmail=" + inviteeEmail.getValue() +
                ", teamName='" + teamName + '\'' +
                ", role=" + role +
                ", status=" + status +
                ", expiresAt=" + expiresAt +
                '}';
    }
}
