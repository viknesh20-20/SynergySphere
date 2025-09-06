package com.synergysphere.domain.project;

import com.synergysphere.domain.shared.AggregateRoot;
import com.synergysphere.domain.project.events.ProjectCreatedEvent;
import com.synergysphere.domain.project.events.ProjectMemberAddedEvent;
import com.synergysphere.domain.project.events.ProjectStatusChangedEvent;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

/**
 * Project aggregate root for Project Management bounded context
 * Represents a project with comprehensive ClickUp-inspired features
 */
public class Project extends AggregateRoot {
    
    // Basic information
    private String name;
    private String description;
    private String key; // Project key like "PROJ-001"
    
    // Organization
    private UUID teamId;
    private UUID ownerId;
    
    // Visual customization
    private String avatarUrl;
    private String coverImageUrl;
    private String color = "#3B82F6"; // Default blue color
    private String icon;
    
    // Status and progress
    private ProjectStatus status = ProjectStatus.PLANNING;
    private Integer progress = 0; // 0-100
    private ProjectPriority priority = ProjectPriority.MEDIUM;
    
    // Dates and time tracking
    private LocalDate startDate;
    private LocalDate dueDate;
    private LocalDateTime completedAt;
    
    // Settings
    private boolean isPublic = false;
    private boolean isArchived = false;
    private LocalDateTime archivedAt;
    private UUID archivedBy;
    
    // Metadata and budgeting
    private List<String> tags = new ArrayList<>();
    private String category;
    private BigDecimal budget;
    private Integer estimatedHours;
    private Integer actualHours = 0;
    
    // Custom fields (flexible storage)
    private Map<String, Object> customFields = new HashMap<>();
    
    // Members and columns
    private Set<ProjectMember> members = new HashSet<>();
    private List<ProjectColumn> columns = new ArrayList<>();
    
    // Private constructor for JPA
    private Project() {
        super();
    }
    
    public Project(String name, String description, String key, UUID teamId, UUID ownerId) {
        super();
        this.name = name;
        this.description = description;
        this.key = key;
        this.teamId = teamId;
        this.ownerId = ownerId;
        this.status = ProjectStatus.PLANNING;
        this.progress = 0;
        this.priority = ProjectPriority.MEDIUM;
        this.isPublic = false;
        this.isArchived = false;
        
        // Add owner as project member with owner role
        ProjectMember owner = new ProjectMember(getId(), ownerId, ProjectMemberRole.OWNER);
        this.members.add(owner);
        
        // Create default columns
        createDefaultColumns();
        
        addDomainEvent(new ProjectCreatedEvent(getId(), name, teamId, ownerId));
    }
    
    // Constructor for reconstruction from database
    public Project(UUID id, String name, String description, String key, UUID teamId, UUID ownerId,
                   ProjectStatus status, boolean isArchived) {
        super(id);
        this.name = name;
        this.description = description;
        this.key = key;
        this.teamId = teamId;
        this.ownerId = ownerId;
        this.status = status;
        this.isArchived = isArchived;
        this.members = new HashSet<>();
        this.columns = new ArrayList<>();
        // Don't add domain events for reconstruction
    }
    
    // Business methods
    public void updateBasicInfo(String name, String description) {
        this.name = name;
        this.description = description;
        markAsUpdated();
    }
    
    public void updateVisuals(String avatarUrl, String coverImageUrl, String color, String icon) {
        this.avatarUrl = avatarUrl;
        this.coverImageUrl = coverImageUrl;
        this.color = color;
        this.icon = icon;
        markAsUpdated();
    }
    
    public void updateStatus(ProjectStatus newStatus, UUID updatedBy) {
        if (this.status != newStatus) {
            ProjectStatus oldStatus = this.status;
            this.status = newStatus;
            
            if (newStatus == ProjectStatus.COMPLETED) {
                this.completedAt = LocalDateTime.now();
                this.progress = 100;
            } else if (oldStatus == ProjectStatus.COMPLETED) {
                this.completedAt = null;
            }
            
            markAsUpdated();
            addDomainEvent(new ProjectStatusChangedEvent(getId(), oldStatus, newStatus, updatedBy));
        }
    }
    
    public void updateProgress(Integer progress) {
        if (progress < 0 || progress > 100) {
            throw new IllegalArgumentException("Progress must be between 0 and 100");
        }
        this.progress = progress;
        
        // Auto-update status based on progress
        if (progress == 100 && status != ProjectStatus.COMPLETED) {
            updateStatus(ProjectStatus.COMPLETED, null);
        } else if (progress > 0 && status == ProjectStatus.PLANNING) {
            updateStatus(ProjectStatus.ACTIVE, null);
        }
        
        markAsUpdated();
    }
    
    public void updatePriority(ProjectPriority priority) {
        this.priority = priority;
        markAsUpdated();
    }
    
    public void updateDates(LocalDate startDate, LocalDate dueDate) {
        this.startDate = startDate;
        this.dueDate = dueDate;
        markAsUpdated();
    }
    
    public void updateBudget(BigDecimal budget, Integer estimatedHours) {
        this.budget = budget;
        this.estimatedHours = estimatedHours;
        markAsUpdated();
    }
    
    public void updateMetadata(List<String> tags, String category) {
        this.tags = new ArrayList<>(tags);
        this.category = category;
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
    
    public void addMember(UUID userId, ProjectMemberRole role, UUID addedBy) {
        if (hasMember(userId)) {
            throw new IllegalArgumentException("User is already a member of this project");
        }
        
        ProjectMember member = new ProjectMember(getId(), userId, role);
        member.setAddedBy(addedBy);
        this.members.add(member);
        
        markAsUpdated();
        addDomainEvent(new ProjectMemberAddedEvent(getId(), userId, role.name()));
    }
    
    public void removeMember(UUID userId, UUID removedBy) {
        if (userId.equals(ownerId)) {
            throw new IllegalArgumentException("Cannot remove project owner");
        }
        
        ProjectMember member = findMember(userId);
        if (member == null) {
            throw new IllegalArgumentException("User is not a member of this project");
        }
        
        this.members.remove(member);
        markAsUpdated();
    }
    
    public void updateMemberRole(UUID userId, ProjectMemberRole newRole, UUID updatedBy) {
        if (userId.equals(ownerId) && newRole != ProjectMemberRole.OWNER) {
            throw new IllegalArgumentException("Cannot change owner role");
        }
        
        ProjectMember member = findMember(userId);
        if (member == null) {
            throw new IllegalArgumentException("User is not a member of this project");
        }
        
        member.updateRole(newRole);
        markAsUpdated();
    }
    
    public void addColumn(String name, String description, String color, Integer position) {
        if (findColumnByName(name) != null) {
            throw new IllegalArgumentException("Column with this name already exists");
        }
        
        ProjectColumn column = new ProjectColumn(getId(), name, description, color, position);
        this.columns.add(column);
        
        // Reorder columns
        reorderColumns();
        markAsUpdated();
    }
    
    public void updateColumn(UUID columnId, String name, String description, String color) {
        ProjectColumn column = findColumn(columnId);
        if (column == null) {
            throw new IllegalArgumentException("Column not found");
        }
        
        column.update(name, description, color);
        markAsUpdated();
    }
    
    public void removeColumn(UUID columnId) {
        ProjectColumn column = findColumn(columnId);
        if (column == null) {
            throw new IllegalArgumentException("Column not found");
        }
        
        if (column.isDefault()) {
            throw new IllegalArgumentException("Cannot remove default column");
        }
        
        this.columns.remove(column);
        reorderColumns();
        markAsUpdated();
    }
    
    public void reorderColumns() {
        this.columns.sort(Comparator.comparing(ProjectColumn::getPosition));
        for (int i = 0; i < columns.size(); i++) {
            columns.get(i).updatePosition(i);
        }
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
    
    public void addActualHours(Integer hours) {
        this.actualHours += hours;
        markAsUpdated();
    }
    
    // Private helper methods
    private void createDefaultColumns() {
        this.columns.add(new ProjectColumn(getId(), "To Do", "Tasks to be started", "#6B7280", 0, true, false));
        this.columns.add(new ProjectColumn(getId(), "In Progress", "Tasks currently being worked on", "#3B82F6", 1, false, false));
        this.columns.add(new ProjectColumn(getId(), "Review", "Tasks under review", "#F59E0B", 2, false, false));
        this.columns.add(new ProjectColumn(getId(), "Done", "Completed tasks", "#10B981", 3, false, true));
    }
    
    // Query methods
    public boolean hasMember(UUID userId) {
        return members.stream().anyMatch(member -> member.getUserId().equals(userId));
    }
    
    public ProjectMember findMember(UUID userId) {
        return members.stream()
                .filter(member -> member.getUserId().equals(userId))
                .findFirst()
                .orElse(null);
    }
    
    public ProjectColumn findColumn(UUID columnId) {
        return columns.stream()
                .filter(column -> column.getId().equals(columnId))
                .findFirst()
                .orElse(null);
    }
    
    public ProjectColumn findColumnByName(String name) {
        return columns.stream()
                .filter(column -> column.getName().equals(name))
                .findFirst()
                .orElse(null);
    }
    
    public boolean isOwner(UUID userId) {
        return ownerId.equals(userId);
    }
    
    public boolean isAdmin(UUID userId) {
        ProjectMember member = findMember(userId);
        return member != null && (member.getRole() == ProjectMemberRole.OWNER || member.getRole() == ProjectMemberRole.ADMIN);
    }
    
    public boolean canEditProject(UUID userId) {
        return isAdmin(userId);
    }
    
    public boolean canManageMembers(UUID userId) {
        return isAdmin(userId);
    }
    
    public boolean canManageColumns(UUID userId) {
        ProjectMember member = findMember(userId);
        return member != null && member.canManageColumns();
    }
    
    public boolean isOverdue() {
        return dueDate != null && LocalDate.now().isAfter(dueDate) && status != ProjectStatus.COMPLETED;
    }
    
    public boolean isOnTrack() {
        if (dueDate == null || startDate == null) return true;
        
        long totalDays = startDate.until(dueDate).getDays();
        long elapsedDays = startDate.until(LocalDate.now()).getDays();
        
        if (totalDays <= 0) return true;
        
        double expectedProgress = (double) elapsedDays / totalDays * 100;
        return progress >= expectedProgress * 0.9; // 10% tolerance
    }
    
    // Getters
    public String getName() { return name; }
    public String getDescription() { return description; }
    public String getKey() { return key; }
    public UUID getTeamId() { return teamId; }
    public UUID getOwnerId() { return ownerId; }
    public String getAvatarUrl() { return avatarUrl; }
    public String getCoverImageUrl() { return coverImageUrl; }
    public String getColor() { return color; }
    public String getIcon() { return icon; }
    public ProjectStatus getStatus() { return status; }
    public Integer getProgress() { return progress; }
    public ProjectPriority getPriority() { return priority; }
    public LocalDate getStartDate() { return startDate; }
    public LocalDate getDueDate() { return dueDate; }
    public LocalDateTime getCompletedAt() { return completedAt; }
    public boolean isPublic() { return isPublic; }
    public boolean isArchived() { return isArchived; }
    public LocalDateTime getArchivedAt() { return archivedAt; }
    public UUID getArchivedBy() { return archivedBy; }
    public List<String> getTags() { return new ArrayList<>(tags); }
    public String getCategory() { return category; }
    public BigDecimal getBudget() { return budget; }
    public Integer getEstimatedHours() { return estimatedHours; }
    public Integer getActualHours() { return actualHours; }
    public Map<String, Object> getCustomFields() { return new HashMap<>(customFields); }
    public Set<ProjectMember> getMembers() { return new HashSet<>(members); }
    public List<ProjectColumn> getColumns() { return new ArrayList<>(columns); }
}
