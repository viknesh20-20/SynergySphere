package com.synergysphere.domain.collaboration.events;

import com.synergysphere.domain.shared.DomainEvent;
import com.synergysphere.domain.collaboration.valueobjects.TaskStatus;

import java.util.UUID;

/**
 * Domain event fired when a task status changes
 */
public class TaskStatusChangedEvent extends DomainEvent {
    private final TaskStatus newStatus;

    public TaskStatusChangedEvent(UUID taskId, TaskStatus newStatus) {
        super(taskId);
        this.newStatus = newStatus;
    }

    public TaskStatus getNewStatus() {
        return newStatus;
    }
}
