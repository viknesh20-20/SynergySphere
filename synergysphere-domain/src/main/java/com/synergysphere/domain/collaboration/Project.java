package com.synergysphere.domain.collaboration;

import com.synergysphere.domain.shared.AggregateRoot;
import com.synergysphere.domain.collaboration.events.ProjectCreatedEvent;
import com.synergysphere.domain.collaboration.events.ProjectStatusChangedEvent;
import com.synergysphere.domain.collaboration.valueobjects.ProjectStatus;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Project aggregate root for Collaboration bounded context
 */
public class Project extends AggregateRoot {
    private String name;
    private String description;
    private UUID teamId;
    private UUID ownerId;
    private ProjectStatus status;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private LocalDateTime deadline;

    // Private constructor for JPA
    private Project() {
        super();
    }

    public Project(String name, String description, UUID teamId, UUID ownerId, LocalDateTime deadline) {
        super();
        this.name = name;
        this.description = description;
        this.teamId = teamId;
        this.ownerId = ownerId;
        this.status = ProjectStatus.PLANNING;
        this.startDate = LocalDateTime.now();
        this.deadline = deadline;
        
        addDomainEvent(new ProjectCreatedEvent(getId(), name, teamId, ownerId));
    }

    public void start() {
        if (status == ProjectStatus.PLANNING) {
            this.status = ProjectStatus.IN_PROGRESS;
            this.startDate = LocalDateTime.now();
            markAsUpdated();
            addDomainEvent(new ProjectStatusChangedEvent(getId(), ProjectStatus.IN_PROGRESS));
        }
    }

    public void complete() {
        if (status == ProjectStatus.IN_PROGRESS) {
            this.status = ProjectStatus.COMPLETED;
            this.endDate = LocalDateTime.now();
            markAsUpdated();
            addDomainEvent(new ProjectStatusChangedEvent(getId(), ProjectStatus.COMPLETED));
        }
    }

    public void cancel() {
        if (status != ProjectStatus.COMPLETED) {
            this.status = ProjectStatus.CANCELLED;
            this.endDate = LocalDateTime.now();
            markAsUpdated();
            addDomainEvent(new ProjectStatusChangedEvent(getId(), ProjectStatus.CANCELLED));
        }
    }

    public void updateDeadline(LocalDateTime newDeadline) {
        this.deadline = newDeadline;
        markAsUpdated();
    }

    public boolean isOverdue() {
        return deadline != null && LocalDateTime.now().isAfter(deadline) && status != ProjectStatus.COMPLETED;
    }

    // Getters
    public String getName() { return name; }
    public String getDescription() { return description; }
    public UUID getTeamId() { return teamId; }
    public UUID getOwnerId() { return ownerId; }
    public ProjectStatus getStatus() { return status; }
    public LocalDateTime getStartDate() { return startDate; }
    public LocalDateTime getEndDate() { return endDate; }
    public LocalDateTime getDeadline() { return deadline; }
}
