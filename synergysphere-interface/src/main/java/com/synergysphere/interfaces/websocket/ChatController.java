package com.synergysphere.interfaces.websocket;

import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * WebSocket controller for real-time chat functionality
 */
@Controller
public class ChatController {

    private final SimpMessagingTemplate messagingTemplate;

    public ChatController(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    @MessageMapping("/chat.sendMessage")
    @SendTo("/topic/public")
    public ChatMessage sendMessage(@Payload ChatMessage chatMessage) {
        chatMessage.setTimestamp(LocalDateTime.now());
        return chatMessage;
    }

    @MessageMapping("/chat.addUser")
    @SendTo("/topic/public")
    public ChatMessage addUser(@Payload ChatMessage chatMessage,
                              SimpMessageHeaderAccessor headerAccessor) {
        // Add username in web socket session
        headerAccessor.getSessionAttributes().put("username", chatMessage.getSender());
        chatMessage.setTimestamp(LocalDateTime.now());
        return chatMessage;
    }

    // Send message to specific channel
    public void sendMessageToChannel(UUID channelId, ChatMessage message) {
        messagingTemplate.convertAndSend("/topic/channel/" + channelId, message);
    }

    // Send private message to user
    public void sendPrivateMessage(UUID userId, ChatMessage message) {
        messagingTemplate.convertAndSendToUser(userId.toString(), "/queue/messages", message);
    }

    // Chat message DTO
    public static class ChatMessage {
        private MessageType type;
        private String content;
        private String sender;
        private UUID channelId;
        private UUID senderId;
        private LocalDateTime timestamp;

        // Constructors
        public ChatMessage() {}

        public ChatMessage(MessageType type, String content, String sender) {
            this.type = type;
            this.content = content;
            this.sender = sender;
        }

        // Getters and Setters
        public MessageType getType() { return type; }
        public void setType(MessageType type) { this.type = type; }

        public String getContent() { return content; }
        public void setContent(String content) { this.content = content; }

        public String getSender() { return sender; }
        public void setSender(String sender) { this.sender = sender; }

        public UUID getChannelId() { return channelId; }
        public void setChannelId(UUID channelId) { this.channelId = channelId; }

        public UUID getSenderId() { return senderId; }
        public void setSenderId(UUID senderId) { this.senderId = senderId; }

        public LocalDateTime getTimestamp() { return timestamp; }
        public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }
    }

    public enum MessageType {
        CHAT,
        JOIN,
        LEAVE
    }
}
