package com.synergysphere.domain.task;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

/**
 * Task dependency value object representing relationships between tasks
 */
public class TaskDependency {
    private final UUID id;
    private final UUID dependentTaskId; // The task that depends on another
    private final UUID dependencyTaskId; // The task that is depended upon
    private final TaskDependencyType dependencyType;
    private final LocalDateTime createdAt;
    private UUID createdBy;

    public TaskDependency(UUID dependentTaskId, UUID dependencyTaskId, TaskDependencyType dependencyType) {
        this.id = UUID.randomUUID();
        this.dependentTaskId = dependentTaskId;
        this.dependencyTaskId = dependencyTaskId;
        this.dependencyType = dependencyType;
        this.createdAt = LocalDateTime.now();
    }

    // Constructor for reconstruction from database
    public TaskDependency(UUID id, UUID dependentTaskId, UUID dependencyTaskId, TaskDependencyType dependencyType,
                         LocalDateTime createdAt, UUID createdBy) {
        this.id = id;
        this.dependentTaskId = dependentTaskId;
        this.dependencyTaskId = dependencyTaskId;
        this.dependencyType = dependencyType;
        this.createdAt = createdAt;
        this.createdBy = createdBy;
    }

    public void setCreatedBy(UUID createdBy) {
        this.createdBy = createdBy;
    }

    // Query methods
    public boolean isBlocking() {
        return dependencyType == TaskDependencyType.BLOCKS;
    }

    public boolean isRelated() {
        return dependencyType == TaskDependencyType.RELATES_TO;
    }

    public boolean involves(UUID taskId) {
        return dependentTaskId.equals(taskId) || dependencyTaskId.equals(taskId);
    }

    public boolean isCircular() {
        return dependentTaskId.equals(dependencyTaskId);
    }

    public UUID getOtherTask(UUID taskId) {
        if (dependentTaskId.equals(taskId)) {
            return dependencyTaskId;
        } else if (dependencyTaskId.equals(taskId)) {
            return dependentTaskId;
        }
        return null;
    }

    // Getters
    public UUID getId() { return id; }
    public UUID getDependentTaskId() { return dependentTaskId; }
    public UUID getDependencyTaskId() { return dependencyTaskId; }
    public TaskDependencyType getDependencyType() { return dependencyType; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public UUID getCreatedBy() { return createdBy; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        TaskDependency that = (TaskDependency) o;
        return Objects.equals(dependentTaskId, that.dependentTaskId) &&
               Objects.equals(dependencyTaskId, that.dependencyTaskId) &&
               dependencyType == that.dependencyType;
    }

    @Override
    public int hashCode() {
        return Objects.hash(dependentTaskId, dependencyTaskId, dependencyType);
    }

    @Override
    public String toString() {
        return "TaskDependency{" +
                "id=" + id +
                ", dependentTaskId=" + dependentTaskId +
                ", dependencyTaskId=" + dependencyTaskId +
                ", dependencyType=" + dependencyType +
                '}';
    }
}
