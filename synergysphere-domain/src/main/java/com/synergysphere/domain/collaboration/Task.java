package com.synergysphere.domain.collaboration;

import com.synergysphere.domain.shared.AggregateRoot;
import com.synergysphere.domain.collaboration.events.TaskCreatedEvent;
import com.synergysphere.domain.collaboration.events.TaskAssignedEvent;
import com.synergysphere.domain.collaboration.events.TaskStatusChangedEvent;
import com.synergysphere.domain.collaboration.valueobjects.TaskStatus;
import com.synergysphere.domain.collaboration.valueobjects.TaskPriority;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Task aggregate root for Collaboration bounded context
 */
public class Task extends AggregateRoot {
    private String title;
    private String description;
    private UUID projectId;
    private UUID assigneeId;
    private UUID createdById;
    private TaskStatus status;
    private TaskPriority priority;
    private LocalDateTime dueDate;
    private LocalDateTime completedAt;

    // Private constructor for JPA
    private Task() {
        super();
    }

    public Task(String title, String description, UUID projectId, UUID createdById, TaskPriority priority, LocalDateTime dueDate) {
        super();
        this.title = title;
        this.description = description;
        this.projectId = projectId;
        this.createdById = createdById;
        this.status = TaskStatus.TODO;
        this.priority = priority;
        this.dueDate = dueDate;
        
        addDomainEvent(new TaskCreatedEvent(getId(), title, projectId, createdById));
    }

    public void assignTo(UUID userId) {
        this.assigneeId = userId;
        markAsUpdated();
        addDomainEvent(new TaskAssignedEvent(getId(), userId));
    }

    public void startProgress() {
        if (status == TaskStatus.TODO) {
            this.status = TaskStatus.IN_PROGRESS;
            markAsUpdated();
            addDomainEvent(new TaskStatusChangedEvent(getId(), TaskStatus.IN_PROGRESS));
        }
    }

    public void complete() {
        if (status == TaskStatus.IN_PROGRESS) {
            this.status = TaskStatus.DONE;
            this.completedAt = LocalDateTime.now();
            markAsUpdated();
            addDomainEvent(new TaskStatusChangedEvent(getId(), TaskStatus.DONE));
        }
    }

    public void reopen() {
        if (status == TaskStatus.DONE) {
            this.status = TaskStatus.TODO;
            this.completedAt = null;
            markAsUpdated();
            addDomainEvent(new TaskStatusChangedEvent(getId(), TaskStatus.TODO));
        }
    }

    public void updatePriority(TaskPriority newPriority) {
        this.priority = newPriority;
        markAsUpdated();
    }

    public void updateDueDate(LocalDateTime newDueDate) {
        this.dueDate = newDueDate;
        markAsUpdated();
    }

    public boolean isOverdue() {
        return dueDate != null && LocalDateTime.now().isAfter(dueDate) && status != TaskStatus.DONE;
    }

    public boolean isAssigned() {
        return assigneeId != null;
    }

    // Getters
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public UUID getProjectId() { return projectId; }
    public UUID getAssigneeId() { return assigneeId; }
    public UUID getCreatedById() { return createdById; }
    public TaskStatus getStatus() { return status; }
    public TaskPriority getPriority() { return priority; }
    public LocalDateTime getDueDate() { return dueDate; }
    public LocalDateTime getCompletedAt() { return completedAt; }
}
