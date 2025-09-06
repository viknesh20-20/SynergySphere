package com.synergysphere.domain.project.events;

import com.synergysphere.domain.project.ProjectStatus;
import com.synergysphere.domain.shared.DomainEvent;

import java.util.UUID;

/**
 * Domain event fired when a project status changes
 */
public class ProjectStatusChangedEvent extends DomainEvent {
    private final UUID projectId;
    private final ProjectStatus oldStatus;
    private final ProjectStatus newStatus;
    private final UUID changedBy;

    public ProjectStatusChangedEvent(UUID projectId, ProjectStatus oldStatus, ProjectStatus newStatus, UUID changedBy) {
        super(projectId);
        this.projectId = projectId;
        this.oldStatus = oldStatus;
        this.newStatus = newStatus;
        this.changedBy = changedBy;
    }

    public UUID getProjectId() {
        return projectId;
    }

    public ProjectStatus getOldStatus() {
        return oldStatus;
    }

    public ProjectStatus getNewStatus() {
        return newStatus;
    }

    public UUID getChangedBy() {
        return changedBy;
    }

    @Override
    public String toString() {
        return "ProjectStatusChangedEvent{" +
                "projectId=" + projectId +
                ", oldStatus=" + oldStatus +
                ", newStatus=" + newStatus +
                ", changedBy=" + changedBy +
                ", occurredOn=" + getOccurredOn() +
                '}';
    }
}
