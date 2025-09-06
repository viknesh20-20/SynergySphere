package com.synergysphere.domain.collaboration.events;

import com.synergysphere.domain.shared.DomainEvent;
import com.synergysphere.domain.collaboration.valueobjects.ProjectStatus;

import java.util.UUID;

/**
 * Domain event fired when a project status changes
 */
public class ProjectStatusChangedEvent extends DomainEvent {
    private final ProjectStatus newStatus;

    public ProjectStatusChangedEvent(UUID projectId, ProjectStatus newStatus) {
        super(projectId);
        this.newStatus = newStatus;
    }

    public ProjectStatus getNewStatus() {
        return newStatus;
    }
}
