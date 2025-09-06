package com.synergysphere.domain.collaboration;

import com.synergysphere.domain.shared.Entity;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

/**
 * TeamMember entity for Collaboration bounded context
 */
public class TeamMember extends Entity {
    private UUID userId;
    private TeamRole role;
    private LocalDateTime joinedAt;

    // Private constructor for JPA
    private TeamMember() {
        super();
    }

    public TeamMember(UUID userId, TeamRole role) {
        super();
        this.userId = userId;
        this.role = role;
        this.joinedAt = LocalDateTime.now();
    }

    public void updateRole(TeamRole newRole) {
        this.role = newRole;
        markAsUpdated();
    }

    // Getters
    public UUID getUserId() { return userId; }
    public TeamRole getRole() { return role; }
    public LocalDateTime getJoinedAt() { return joinedAt; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        TeamMember that = (TeamMember) o;
        return Objects.equals(userId, that.userId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(userId);
    }
}
