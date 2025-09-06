package com.synergysphere.domain.task.events;

import com.synergysphere.domain.shared.DomainEvent;
import com.synergysphere.domain.task.TaskStatus;

import java.util.UUID;

/**
 * Domain event fired when a task status changes
 */
public class TaskStatusChangedEvent extends DomainEvent {
    private final UUID taskId;
    private final TaskStatus oldStatus;
    private final TaskStatus newStatus;
    private final UUID changedBy;

    public TaskStatusChangedEvent(UUID taskId, TaskStatus oldStatus, TaskStatus newStatus, UUID changedBy) {
        super(taskId);
        this.taskId = taskId;
        this.oldStatus = oldStatus;
        this.newStatus = newStatus;
        this.changedBy = changedBy;
    }

    public UUID getTaskId() {
        return taskId;
    }

    public TaskStatus getOldStatus() {
        return oldStatus;
    }

    public TaskStatus getNewStatus() {
        return newStatus;
    }

    public UUID getChangedBy() {
        return changedBy;
    }

    public boolean isCompletion() {
        return newStatus == TaskStatus.DONE;
    }

    public boolean isReopening() {
        return oldStatus == TaskStatus.DONE && newStatus != TaskStatus.DONE;
    }

    public boolean isCancellation() {
        return newStatus == TaskStatus.CANCELLED;
    }

    @Override
    public String toString() {
        return "TaskStatusChangedEvent{" +
                "taskId=" + taskId +
                ", oldStatus=" + oldStatus +
                ", newStatus=" + newStatus +
                ", changedBy=" + changedBy +
                ", occurredOn=" + getOccurredOn() +
                '}';
    }
}
