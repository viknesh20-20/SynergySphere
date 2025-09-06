package com.synergysphere.domain.collaboration.events;

import com.synergysphere.domain.shared.DomainEvent;

import java.util.UUID;

/**
 * Domain event fired when a project is created
 */
public class ProjectCreatedEvent extends DomainEvent {
    private final String projectName;
    private final UUID teamId;
    private final UUID ownerId;

    public ProjectCreatedEvent(UUID projectId, String projectName, UUID teamId, UUID ownerId) {
        super(projectId);
        this.projectName = projectName;
        this.teamId = teamId;
        this.ownerId = ownerId;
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
}
