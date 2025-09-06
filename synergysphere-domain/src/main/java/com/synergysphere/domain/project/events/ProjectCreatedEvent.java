package com.synergysphere.domain.project.events;

import com.synergysphere.domain.shared.DomainEvent;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Domain event fired when a new project is created
 */
public class ProjectCreatedEvent extends DomainEvent {
    private final UUID projectId;
    private final String projectName;
    private final UUID teamId;
    private final UUID ownerId;

    public ProjectCreatedEvent(UUID projectId, String projectName, UUID teamId, UUID ownerId) {
        super(projectId);
        this.projectId = projectId;
        this.projectName = projectName;
        this.teamId = teamId;
        this.ownerId = ownerId;
    }

    public UUID getProjectId() {
        return projectId;
    }

    public String getProjectName() {
        return projectName;
    }

    public UUID getTeamId() {
        return teamId;
    }

    public UUID getOwnerId() {
        return ownerId;
    }

    @Override
    public String toString() {
        return "ProjectCreatedEvent{" +
                "projectId=" + projectId +
                ", projectName='" + projectName + '\'' +
                ", teamId=" + teamId +
                ", ownerId=" + ownerId +
                ", occurredOn=" + getOccurredOn() +
                '}';
    }
}
