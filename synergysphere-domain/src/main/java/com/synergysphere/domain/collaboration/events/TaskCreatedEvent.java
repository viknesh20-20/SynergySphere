package com.synergysphere.domain.collaboration.events;

import com.synergysphere.domain.shared.DomainEvent;

import java.util.UUID;

/**
 * Domain event fired when a task is created
 */
public class TaskCreatedEvent extends DomainEvent {
    private final String taskTitle;
    private final UUID projectId;
    private final UUID createdById;

    public TaskCreatedEvent(UUID taskId, String taskTitle, UUID projectId, UUID createdById) {
        super(taskId);
        this.taskTitle = taskTitle;
        this.projectId = projectId;
        this.createdById = createdById;
    }

    public String getTaskTitle() {
        return taskTitle;
    }

    public UUID getProjectId() {
        return projectId;
    }

    public UUID getCreatedById() {
        return createdById;
    }
}
