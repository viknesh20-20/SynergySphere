package com.synergysphere.domain.task.events;

import com.synergysphere.domain.shared.DomainEvent;

import java.util.UUID;

/**
 * Domain event fired when a new task is created
 */
public class TaskCreatedEvent extends DomainEvent {
    private final UUID taskId;
    private final String taskTitle;
    private final UUID projectId;
    private final UUID reporterId;

    public TaskCreatedEvent(UUID taskId, String taskTitle, UUID projectId, UUID reporterId) {
        super(taskId);
        this.taskId = taskId;
        this.taskTitle = taskTitle;
        this.projectId = projectId;
        this.reporterId = reporterId;
    }

    public UUID getTaskId() {
        return taskId;
    }

    public String getTaskTitle() {
        return taskTitle;
    }

    public UUID getProjectId() {
        return projectId;
    }

    public UUID getReporterId() {
        return reporterId;
    }

    @Override
    public String toString() {
        return "TaskCreatedEvent{" +
                "taskId=" + taskId +
                ", taskTitle='" + taskTitle + '\'' +
                ", projectId=" + projectId +
                ", reporterId=" + reporterId +
                ", occurredOn=" + getOccurredOn() +
                '}';
    }
}
