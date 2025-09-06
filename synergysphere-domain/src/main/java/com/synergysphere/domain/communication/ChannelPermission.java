package com.synergysphere.domain.communication;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

/**
 * Channel permission value object for granular permission management
 */
public class ChannelPermission {
    private final UUID id;
    private final UUID channelId;
    private final String permission;
    private final String target; // "role" or "user"
    private final String targetId; // role name or user ID
    private final boolean allowed;
    private final LocalDateTime createdAt;
    private UUID createdBy;

    public ChannelPermission(UUID channelId, String permission, String target, String targetId, boolean allowed) {
        this.id = UUID.randomUUID();
        this.channelId = channelId;
        this.permission = permission;
        this.target = target;
        this.targetId = targetId;
        this.allowed = allowed;
        this.createdAt = LocalDateTime.now();
    }

    // Constructor for reconstruction from database
    public ChannelPermission(UUID id, UUID channelId, String permission, String target, String targetId,
                           boolean allowed, LocalDateTime createdAt, UUID createdBy) {
        this.id = id;
        this.channelId = channelId;
        this.permission = permission;
        this.target = target;
        this.targetId = targetId;
        this.allowed = allowed;
        this.createdAt = createdAt;
        this.createdBy = createdBy;
    }

    public void setCreatedBy(UUID createdBy) {
        this.createdBy = createdBy;
    }

    // Query methods
    public boolean isRolePermission() {
        return "role".equals(target);
    }

    public boolean isUserPermission() {
        return "user".equals(target);
    }

    public boolean appliesTo(String targetType, String targetValue) {
        return target.equals(targetType) && targetId.equals(targetValue);
    }

    public boolean appliesTo(ChannelMemberRole role) {
        return isRolePermission() && targetId.equals(role.getValue());
    }

    public boolean appliesTo(UUID userId) {
        return isUserPermission() && targetId.equals(userId.toString());
    }

    public boolean grantsPermission() {
        return allowed;
    }

    public boolean deniesPermission() {
        return !allowed;
    }

    // Getters
    public UUID getId() { return id; }
    public UUID getChannelId() { return channelId; }
    public String getPermission() { return permission; }
    public String getTarget() { return target; }
    public String getTargetId() { return targetId; }
    public boolean isAllowed() { return allowed; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public UUID getCreatedBy() { return createdBy; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ChannelPermission that = (ChannelPermission) o;
        return Objects.equals(channelId, that.channelId) &&
               Objects.equals(permission, that.permission) &&
               Objects.equals(target, that.target) &&
               Objects.equals(targetId, that.targetId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(channelId, permission, target, targetId);
    }

    @Override
    public String toString() {
        return "ChannelPermission{" +
                "id=" + id +
                ", channelId=" + channelId +
                ", permission='" + permission + '\'' +
                ", target='" + target + '\'' +
                ", targetId='" + targetId + '\'' +
                ", allowed=" + allowed +
                '}';
    }
}
