package com.synergysphere.domain.collaboration.valueobjects;

/**
 * Value object representing the status of an invitation
 */
public enum InvitationStatus {
    PENDING("Pending", "Invitation has been sent and is awaiting response"),
    ACCEPTED("Accepted", "Invitation has been accepted by the invitee"),
    REJECTED("Rejected", "Invitation has been rejected by the invitee"),
    EXPIRED("Expired", "Invitation has expired and is no longer valid"),
    CANCELLED("Cancelled", "Invitation has been cancelled by the inviter");

    private final String displayName;
    private final String description;

    InvitationStatus(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDescription() {
        return description;
    }

    public boolean isPending() {
        return this == PENDING;
    }

    public boolean isAccepted() {
        return this == ACCEPTED;
    }

    public boolean isRejected() {
        return this == REJECTED;
    }

    public boolean isExpired() {
        return this == EXPIRED;
    }

    public boolean isCancelled() {
        return this == CANCELLED;
    }

    public boolean isFinal() {
        return this == ACCEPTED || this == REJECTED || this == EXPIRED || this == CANCELLED;
    }

    public boolean canBeResent() {
        return this == PENDING;
    }

    public boolean canBeCancelled() {
        return this == PENDING;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
