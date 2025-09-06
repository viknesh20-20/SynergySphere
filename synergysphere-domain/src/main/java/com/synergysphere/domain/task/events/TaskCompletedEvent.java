package com.synergysphere.domain.task.events;

import java.util.UUID;

import com.synergysphere.domain.shared.DomainEvent;

/**
 * Domain event fired when a task is completed
 */
public class TaskCompletedEvent extends DomainEvent {
    private final UUID taskId;
    private final UUID assigneeId;
    private final UUID completedBy;

    public TaskCompletedEvent(UUID taskId, UUID assigneeId, UUID completedBy) {
        super(taskId);
        this.taskId = taskId;
        this.assigneeId = assigneeId;
        this.completedBy = completedBy;
    }

    public UUID getTaskId() {
        return taskId;
    }

    public UUID getAssigneeId() {
        return assigneeId;
    }

    public UUID getCompletedBy() {
        return completedBy;
    }

    public boolean isCompletedByAssignee() {
        return assigneeId != null && assigneeId.equals(completedBy);
    }

    @Override
    public String toString() {
        return "TaskCompletedEvent{" +
                "taskId=" + taskId +
                ", assigneeId=" + assigneeId +
                ", completedBy=" + completedBy +
                ", occurredOn=" + getOccurredOn() +
                '}';
    }
}
