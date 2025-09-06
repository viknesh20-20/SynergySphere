package com.synergysphere.domain.communication;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import com.synergysphere.domain.communication.events.ChannelCreatedEvent;
import com.synergysphere.domain.communication.events.MemberJoinedChannelEvent;
import com.synergysphere.domain.communication.events.MemberLeftChannelEvent;
import com.synergysphere.domain.shared.AggregateRoot;

/**
 * ChatChannel aggregate root for Communication bounded context
 */
public class ChatChannel extends AggregateRoot {
    private String name;
    private String description;
    private ChannelType type;
    private UUID teamId;
    private UUID createdById;
    private Set<UUID> memberIds;
    private boolean isActive;

    // Private constructor for JPA
    private ChatChannel() {
        super();
        this.memberIds = new HashSet<>();
    }

    public ChatChannel(String name, String description, ChannelType type, UUID teamId, UUID createdById) {
        super();
        this.name = name;
        this.description = description;
        this.type = type;
        this.teamId = teamId;
        this.createdById = createdById;
        this.memberIds = new HashSet<>();
        this.isActive = true;
        
        // Creator automatically joins the channel
        this.memberIds.add(createdById);
        
        addDomainEvent(new ChannelCreatedEvent(getId(), name, type, teamId, createdById));
    }

    public void addMember(UUID userId) {
        if (memberIds.add(userId)) {
            markAsUpdated();
            addDomainEvent(new MemberJoinedChannelEvent(getId(), userId));
        }
    }

    public void removeMember(UUID userId) {
        if (memberIds.remove(userId)) {
            markAsUpdated();
            addDomainEvent(new MemberLeftChannelEvent(getId(), userId));
        }
    }

    public boolean hasMember(UUID userId) {
        return memberIds.contains(userId);
    }

    public void deactivate() {
        this.isActive = false;
        markAsUpdated();
    }

    public boolean canUserAccess(UUID userId) {
        return isActive && (type == ChannelType.PUBLIC || memberIds.contains(userId));
    }

    // Getters
    public String getName() { return name; }
    public String getDescription() { return description; }
    public ChannelType getType() { return type; }
    public UUID getTeamId() { return teamId; }
    public UUID getCreatedById() { return createdById; }
    public Set<UUID> getMemberIds() { return new HashSet<>(memberIds); }
    public boolean isActive() { return isActive; }
}
