package com.synergysphere.domain.project;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

/**
 * Project column value object representing a Kanban column/list in a project
 */
public class ProjectColumn {
    private final UUID id;
    private final UUID projectId;
    private String name;
    private String description;
    private String color;
    private Integer position;
    
    // Column settings
    private boolean isCollapsed = false;
    private Integer taskLimit;
    
    // Workflow configuration
    private boolean isDefault = false;
    private boolean isCompleted = false; // Tasks in this column are considered completed
    private String autoAssignStatus; // Auto-assign task status when moved to this column
    
    // Audit fields
    private final LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private UUID createdBy;

    public ProjectColumn(UUID projectId, String name, String description, String color, Integer position) {
        this.id = UUID.randomUUID();
        this.projectId = projectId;
        this.name = name;
        this.description = description;
        this.color = color;
        this.position = position;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        this.isCollapsed = false;
        this.isDefault = false;
        this.isCompleted = false;
    }

    // Constructor with additional settings
    public ProjectColumn(UUID projectId, String name, String description, String color, Integer position,
                        boolean isDefault, boolean isCompleted) {
        this(projectId, name, description, color, position);
        this.isDefault = isDefault;
        this.isCompleted = isCompleted;
    }

    // Constructor for reconstruction from database
    public ProjectColumn(UUID id, UUID projectId, String name, String description, String color, Integer position,
                        boolean isCollapsed, Integer taskLimit, boolean isDefault, boolean isCompleted,
                        String autoAssignStatus, LocalDateTime createdAt, LocalDateTime updatedAt, UUID createdBy) {
        this.id = id;
        this.projectId = projectId;
        this.name = name;
        this.description = description;
        this.color = color;
        this.position = position;
        this.isCollapsed = isCollapsed;
        this.taskLimit = taskLimit;
        this.isDefault = isDefault;
        this.isCompleted = isCompleted;
        this.autoAssignStatus = autoAssignStatus;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.createdBy = createdBy;
    }

    // Business methods
    public void update(String name, String description, String color) {
        this.name = name;
        this.description = description;
        this.color = color;
        this.updatedAt = LocalDateTime.now();
    }

    public void updatePosition(Integer position) {
        this.position = position;
        this.updatedAt = LocalDateTime.now();
    }

    public void updateSettings(boolean isCollapsed, Integer taskLimit) {
        this.isCollapsed = isCollapsed;
        this.taskLimit = taskLimit;
        this.updatedAt = LocalDateTime.now();
    }

    public void updateWorkflowSettings(boolean isCompleted, String autoAssignStatus) {
        this.isCompleted = isCompleted;
        this.autoAssignStatus = autoAssignStatus;
        this.updatedAt = LocalDateTime.now();
    }

    public void collapse() {
        this.isCollapsed = true;
        this.updatedAt = LocalDateTime.now();
    }

    public void expand() {
        this.isCollapsed = false;
        this.updatedAt = LocalDateTime.now();
    }

    public void setTaskLimit(Integer limit) {
        this.taskLimit = limit;
        this.updatedAt = LocalDateTime.now();
    }

    public void removeTaskLimit() {
        this.taskLimit = null;
        this.updatedAt = LocalDateTime.now();
    }

    public void setCreatedBy(UUID createdBy) {
        this.createdBy = createdBy;
    }

    // Query methods
    public boolean hasTaskLimit() {
        return taskLimit != null && taskLimit > 0;
    }

    public boolean canAcceptMoreTasks(int currentTaskCount) {
        return !hasTaskLimit() || currentTaskCount < taskLimit;
    }

    public boolean isFirstColumn() {
        return position == 0;
    }

    public boolean isLastColumn() {
        // This would need to be determined by the project context
        return isCompleted;
    }

    public boolean shouldAutoAssignStatus() {
        return autoAssignStatus != null && !autoAssignStatus.trim().isEmpty();
    }

    // Getters
    public UUID getId() { return id; }
    public UUID getProjectId() { return projectId; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public String getColor() { return color; }
    public Integer getPosition() { return position; }
    public boolean isCollapsed() { return isCollapsed; }
    public Integer getTaskLimit() { return taskLimit; }
    public boolean isDefault() { return isDefault; }
    public boolean isCompleted() { return isCompleted; }
    public String getAutoAssignStatus() { return autoAssignStatus; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public UUID getCreatedBy() { return createdBy; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ProjectColumn that = (ProjectColumn) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "ProjectColumn{" +
                "id=" + id +
                ", projectId=" + projectId +
                ", name='" + name + '\'' +
                ", position=" + position +
                ", isDefault=" + isDefault +
                ", isCompleted=" + isCompleted +
                '}';
    }
}
