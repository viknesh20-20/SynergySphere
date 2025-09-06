package com.synergysphere.domain.communication;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

/**
 * Channel member value object representing a user's membership in a channel
 */
public class ChannelMember {
    private final UUID channelId;
    private final UUID userId;
    private ChannelMemberRole role;
    private final LocalDateTime joinedAt;
    private UUID addedBy;
    private boolean isActive = true;
    private LocalDateTime lastReadAt;
    private boolean muteNotifications = false;
    
    // Custom permissions (can override role defaults)
    private Boolean canPostMessages;
    private Boolean canDeleteMessages;
    private Boolean canPinMessages;
    private Boolean canUploadFiles;
    private Boolean canCreateThreads;
    private Boolean canReactToMessages;
    private Boolean canAddMembers;
    private Boolean canRemoveMembers;
    private Boolean canManageMembers;
    private Boolean canManageChannel;
    private Boolean canArchiveChannel;

    public ChannelMember(UUID channelId, UUID userId, ChannelMemberRole role) {
        this.channelId = channelId;
        this.userId = userId;
        this.role = role;
        this.joinedAt = LocalDateTime.now();
        this.isActive = true;
        this.muteNotifications = false;
        this.lastReadAt = LocalDateTime.now();
    }

    // Constructor for reconstruction from database
    public ChannelMember(UUID channelId, UUID userId, ChannelMemberRole role, LocalDateTime joinedAt, 
                        UUID addedBy, boolean isActive, LocalDateTime lastReadAt, boolean muteNotifications) {
        this.channelId = channelId;
        this.userId = userId;
        this.role = role;
        this.joinedAt = joinedAt;
        this.addedBy = addedBy;
        this.isActive = isActive;
        this.lastReadAt = lastReadAt;
        this.muteNotifications = muteNotifications;
    }

    public void updateRole(ChannelMemberRole newRole) {
        this.role = newRole;
        // Clear custom permissions when role changes
        clearCustomPermissions();
    }

    public void setAddedBy(UUID addedBy) {
        this.addedBy = addedBy;
    }

    public void deactivate() {
        this.isActive = false;
    }

    public void activate() {
        this.isActive = true;
    }

    public void updateLastRead() {
        this.lastReadAt = LocalDateTime.now();
    }

    public void updateLastRead(LocalDateTime timestamp) {
        this.lastReadAt = timestamp;
    }

    public void setMuteNotifications(boolean mute) {
        this.muteNotifications = mute;
    }

    public void unmuteNotifications() {
        this.muteNotifications = false;
    }

    public void setCustomPermissions(Boolean canPostMessages, Boolean canDeleteMessages, Boolean canPinMessages,
                                   Boolean canUploadFiles, Boolean canCreateThreads, Boolean canReactToMessages,
                                   Boolean canAddMembers, Boolean canRemoveMembers, Boolean canManageMembers,
                                   Boolean canManageChannel, Boolean canArchiveChannel) {
        this.canPostMessages = canPostMessages;
        this.canDeleteMessages = canDeleteMessages;
        this.canPinMessages = canPinMessages;
        this.canUploadFiles = canUploadFiles;
        this.canCreateThreads = canCreateThreads;
        this.canReactToMessages = canReactToMessages;
        this.canAddMembers = canAddMembers;
        this.canRemoveMembers = canRemoveMembers;
        this.canManageMembers = canManageMembers;
        this.canManageChannel = canManageChannel;
        this.canArchiveChannel = canArchiveChannel;
    }

    public void clearCustomPermissions() {
        this.canPostMessages = null;
        this.canDeleteMessages = null;
        this.canPinMessages = null;
        this.canUploadFiles = null;
        this.canCreateThreads = null;
        this.canReactToMessages = null;
        this.canAddMembers = null;
        this.canRemoveMembers = null;
        this.canManageMembers = null;
        this.canManageChannel = null;
        this.canArchiveChannel = null;
    }

    // Permission methods (check custom permissions first, then role defaults)
    public boolean canPostMessages() {
        return canPostMessages != null ? canPostMessages : role.canPostMessages();
    }

    public boolean canDeleteMessages() {
        return canDeleteMessages != null ? canDeleteMessages : role.canDeleteMessages();
    }

    public boolean canPinMessages() {
        return canPinMessages != null ? canPinMessages : role.canPinMessages();
    }

    public boolean canUploadFiles() {
        return canUploadFiles != null ? canUploadFiles : role.canUploadFiles();
    }

    public boolean canCreateThreads() {
        return canCreateThreads != null ? canCreateThreads : role.canCreateThreads();
    }

    public boolean canReactToMessages() {
        return canReactToMessages != null ? canReactToMessages : role.canReactToMessages();
    }

    public boolean canAddMembers() {
        return canAddMembers != null ? canAddMembers : role.canAddMembers();
    }

    public boolean canRemoveMembers() {
        return canRemoveMembers != null ? canRemoveMembers : role.canRemoveMembers();
    }

    public boolean canManageMembers() {
        return canManageMembers != null ? canManageMembers : role.canManageMembers();
    }

    public boolean canManageChannel() {
        return canManageChannel != null ? canManageChannel : role.canManageChannel();
    }

    public boolean canArchiveChannel() {
        return canArchiveChannel != null ? canArchiveChannel : role.canArchiveChannel();
    }

    // Query methods
    public boolean hasPermission(String permission) {
        switch (permission.toLowerCase()) {
            case "post_messages": return canPostMessages();
            case "delete_messages": return canDeleteMessages();
            case "pin_messages": return canPinMessages();
            case "upload_files": return canUploadFiles();
            case "create_threads": return canCreateThreads();
            case "react_to_messages": return canReactToMessages();
            case "add_members": return canAddMembers();
            case "remove_members": return canRemoveMembers();
            case "manage_members": return canManageMembers();
            case "manage_channel": return canManageChannel();
            case "archive_channel": return canArchiveChannel();
            default: return false;
        }
    }

    public boolean isAdmin() {
        return role == ChannelMemberRole.ADMIN;
    }

    public boolean isGuest() {
        return role == ChannelMemberRole.GUEST;
    }

    public boolean hasUnreadMessages(LocalDateTime lastMessageAt) {
        return lastReadAt == null || (lastMessageAt != null && lastReadAt.isBefore(lastMessageAt));
    }

    public boolean shouldReceiveNotifications() {
        return !muteNotifications;
    }

    // Getters
    public UUID getChannelId() { return channelId; }
    public UUID getUserId() { return userId; }
    public ChannelMemberRole getRole() { return role; }
    public LocalDateTime getJoinedAt() { return joinedAt; }
    public UUID getAddedBy() { return addedBy; }
    public boolean isActive() { return isActive; }
    public LocalDateTime getLastReadAt() { return lastReadAt; }
    public boolean isMuteNotifications() { return muteNotifications; }

    // Custom permission getters (nullable)
    public Boolean getCanPostMessages() { return canPostMessages; }
    public Boolean getCanDeleteMessages() { return canDeleteMessages; }
    public Boolean getCanPinMessages() { return canPinMessages; }
    public Boolean getCanUploadFiles() { return canUploadFiles; }
    public Boolean getCanCreateThreads() { return canCreateThreads; }
    public Boolean getCanReactToMessages() { return canReactToMessages; }
    public Boolean getCanAddMembers() { return canAddMembers; }
    public Boolean getCanRemoveMembers() { return canRemoveMembers; }
    public Boolean getCanManageMembers() { return canManageMembers; }
    public Boolean getCanManageChannel() { return canManageChannel; }
    public Boolean getCanArchiveChannel() { return canArchiveChannel; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ChannelMember that = (ChannelMember) o;
        return Objects.equals(channelId, that.channelId) && Objects.equals(userId, that.userId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(channelId, userId);
    }

    @Override
    public String toString() {
        return "ChannelMember{" +
                "channelId=" + channelId +
                ", userId=" + userId +
                ", role=" + role +
                ", isActive=" + isActive +
                '}';
    }
}
