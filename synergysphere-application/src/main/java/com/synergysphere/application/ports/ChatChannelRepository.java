package com.synergysphere.application.ports;

import com.synergysphere.domain.communication.ChatChannel;
import com.synergysphere.domain.communication.valueobjects.ChannelType;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository port for ChatChannel aggregate
 */
public interface ChatChannelRepository {
    ChatChannel save(ChatChannel channel);
    Optional<ChatChannel> findById(UUID id);
    List<ChatChannel> findByTeamId(UUID teamId);
    List<ChatChannel> findByTeamIdAndType(UUID teamId, ChannelType type);
    List<ChatChannel> findByMemberUserId(UUID userId);
    void delete(ChatChannel channel);
}
