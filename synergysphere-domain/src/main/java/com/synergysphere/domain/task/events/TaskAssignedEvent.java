package com.synergysphere.domain.task.events;

import com.synergysphere.domain.shared.DomainEvent;

import java.util.UUID;

/**
 * Domain event fired when a task is assigned or unassigned
 */
public class TaskAssignedEvent extends DomainEvent {
    private final UUID taskId;
    private final UUID oldAssigneeId;
    private final UUID newAssigneeId;
    private final UUID assignedBy;

    public TaskAssignedEvent(UUID taskId, UUID oldAssigneeId, UUID newAssigneeId, UUID assignedBy) {
        super(taskId);
        this.taskId = taskId;
        this.oldAssigneeId = oldAssigneeId;
        this.newAssigneeId = newAssigneeId;
        this.assignedBy = assignedBy;
    }

    public UUID getTaskId() {
        return taskId;
    }

    public UUID getOldAssigneeId() {
        return oldAssigneeId;
    }

    public UUID getNewAssigneeId() {
        return newAssigneeId;
    }

    public UUID getAssignedBy() {
        return assignedBy;
    }

    public boolean isAssignment() {
        return oldAssigneeId == null && newAssigneeId != null;
    }

    public boolean isUnassignment() {
        return oldAssigneeId != null && newAssigneeId == null;
    }

    public boolean isReassignment() {
        return oldAssigneeId != null && newAssigneeId != null;
    }

    @Override
    public String toString() {
        return "TaskAssignedEvent{" +
                "taskId=" + taskId +
                ", oldAssigneeId=" + oldAssigneeId +
                ", newAssigneeId=" + newAssigneeId +
                ", assignedBy=" + assignedBy +
                ", occurredOn=" + getOccurredOn() +
                '}';
    }
}
