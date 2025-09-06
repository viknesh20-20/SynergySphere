package com.synergysphere.domain.collaboration.events;

import com.synergysphere.domain.shared.DomainEvent;

import java.util.UUID;

/**
 * Domain event fired when a task is assigned to a user
 */
public class TaskAssignedEvent extends DomainEvent {
    private final UUID assigneeId;

    public TaskAssignedEvent(UUID taskId, UUID assigneeId) {
        super(taskId);
        this.assigneeId = assigneeId;
    }

    public UUID getAssigneeId() {
        return assigneeId;
    }
}
