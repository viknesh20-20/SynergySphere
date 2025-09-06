package com.synergysphere.domain.task;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

/**
 * Task comment value object
 */
public class TaskComment {
    private final UUID id;
    private final UUID taskId;
    private String content;
    private final UUID userId;
    private UUID parentCommentId; // For threading support
    private boolean isEdited = false;
    private LocalDateTime editedAt;
    private boolean isDeleted = false;
    private LocalDateTime deletedAt;
    private final LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public TaskComment(UUID taskId, String content, UUID userId) {
        this.id = UUID.randomUUID();
        this.taskId = taskId;
        this.content = content;
        this.userId = userId;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        this.isEdited = false;
        this.isDeleted = false;
    }

    // Constructor for reconstruction from database
    public TaskComment(UUID id, UUID taskId, String content, UUID userId, UUID parentCommentId,
                      boolean isEdited, LocalDateTime editedAt, boolean isDeleted, LocalDateTime deletedAt,
                      LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.taskId = taskId;
        this.content = content;
        this.userId = userId;
        this.parentCommentId = parentCommentId;
        this.isEdited = isEdited;
        this.editedAt = editedAt;
        this.isDeleted = isDeleted;
        this.deletedAt = deletedAt;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    // Business methods
    public void updateContent(String newContent) {
        this.content = newContent;
        this.isEdited = true;
        this.editedAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    public void setParentComment(UUID parentCommentId) {
        this.parentCommentId = parentCommentId;
        this.updatedAt = LocalDateTime.now();
    }

    public void delete() {
        this.isDeleted = true;
        this.deletedAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    public void restore() {
        this.isDeleted = false;
        this.deletedAt = null;
        this.updatedAt = LocalDateTime.now();
    }

    // Query methods
    public boolean isReply() {
        return parentCommentId != null;
    }

    public boolean isRootComment() {
        return parentCommentId == null;
    }

    public boolean isAuthoredBy(UUID userId) {
        return this.userId.equals(userId);
    }

    public boolean canBeEditedBy(UUID userId) {
        return isAuthoredBy(userId) && !isDeleted;
    }

    public boolean canBeDeletedBy(UUID userId) {
        return isAuthoredBy(userId) && !isDeleted;
    }

    // Getters
    public UUID getId() { return id; }
    public UUID getTaskId() { return taskId; }
    public String getContent() { return content; }
    public UUID getUserId() { return userId; }
    public UUID getParentCommentId() { return parentCommentId; }
    public boolean isEdited() { return isEdited; }
    public LocalDateTime getEditedAt() { return editedAt; }
    public boolean isDeleted() { return isDeleted; }
    public LocalDateTime getDeletedAt() { return deletedAt; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        TaskComment that = (TaskComment) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "TaskComment{" +
                "id=" + id +
                ", taskId=" + taskId +
                ", userId=" + userId +
                ", isDeleted=" + isDeleted +
                ", createdAt=" + createdAt +
                '}';
    }
}
