package com.synergysphere.application.ports;

import com.synergysphere.domain.communication.Message;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository port for Message aggregate
 */
public interface MessageRepository {
    Message save(Message message);
    Optional<Message> findById(UUID id);
    List<Message> findByChannelId(UUID channelId);
    List<Message> findByChannelIdOrderByCreatedAt(UUID channelId, int limit, int offset);
    List<Message> findBySenderId(UUID senderId);
    List<Message> findByMentionedUserId(UUID userId);
    void delete(Message message);
}
