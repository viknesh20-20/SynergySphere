package com.synergysphere.domain.communication.events;

import com.synergysphere.domain.shared.DomainEvent;

import java.util.UUID;

/**
 * Domain event fired when a channel is archived
 */
public class ChannelArchivedEvent extends DomainEvent {
    private final UUID channelId;
    private final UUID archivedBy;

    public ChannelArchivedEvent(UUID channelId, UUID archivedBy) {
        super(channelId);
        this.channelId = channelId;
        this.archivedBy = archivedBy;
    }

    public UUID getChannelId() {
        return channelId;
    }

    public UUID getArchivedBy() {
        return archivedBy;
    }

    @Override
    public String toString() {
        return "ChannelArchivedEvent{" +
                "channelId=" + channelId +
                ", archivedBy=" + archivedBy +
                ", occurredOn=" + getOccurredOn() +
                '}';
    }
}
