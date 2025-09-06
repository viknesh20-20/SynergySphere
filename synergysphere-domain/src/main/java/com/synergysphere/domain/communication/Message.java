package com.synergysphere.domain.communication;

import com.synergysphere.domain.shared.AggregateRoot;
import com.synergysphere.domain.communication.events.MessageSentEvent;
import com.synergysphere.domain.communication.events.MessageEditedEvent;
import com.synergysphere.domain.communication.events.MessageDeletedEvent;
import com.synergysphere.domain.communication.valueobjects.MessageType;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * Message aggregate root for Communication bounded context
 */
public class Message extends AggregateRoot {
    private String content;
    private MessageType type;
    private UUID channelId;
    private UUID senderId;
    private UUID parentMessageId; // For replies
    private Set<UUID> mentionedUserIds;
    private boolean isEdited;
    private boolean isDeleted;
    private LocalDateTime editedAt;

    // Private constructor for JPA
    private Message() {
        super();
        this.mentionedUserIds = new HashSet<>();
    }

    public Message(String content, MessageType type, UUID channelId, UUID senderId) {
        super();
        this.content = content;
        this.type = type;
        this.channelId = channelId;
        this.senderId = senderId;
        this.mentionedUserIds = new HashSet<>();
        this.isEdited = false;
        this.isDeleted = false;
        
        addDomainEvent(new MessageSentEvent(getId(), content, channelId, senderId));
    }

    public Message(String content, MessageType type, UUID channelId, UUID senderId, UUID parentMessageId) {
        this(content, type, channelId, senderId);
        this.parentMessageId = parentMessageId;
    }

    public void editContent(String newContent) {
        if (!isDeleted) {
            this.content = newContent;
            this.isEdited = true;
            this.editedAt = LocalDateTime.now();
            markAsUpdated();
            addDomainEvent(new MessageEditedEvent(getId(), newContent));
        }
    }

    public void delete() {
        if (!isDeleted) {
            this.isDeleted = true;
            markAsUpdated();
            addDomainEvent(new MessageDeletedEvent(getId()));
        }
    }

    public void addMention(UUID userId) {
        this.mentionedUserIds.add(userId);
        markAsUpdated();
    }

    public void removeMention(UUID userId) {
        this.mentionedUserIds.remove(userId);
        markAsUpdated();
    }

    public boolean isReply() {
        return parentMessageId != null;
    }

    public boolean mentionsUser(UUID userId) {
        return mentionedUserIds.contains(userId);
    }

    // Getters
    public String getContent() { return content; }
    public MessageType getType() { return type; }
    public UUID getChannelId() { return channelId; }
    public UUID getSenderId() { return senderId; }
    public UUID getParentMessageId() { return parentMessageId; }
    public Set<UUID> getMentionedUserIds() { return new HashSet<>(mentionedUserIds); }
    public boolean isEdited() { return isEdited; }
    public boolean isDeleted() { return isDeleted; }
    public LocalDateTime getEditedAt() { return editedAt; }
}
