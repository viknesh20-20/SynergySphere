package com.synergysphere.domain.communication;

import com.synergysphere.domain.shared.AggregateRoot;
import com.synergysphere.domain.communication.events.ChannelCreatedEvent;
import com.synergysphere.domain.communication.events.ChannelMemberAddedEvent;
import com.synergysphere.domain.communication.events.ChannelArchivedEvent;

import java.time.LocalDateTime;
import java.util.*;

/**
 * Channel aggregate root for Communication bounded context
 * Slack-inspired chat channels with comprehensive features
 */
public class Channel extends AggregateRoot {
    
    // Basic information
    private String name;
    private String description;
    private String topic;
    
    // Organization
    private UUID teamId;
    private UUID projectId; // Optional - project-specific channels
    private UUID ownerId;
    
    // Channel type and privacy
    private ChannelType type = ChannelType.PUBLIC;
    private boolean isPrivate = false;
    private boolean isGeneral = false; // Default team channel
    
    // Settings
    private boolean isArchived = false;
    private LocalDateTime archivedAt;
    private UUID archivedBy;
    private boolean allowThreads = true;
    private boolean allowReactions = true;
    private boolean allowFileUploads = true;
    private boolean allowGuestAccess = false;
    
    // Notification settings
    private boolean muteNotifications = false;
    private ChannelNotificationLevel notificationLevel = ChannelNotificationLevel.ALL;
    
    // Metadata
    private String purpose;
    private Map<String, Object> metadata = new HashMap<>();
    
    // Members and permissions
    private Set<ChannelMember> members = new HashSet<>();
    private List<ChannelPermission> permissions = new ArrayList<>();
    
    // Statistics (could be computed)
    private Integer messageCount = 0;
    private Integer memberCount = 0;
    private LocalDateTime lastMessageAt;
    private UUID lastMessageBy;
    
    // Private constructor for JPA
    private Channel() {
        super();
    }
    
    public Channel(String name, String description, UUID teamId, UUID ownerId, ChannelType type) {
        super();
        this.name = name;
        this.description = description;
        this.teamId = teamId;
        this.ownerId = ownerId;
        this.type = type;
        this.isPrivate = (type == ChannelType.PRIVATE);
        this.isGeneral = false;
        this.isArchived = false;
        this.allowThreads = true;
        this.allowReactions = true;
        this.allowFileUploads = true;
        this.allowGuestAccess = false;
        this.muteNotifications = false;
        this.notificationLevel = ChannelNotificationLevel.ALL;
        this.messageCount = 0;
        this.memberCount = 0;
        
        // Add owner as channel member with admin role
        ChannelMember owner = new ChannelMember(getId(), ownerId, ChannelMemberRole.ADMIN);
        this.members.add(owner);
        this.memberCount = 1;
        
        addDomainEvent(new ChannelCreatedEvent(getId(), name, type, teamId, ownerId));
    }
    
    // Constructor for reconstruction from database
    public Channel(UUID id, String name, String description, UUID teamId, UUID projectId, UUID ownerId,
                   ChannelType type, boolean isPrivate, boolean isArchived) {
        super(id);
        this.name = name;
        this.description = description;
        this.teamId = teamId;
        this.projectId = projectId;
        this.ownerId = ownerId;
        this.type = type;
        this.isPrivate = isPrivate;
        this.isArchived = isArchived;
        this.members = new HashSet<>();
        this.permissions = new ArrayList<>();
        this.metadata = new HashMap<>();
        // Don't add domain events for reconstruction
    }
    
    // Business methods
    public void updateBasicInfo(String name, String description, String topic, String purpose) {
        this.name = name;
        this.description = description;
        this.topic = topic;
        this.purpose = purpose;
        markAsUpdated();
    }
    
    public void updateSettings(boolean allowThreads, boolean allowReactions, boolean allowFileUploads, 
                              boolean allowGuestAccess) {
        this.allowThreads = allowThreads;
        this.allowReactions = allowReactions;
        this.allowFileUploads = allowFileUploads;
        this.allowGuestAccess = allowGuestAccess;
        markAsUpdated();
    }
    
    public void updateNotificationSettings(boolean muteNotifications, ChannelNotificationLevel notificationLevel) {
        this.muteNotifications = muteNotifications;
        this.notificationLevel = notificationLevel;
        markAsUpdated();
    }
    
    public void setAsGeneral() {
        this.isGeneral = true;
        this.isPrivate = false;
        this.type = ChannelType.PUBLIC;
        markAsUpdated();
    }
    
    public void setProjectChannel(UUID projectId) {
        this.projectId = projectId;
        markAsUpdated();
    }
    
    public void removeFromProject() {
        this.projectId = null;
        markAsUpdated();
    }
    
    public void addMember(UUID userId, ChannelMemberRole role, UUID addedBy) {
        if (hasMember(userId)) {
            throw new IllegalArgumentException("User is already a member of this channel");
        }
        
        if (isPrivate && !canAddMembers(addedBy)) {
            throw new IllegalArgumentException("Only admins can add members to private channels");
        }
        
        ChannelMember member = new ChannelMember(getId(), userId, role);
        member.setAddedBy(addedBy);
        this.members.add(member);
        this.memberCount++;
        
        markAsUpdated();
        addDomainEvent(new ChannelMemberAddedEvent(getId(), userId, role.name()));
    }
    
    public void removeMember(UUID userId, UUID removedBy) {
        if (userId.equals(ownerId)) {
            throw new IllegalArgumentException("Cannot remove channel owner");
        }
        
        ChannelMember member = findMember(userId);
        if (member == null) {
            throw new IllegalArgumentException("User is not a member of this channel");
        }
        
        if (!canRemoveMembers(removedBy)) {
            throw new IllegalArgumentException("Insufficient permissions to remove members");
        }
        
        this.members.remove(member);
        this.memberCount--;
        markAsUpdated();
    }
    
    public void updateMemberRole(UUID userId, ChannelMemberRole newRole, UUID updatedBy) {
        if (userId.equals(ownerId) && newRole != ChannelMemberRole.ADMIN) {
            throw new IllegalArgumentException("Cannot change owner role");
        }
        
        ChannelMember member = findMember(userId);
        if (member == null) {
            throw new IllegalArgumentException("User is not a member of this channel");
        }
        
        if (!canManageMembers(updatedBy)) {
            throw new IllegalArgumentException("Insufficient permissions to update member roles");
        }
        
        member.updateRole(newRole);
        markAsUpdated();
    }
    
    public void archive(UUID archivedBy) {
        if (!isArchived) {
            if (!canArchiveChannel(archivedBy)) {
                throw new IllegalArgumentException("Insufficient permissions to archive channel");
            }
            
            this.isArchived = true;
            this.archivedAt = LocalDateTime.now();
            this.archivedBy = archivedBy;
            markAsUpdated();
            addDomainEvent(new ChannelArchivedEvent(getId(), archivedBy));
        }
    }
    
    public void unarchive(UUID unarchivedBy) {
        if (isArchived) {
            if (!canArchiveChannel(unarchivedBy)) {
                throw new IllegalArgumentException("Insufficient permissions to unarchive channel");
            }
            
            this.isArchived = false;
            this.archivedAt = null;
            this.archivedBy = null;
            markAsUpdated();
        }
    }
    
    public void updateMessageStats(UUID messageBy) {
        this.messageCount++;
        this.lastMessageAt = LocalDateTime.now();
        this.lastMessageBy = messageBy;
        markAsUpdated();
    }
    
    public void updateMetadata(String key, Object value) {
        this.metadata.put(key, value);
        markAsUpdated();
    }
    
    public void removeMetadata(String key) {
        this.metadata.remove(key);
        markAsUpdated();
    }
    
    // Permission methods
    public boolean canAddMembers(UUID userId) {
        if (userId.equals(ownerId)) return true;
        ChannelMember member = findMember(userId);
        return member != null && member.canAddMembers();
    }
    
    public boolean canRemoveMembers(UUID userId) {
        if (userId.equals(ownerId)) return true;
        ChannelMember member = findMember(userId);
        return member != null && member.canRemoveMembers();
    }
    
    public boolean canManageMembers(UUID userId) {
        if (userId.equals(ownerId)) return true;
        ChannelMember member = findMember(userId);
        return member != null && member.canManageMembers();
    }
    
    public boolean canArchiveChannel(UUID userId) {
        if (userId.equals(ownerId)) return true;
        ChannelMember member = findMember(userId);
        return member != null && member.canArchiveChannel();
    }
    
    public boolean canPostMessages(UUID userId) {
        if (isArchived) return false;
        ChannelMember member = findMember(userId);
        return member != null && member.canPostMessages();
    }
    
    public boolean canDeleteMessages(UUID userId) {
        if (userId.equals(ownerId)) return true;
        ChannelMember member = findMember(userId);
        return member != null && member.canDeleteMessages();
    }
    
    public boolean canManageChannel(UUID userId) {
        if (userId.equals(ownerId)) return true;
        ChannelMember member = findMember(userId);
        return member != null && member.canManageChannel();
    }
    
    // Query methods
    public boolean hasMember(UUID userId) {
        return members.stream().anyMatch(member -> member.getUserId().equals(userId));
    }
    
    public ChannelMember findMember(UUID userId) {
        return members.stream()
                .filter(member -> member.getUserId().equals(userId))
                .findFirst()
                .orElse(null);
    }
    
    public boolean isOwner(UUID userId) {
        return ownerId.equals(userId);
    }
    
    public boolean isProjectChannel() {
        return projectId != null;
    }
    
    public boolean isTeamChannel() {
        return projectId == null;
    }
    
    public boolean canBeJoinedBy(UUID userId) {
        if (isPrivate) return false;
        if (isArchived) return false;
        return !hasMember(userId);
    }
    
    public boolean isActive() {
        return !isArchived;
    }
    
    public List<ChannelMember> getActiveMembers() {
        return members.stream()
                .filter(ChannelMember::isActive)
                .sorted(Comparator.comparing(ChannelMember::getJoinedAt))
                .toList();
    }
    
    public List<ChannelMember> getAdmins() {
        return members.stream()
                .filter(member -> member.getRole() == ChannelMemberRole.ADMIN)
                .toList();
    }
    
    // Getters
    public String getName() { return name; }
    public String getDescription() { return description; }
    public String getTopic() { return topic; }
    public UUID getTeamId() { return teamId; }
    public UUID getProjectId() { return projectId; }
    public UUID getOwnerId() { return ownerId; }
    public ChannelType getType() { return type; }
    public boolean isPrivate() { return isPrivate; }
    public boolean isGeneral() { return isGeneral; }
    public boolean isArchived() { return isArchived; }
    public LocalDateTime getArchivedAt() { return archivedAt; }
    public UUID getArchivedBy() { return archivedBy; }
    public boolean allowThreads() { return allowThreads; }
    public boolean allowReactions() { return allowReactions; }
    public boolean allowFileUploads() { return allowFileUploads; }
    public boolean allowGuestAccess() { return allowGuestAccess; }
    public boolean muteNotifications() { return muteNotifications; }
    public ChannelNotificationLevel getNotificationLevel() { return notificationLevel; }
    public String getPurpose() { return purpose; }
    public Map<String, Object> getMetadata() { return new HashMap<>(metadata); }
    public Set<ChannelMember> getMembers() { return new HashSet<>(members); }
    public List<ChannelPermission> getPermissions() { return new ArrayList<>(permissions); }
    public Integer getMessageCount() { return messageCount; }
    public Integer getMemberCount() { return memberCount; }
    public LocalDateTime getLastMessageAt() { return lastMessageAt; }
    public UUID getLastMessageBy() { return lastMessageBy; }
}
