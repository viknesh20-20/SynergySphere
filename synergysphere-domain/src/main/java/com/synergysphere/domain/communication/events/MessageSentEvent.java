package com.synergysphere.domain.communication.events;

import com.synergysphere.domain.shared.DomainEvent;

import java.util.UUID;

/**
 * Domain event fired when a message is sent
 */
public class MessageSentEvent extends DomainEvent {
    private final String content;
    private final UUID channelId;
    private final UUID senderId;

    public MessageSentEvent(UUID messageId, String content, UUID channelId, UUID senderId) {
        super(messageId);
        this.content = content;
        this.channelId = channelId;
        this.senderId = senderId;
    }

    public String getContent() {
        return content;
    }

    public UUID getChannelId() {
        return channelId;
    }

    public UUID getSenderId() {
        return senderId;
    }
}
