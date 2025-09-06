package com.synergysphere.domain.task;

import com.synergysphere.domain.shared.AggregateRoot;
import com.synergysphere.domain.task.events.TaskCreatedEvent;
import com.synergysphere.domain.task.events.TaskAssignedEvent;
import com.synergysphere.domain.task.events.TaskStatusChangedEvent;
import com.synergysphere.domain.task.events.TaskCompletedEvent;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

/**
 * Task aggregate root for Task Management bounded context
 * Comprehensive ClickUp-inspired task management
 */
public class Task extends AggregateRoot {
    
    // Basic information
    private String title;
    private String description;
    private String key; // Task key like "TASK-001"
    
    // Organization
    private UUID projectId;
    private UUID columnId;
    
    // Assignment and reporting
    private UUID assigneeId;
    private UUID reporterId;
    
    // Status and priority
    private TaskStatus status = TaskStatus.TODO;
    private TaskPriority priority = TaskPriority.MEDIUM;
    
    // Dates and time tracking
    private LocalDateTime dueDate;
    private LocalDateTime startDate;
    private LocalDateTime completedAt;
    
    // Progress and estimation
    private Integer progress = 0; // 0-100
    private Integer estimatedHours;
    private Integer actualHours = 0;
    private Integer storyPoints;
    
    // Visual customization
    private String color;
    
    // Hierarchy and relationships
    private UUID parentTaskId;
    private Integer position; // Position within column
    
    // Flags and metadata
    private boolean isBlocked = false;
    private String blockedReason;
    private boolean isFlagged = false;
    private boolean isArchived = false;
    private LocalDateTime archivedAt;
    private UUID archivedBy;
    
    // Custom fields (flexible storage)
    private Map<String, Object> customFields = new HashMap<>();
    
    // Collections
    private Set<UUID> labelIds = new HashSet<>();
    private Set<UUID> watcherIds = new HashSet<>();
    private List<TaskComment> comments = new ArrayList<>();
    private List<TaskTimeEntry> timeEntries = new ArrayList<>();
    private Set<TaskDependency> dependencies = new HashSet<>();
    
    // Private constructor for JPA
    private Task() {
        super();
    }
    
    public Task(String title, String description, String key, UUID projectId, UUID columnId, UUID reporterId) {
        super();
        this.title = title;
        this.description = description;
        this.key = key;
        this.projectId = projectId;
        this.columnId = columnId;
        this.reporterId = reporterId;
        this.status = TaskStatus.TODO;
        this.priority = TaskPriority.MEDIUM;
        this.progress = 0;
        this.isBlocked = false;
        this.isFlagged = false;
        this.isArchived = false;
        this.actualHours = 0;
        
        // Add reporter as watcher by default
        this.watcherIds.add(reporterId);
        
        addDomainEvent(new TaskCreatedEvent(getId(), title, projectId, reporterId));
    }
    
    // Constructor for reconstruction from database
    public Task(UUID id, String title, String description, String key, UUID projectId, UUID columnId,
                UUID assigneeId, UUID reporterId, TaskStatus status, TaskPriority priority, boolean isArchived) {
        super(id);
        this.title = title;
        this.description = description;
        this.key = key;
        this.projectId = projectId;
        this.columnId = columnId;
        this.assigneeId = assigneeId;
        this.reporterId = reporterId;
        this.status = status;
        this.priority = priority;
        this.isArchived = isArchived;
        this.labelIds = new HashSet<>();
        this.watcherIds = new HashSet<>();
        this.comments = new ArrayList<>();
        this.timeEntries = new ArrayList<>();
        this.dependencies = new HashSet<>();
        this.customFields = new HashMap<>();
        // Don't add domain events for reconstruction
    }
    
    // Business methods
    public void updateBasicInfo(String title, String description) {
        this.title = title;
        this.description = description;
        markAsUpdated();
    }
    
    public void assignTo(UUID assigneeId, UUID assignedBy) {
        UUID oldAssignee = this.assigneeId;
        this.assigneeId = assigneeId;
        
        // Add assignee as watcher
        if (assigneeId != null) {
            this.watcherIds.add(assigneeId);
        }
        
        markAsUpdated();
        addDomainEvent(new TaskAssignedEvent(getId(), oldAssignee, assigneeId, assignedBy));
    }
    
    public void unassign() {
        UUID oldAssignee = this.assigneeId;
        this.assigneeId = null;
        markAsUpdated();
        addDomainEvent(new TaskAssignedEvent(getId(), oldAssignee, null, null));
    }
    
    public void updateStatus(TaskStatus newStatus, UUID updatedBy) {
        if (this.status != newStatus) {
            TaskStatus oldStatus = this.status;
            this.status = newStatus;
            
            if (newStatus == TaskStatus.DONE) {
                this.completedAt = LocalDateTime.now();
                this.progress = 100;
                addDomainEvent(new TaskCompletedEvent(getId(), assigneeId, updatedBy));
            } else if (oldStatus == TaskStatus.DONE) {
                this.completedAt = null;
            }
            
            markAsUpdated();
            addDomainEvent(new TaskStatusChangedEvent(getId(), oldStatus, newStatus, updatedBy));
        }
    }
    
    public void updatePriority(TaskPriority priority) {
        this.priority = priority;
        markAsUpdated();
    }
    
    public void updateProgress(Integer progress) {
        if (progress < 0 || progress > 100) {
            throw new IllegalArgumentException("Progress must be between 0 and 100");
        }
        this.progress = progress;
        
        // Auto-update status based on progress
        if (progress == 100 && status != TaskStatus.DONE) {
            updateStatus(TaskStatus.DONE, null);
        } else if (progress > 0 && status == TaskStatus.TODO) {
            updateStatus(TaskStatus.IN_PROGRESS, null);
        }
        
        markAsUpdated();
    }
    
    public void updateDates(LocalDateTime startDate, LocalDateTime dueDate) {
        this.startDate = startDate;
        this.dueDate = dueDate;
        markAsUpdated();
    }
    
    public void updateEstimation(Integer estimatedHours, Integer storyPoints) {
        this.estimatedHours = estimatedHours;
        this.storyPoints = storyPoints;
        markAsUpdated();
    }
    
    public void updateVisuals(String color) {
        this.color = color;
        markAsUpdated();
    }
    
    public void moveToColumn(UUID newColumnId, Integer newPosition) {
        this.columnId = newColumnId;
        this.position = newPosition;
        markAsUpdated();
    }
    
    public void updatePosition(Integer position) {
        this.position = position;
        markAsUpdated();
    }
    
    public void setParentTask(UUID parentTaskId) {
        this.parentTaskId = parentTaskId;
        markAsUpdated();
    }
    
    public void removeParentTask() {
        this.parentTaskId = null;
        markAsUpdated();
    }
    
    public void block(String reason) {
        this.isBlocked = true;
        this.blockedReason = reason;
        markAsUpdated();
    }
    
    public void unblock() {
        this.isBlocked = false;
        this.blockedReason = null;
        markAsUpdated();
    }
    
    public void flag() {
        this.isFlagged = true;
        markAsUpdated();
    }
    
    public void unflag() {
        this.isFlagged = false;
        markAsUpdated();
    }
    
    public void archive(UUID archivedBy) {
        if (!isArchived) {
            this.isArchived = true;
            this.archivedAt = LocalDateTime.now();
            this.archivedBy = archivedBy;
            markAsUpdated();
        }
    }
    
    public void unarchive() {
        if (isArchived) {
            this.isArchived = false;
            this.archivedAt = null;
            this.archivedBy = null;
            markAsUpdated();
        }
    }
    
    public void addLabel(UUID labelId) {
        this.labelIds.add(labelId);
        markAsUpdated();
    }
    
    public void removeLabel(UUID labelId) {
        this.labelIds.remove(labelId);
        markAsUpdated();
    }
    
    public void addWatcher(UUID userId) {
        this.watcherIds.add(userId);
        markAsUpdated();
    }
    
    public void removeWatcher(UUID userId) {
        this.watcherIds.remove(userId);
        markAsUpdated();
    }
    
    public void addComment(String content, UUID userId) {
        TaskComment comment = new TaskComment(getId(), content, userId);
        this.comments.add(comment);
        markAsUpdated();
    }
    
    public void addTimeEntry(String description, BigDecimal hoursSpent, UUID userId, boolean isBillable) {
        TaskTimeEntry timeEntry = new TaskTimeEntry(getId(), description, hoursSpent, userId, isBillable);
        this.timeEntries.add(timeEntry);
        this.actualHours += hoursSpent.intValue();
        markAsUpdated();
    }
    
    public void addDependency(UUID dependencyTaskId, TaskDependencyType type) {
        TaskDependency dependency = new TaskDependency(getId(), dependencyTaskId, type);
        this.dependencies.add(dependency);
        markAsUpdated();
    }
    
    public void removeDependency(UUID dependencyTaskId) {
        this.dependencies.removeIf(dep -> dep.getDependencyTaskId().equals(dependencyTaskId));
        markAsUpdated();
    }
    
    public void updateCustomField(String fieldName, Object value) {
        this.customFields.put(fieldName, value);
        markAsUpdated();
    }
    
    public void removeCustomField(String fieldName) {
        this.customFields.remove(fieldName);
        markAsUpdated();
    }
    
    // Query methods
    public boolean isAssignedTo(UUID userId) {
        return assigneeId != null && assigneeId.equals(userId);
    }
    
    public boolean isReportedBy(UUID userId) {
        return reporterId.equals(userId);
    }
    
    public boolean isWatchedBy(UUID userId) {
        return watcherIds.contains(userId);
    }
    
    public boolean hasLabel(UUID labelId) {
        return labelIds.contains(labelId);
    }
    
    public boolean isOverdue() {
        return dueDate != null && LocalDateTime.now().isAfter(dueDate) && status != TaskStatus.DONE;
    }
    
    public boolean isCompleted() {
        return status == TaskStatus.DONE;
    }
    
    public boolean isInProgress() {
        return status == TaskStatus.IN_PROGRESS;
    }
    
    public boolean hasSubtasks() {
        // This would need to be determined by querying for tasks with this task as parent
        return false; // Placeholder
    }
    
    public boolean canBeCompleted() {
        return !isBlocked && status != TaskStatus.DONE;
    }
    
    public int getTotalTimeSpent() {
        return timeEntries.stream()
                .mapToInt(entry -> entry.getHoursSpent().intValue())
                .sum();
    }
    
    public BigDecimal getBillableTimeSpent() {
        return timeEntries.stream()
                .filter(TaskTimeEntry::isBillable)
                .map(TaskTimeEntry::getHoursSpent)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
    
    // Getters
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getKey() { return key; }
    public UUID getProjectId() { return projectId; }
    public UUID getColumnId() { return columnId; }
    public UUID getAssigneeId() { return assigneeId; }
    public UUID getReporterId() { return reporterId; }
    public TaskStatus getStatus() { return status; }
    public TaskPriority getPriority() { return priority; }
    public LocalDateTime getDueDate() { return dueDate; }
    public LocalDateTime getStartDate() { return startDate; }
    public LocalDateTime getCompletedAt() { return completedAt; }
    public Integer getProgress() { return progress; }
    public Integer getEstimatedHours() { return estimatedHours; }
    public Integer getActualHours() { return actualHours; }
    public Integer getStoryPoints() { return storyPoints; }
    public String getColor() { return color; }
    public UUID getParentTaskId() { return parentTaskId; }
    public Integer getPosition() { return position; }
    public boolean isBlocked() { return isBlocked; }
    public String getBlockedReason() { return blockedReason; }
    public boolean isFlagged() { return isFlagged; }
    public boolean isArchived() { return isArchived; }
    public LocalDateTime getArchivedAt() { return archivedAt; }
    public UUID getArchivedBy() { return archivedBy; }
    public Map<String, Object> getCustomFields() { return new HashMap<>(customFields); }
    public Set<UUID> getLabelIds() { return new HashSet<>(labelIds); }
    public Set<UUID> getWatcherIds() { return new HashSet<>(watcherIds); }
    public List<TaskComment> getComments() { return new ArrayList<>(comments); }
    public List<TaskTimeEntry> getTimeEntries() { return new ArrayList<>(timeEntries); }
    public Set<TaskDependency> getDependencies() { return new HashSet<>(dependencies); }
}
