package com.synergysphere.domain.collaboration;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import com.synergysphere.domain.collaboration.events.MemberAddedToTeamEvent;
import com.synergysphere.domain.collaboration.events.MemberRemovedFromTeamEvent;
import com.synergysphere.domain.collaboration.events.TeamCreatedEvent;
import com.synergysphere.domain.shared.AggregateRoot;

/**
 * Team aggregate root for Collaboration bounded context
 */
public class Team extends AggregateRoot {
    private String name;
    private String description;
    private UUID ownerId;
    private Set<TeamMember> members;
    private boolean isActive;

    // Private constructor for JPA
    private Team() {
        super();
        this.members = new HashSet<>();
    }

    public Team(String name, String description, UUID ownerId) {
        super();
        this.name = name;
        this.description = description;
        this.ownerId = ownerId;
        this.members = new HashSet<>();
        this.isActive = true;

        // Add owner as admin member
        this.members.add(new TeamMember(ownerId, TeamRole.ADMIN));

        addDomainEvent(new TeamCreatedEvent(getId(), name, ownerId));
    }

    // Constructor for reconstruction from database
    public Team(UUID id, String name, String description, UUID ownerId, boolean isActive) {
        super(id);
        this.name = name;
        this.description = description;
        this.ownerId = ownerId;
        this.members = new HashSet<>();
        this.isActive = isActive;
        // Don't add domain events for reconstruction
    }

    public void addMember(UUID userId, TeamRole role) {
        TeamMember newMember = new TeamMember(userId, role);
        if (members.add(newMember)) {
            markAsUpdated();
            addDomainEvent(new MemberAddedToTeamEvent(getId(), userId, role));
        }
    }

    public void removeMember(UUID userId) {
        TeamMember memberToRemove = members.stream()
            .filter(member -> member.getUserId().equals(userId))
            .findFirst()
            .orElse(null);
            
        if (memberToRemove != null && members.remove(memberToRemove)) {
            markAsUpdated();
            addDomainEvent(new MemberRemovedFromTeamEvent(getId(), userId));
        }
    }

    public void updateMemberRole(UUID userId, TeamRole newRole) {
        members.stream()
            .filter(member -> member.getUserId().equals(userId))
            .findFirst()
            .ifPresent(member -> {
                member.updateRole(newRole);
                markAsUpdated();
            });
    }

    public boolean hasMember(UUID userId) {
        return members.stream().anyMatch(member -> member.getUserId().equals(userId));
    }

    public boolean isOwner(UUID userId) {
        return ownerId.equals(userId);
    }

    public boolean isAdmin(UUID userId) {
        return members.stream()
            .anyMatch(member -> member.getUserId().equals(userId) && member.getRole() == TeamRole.ADMIN);
    }

    public void deactivate() {
        this.isActive = false;
        markAsUpdated();
    }

    // Getters
    public String getName() { return name; }
    public String getDescription() { return description; }
    public UUID getOwnerId() { return ownerId; }
    public Set<TeamMember> getMembers() { return new HashSet<>(members); }
    public boolean isActive() { return isActive; }
}
