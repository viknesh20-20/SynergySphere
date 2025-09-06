package com.synergysphere.domain.collaboration;

import com.synergysphere.domain.shared.AggregateRoot;
import com.synergysphere.domain.collaboration.events.InvitationLinkCreatedEvent;
import com.synergysphere.domain.collaboration.events.InvitationLinkUsedEvent;
import com.synergysphere.domain.collaboration.events.InvitationLinkDeactivatedEvent;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * InvitationLink aggregate root for shareable team invitation links
 */
public class InvitationLink extends AggregateRoot {
    private UUID teamId;
    private String teamName;
    private TeamRole role;
    private String invitationToken;
    private LocalDateTime expiresAt;
    private Integer maxUses;
    private int currentUses;
    private boolean isActive;
    private UUID createdBy;
    private String createdByName;

    // Private constructor for JPA
    private InvitationLink() {
        super();
    }

    // Constructor for new invitation links
    public InvitationLink(UUID teamId, String teamName, TeamRole role, String invitationToken,
                         LocalDateTime expiresAt, Integer maxUses, UUID createdBy, String createdByName) {
        super();
        this.teamId = teamId;
        this.teamName = teamName;
        this.role = role;
        this.invitationToken = invitationToken;
        this.expiresAt = expiresAt;
        this.maxUses = maxUses;
        this.currentUses = 0;
        this.isActive = true;
        this.createdBy = createdBy;
        this.createdByName = createdByName;
        
        addDomainEvent(new InvitationLinkCreatedEvent(getId(), teamId, teamName, role));
    }

    // Constructor for reconstruction from database
    public InvitationLink(UUID id, UUID teamId, String teamName, TeamRole role, String invitationToken,
                         LocalDateTime expiresAt, Integer maxUses, int currentUses, boolean isActive,
                         UUID createdBy, String createdByName) {
        super(id);
        this.teamId = teamId;
        this.teamName = teamName;
        this.role = role;
        this.invitationToken = invitationToken;
        this.expiresAt = expiresAt;
        this.maxUses = maxUses;
        this.currentUses = currentUses;
        this.isActive = isActive;
        this.createdBy = createdBy;
        this.createdByName = createdByName;
        // Don't add domain events for reconstruction
    }

    public void use(UUID userId, String userEmail) {
        if (!canBeUsed()) {
            throw new IllegalStateException("Invitation link cannot be used");
        }
        
        this.currentUses++;
        markAsUpdated();
        
        addDomainEvent(new InvitationLinkUsedEvent(getId(), userId, userEmail, teamId, role));
        
        // Auto-deactivate if max uses reached
        if (maxUses != null && currentUses >= maxUses) {
            deactivate();
        }
    }

    public void deactivate() {
        if (!isActive) {
            throw new IllegalStateException("Invitation link is already deactivated");
        }
        
        this.isActive = false;
        markAsUpdated();
        
        addDomainEvent(new InvitationLinkDeactivatedEvent(getId(), teamId));
    }

    public boolean canBeUsed() {
        return isActive && !isExpired() && !isMaxUsesReached();
    }

    public boolean isExpired() {
        return LocalDateTime.now().isAfter(expiresAt);
    }

    public boolean isMaxUsesReached() {
        return maxUses != null && currentUses >= maxUses;
    }

    public void markAsExpiredIfNeeded() {
        if (isActive && isExpired()) {
            this.isActive = false;
            markAsUpdated();
        }
    }

    public int getRemainingUses() {
        if (maxUses == null) {
            return Integer.MAX_VALUE; // Unlimited
        }
        return Math.max(0, maxUses - currentUses);
    }

    public String getShareableUrl(String baseUrl) {
        return baseUrl + "/invite/" + invitationToken;
    }

    // Getters
    public UUID getTeamId() { return teamId; }
    public String getTeamName() { return teamName; }
    public TeamRole getRole() { return role; }
    public String getInvitationToken() { return invitationToken; }
    public LocalDateTime getExpiresAt() { return expiresAt; }
    public Integer getMaxUses() { return maxUses; }
    public int getCurrentUses() { return currentUses; }
    public boolean isActive() { return isActive; }
    public UUID getCreatedBy() { return createdBy; }
    public String getCreatedByName() { return createdByName; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        InvitationLink that = (InvitationLink) o;
        return getId().equals(that.getId());
    }

    @Override
    public int hashCode() {
        return getId().hashCode();
    }

    @Override
    public String toString() {
        return "InvitationLink{" +
                "id=" + getId() +
                ", teamName='" + teamName + '\'' +
                ", role=" + role +
                ", currentUses=" + currentUses +
                ", maxUses=" + maxUses +
                ", isActive=" + isActive +
                ", expiresAt=" + expiresAt +
                '}';
    }
}
