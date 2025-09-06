package com.synergysphere.domain.project.events;

import com.synergysphere.domain.shared.DomainEvent;

import java.util.UUID;

/**
 * Domain event fired when a member is added to a project
 */
public class ProjectMemberAddedEvent extends DomainEvent {
    private final UUID projectId;
    private final UUID userId;
    private final String role;

    public ProjectMemberAddedEvent(UUID projectId, UUID userId, String role) {
        super(projectId);
        this.projectId = projectId;
        this.userId = userId;
        this.role = role;
    }

    public UUID getProjectId() {
        return projectId;
    }

    public UUID getUserId() {
        return userId;
    }

    public String getRole() {
        return role;
    }

    @Override
    public String toString() {
        return "ProjectMemberAddedEvent{" +
                "projectId=" + projectId +
                ", userId=" + userId +
                ", role='" + role + '\'' +
                ", occurredOn=" + getOccurredOn() +
                '}';
    }
}
