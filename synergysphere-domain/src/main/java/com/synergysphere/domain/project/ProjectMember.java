package com.synergysphere.domain.project;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

/**
 * Project member value object representing a user's membership in a project
 */
public class ProjectMember {
    private final UUID projectId;
    private final UUID userId;
    private ProjectMemberRole role;
    private final LocalDateTime joinedAt;
    private UUID addedBy;
    private boolean isActive = true;
    
    // Granular permissions (can be customized per member)
    private boolean canEditTasks = true;
    private boolean canDeleteTasks = false;
    private boolean canInviteMembers = false;
    private boolean canEditProject = false;
    private boolean canManageColumns = false;
    private boolean canViewTimeTracking = true;
    private boolean canManageCustomFields = false;

    public ProjectMember(UUID projectId, UUID userId, ProjectMemberRole role) {
        this.projectId = projectId;
        this.userId = userId;
        this.role = role;
        this.joinedAt = LocalDateTime.now();
        this.isActive = true;
        
        // Set default permissions based on role
        setDefaultPermissions(role);
    }

    // Constructor for reconstruction from database
    public ProjectMember(UUID projectId, UUID userId, ProjectMemberRole role, LocalDateTime joinedAt, 
                        UUID addedBy, boolean isActive) {
        this.projectId = projectId;
        this.userId = userId;
        this.role = role;
        this.joinedAt = joinedAt;
        this.addedBy = addedBy;
        this.isActive = isActive;
        
        // Set default permissions based on role
        setDefaultPermissions(role);
    }

    public void updateRole(ProjectMemberRole newRole) {
        this.role = newRole;
        setDefaultPermissions(newRole);
    }

    public void setAddedBy(UUID addedBy) {
        this.addedBy = addedBy;
    }

    public void deactivate() {
        this.isActive = false;
    }

    public void activate() {
        this.isActive = true;
    }

    public void updatePermissions(boolean canEditTasks, boolean canDeleteTasks, boolean canInviteMembers,
                                 boolean canEditProject, boolean canManageColumns, boolean canViewTimeTracking,
                                 boolean canManageCustomFields) {
        this.canEditTasks = canEditTasks;
        this.canDeleteTasks = canDeleteTasks;
        this.canInviteMembers = canInviteMembers;
        this.canEditProject = canEditProject;
        this.canManageColumns = canManageColumns;
        this.canViewTimeTracking = canViewTimeTracking;
        this.canManageCustomFields = canManageCustomFields;
    }

    private void setDefaultPermissions(ProjectMemberRole role) {
        switch (role) {
            case OWNER:
                this.canEditTasks = true;
                this.canDeleteTasks = true;
                this.canInviteMembers = true;
                this.canEditProject = true;
                this.canManageColumns = true;
                this.canViewTimeTracking = true;
                this.canManageCustomFields = true;
                break;
            case ADMIN:
                this.canEditTasks = true;
                this.canDeleteTasks = true;
                this.canInviteMembers = true;
                this.canEditProject = true;
                this.canManageColumns = true;
                this.canViewTimeTracking = true;
                this.canManageCustomFields = true;
                break;
            case MEMBER:
                this.canEditTasks = true;
                this.canDeleteTasks = false;
                this.canInviteMembers = false;
                this.canEditProject = false;
                this.canManageColumns = false;
                this.canViewTimeTracking = true;
                this.canManageCustomFields = false;
                break;
            case VIEWER:
                this.canEditTasks = false;
                this.canDeleteTasks = false;
                this.canInviteMembers = false;
                this.canEditProject = false;
                this.canManageColumns = false;
                this.canViewTimeTracking = true;
                this.canManageCustomFields = false;
                break;
        }
    }

    // Query methods
    public boolean hasPermission(String permission) {
        switch (permission.toLowerCase()) {
            case "edit_tasks": return canEditTasks;
            case "delete_tasks": return canDeleteTasks;
            case "invite_members": return canInviteMembers;
            case "edit_project": return canEditProject;
            case "manage_columns": return canManageColumns;
            case "view_time_tracking": return canViewTimeTracking;
            case "manage_custom_fields": return canManageCustomFields;
            default: return false;
        }
    }

    public boolean isOwner() {
        return role == ProjectMemberRole.OWNER;
    }

    public boolean isAdmin() {
        return role == ProjectMemberRole.OWNER || role == ProjectMemberRole.ADMIN;
    }

    public boolean canManageOtherMembers() {
        return isAdmin();
    }

    // Getters
    public UUID getProjectId() { return projectId; }
    public UUID getUserId() { return userId; }
    public ProjectMemberRole getRole() { return role; }
    public LocalDateTime getJoinedAt() { return joinedAt; }
    public UUID getAddedBy() { return addedBy; }
    public boolean isActive() { return isActive; }
    public boolean canEditTasks() { return canEditTasks; }
    public boolean canDeleteTasks() { return canDeleteTasks; }
    public boolean canInviteMembers() { return canInviteMembers; }
    public boolean canEditProject() { return canEditProject; }
    public boolean canManageColumns() { return canManageColumns; }
    public boolean canViewTimeTracking() { return canViewTimeTracking; }
    public boolean canManageCustomFields() { return canManageCustomFields; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ProjectMember that = (ProjectMember) o;
        return Objects.equals(projectId, that.projectId) && Objects.equals(userId, that.userId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(projectId, userId);
    }

    @Override
    public String toString() {
        return "ProjectMember{" +
                "projectId=" + projectId +
                ", userId=" + userId +
                ", role=" + role +
                ", isActive=" + isActive +
                '}';
    }
}
