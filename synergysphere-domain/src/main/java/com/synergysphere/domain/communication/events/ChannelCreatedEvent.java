package com.synergysphere.domain.communication.events;

import java.util.UUID;

import com.synergysphere.domain.communication.ChannelType;
import com.synergysphere.domain.shared.DomainEvent;

/**
 * Domain event fired when a chat channel is created
 */
public class ChannelCreatedEvent extends DomainEvent {
    private final String channelName;
    private final ChannelType channelType;
    private final UUID teamId;
    private final UUID createdById;

    public ChannelCreatedEvent(UUID channelId, String channelName, ChannelType channelType, 
                              UUID teamId, UUID createdById) {
        super(channelId);
        this.channelName = channelName;
        this.channelType = channelType;
        this.teamId = teamId;
        this.createdById = createdById;
    }

    public String getChannelName() {
        return channelName;
    }

    public ChannelType getChannelType() {
        return channelType;
    }

    public UUID getTeamId() {
        return teamId;
    }

    public UUID getCreatedById() {
        return createdById;
    }
}
