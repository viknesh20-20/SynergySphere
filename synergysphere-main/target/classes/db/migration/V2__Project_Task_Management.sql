-- SynergySphere Project and Task Management Migration
-- Version: 2.0.0
-- Description: Add comprehensive project and task management features

-- ============================================================================
-- PROJECT MANAGEMENT (ClickUp-inspired)
-- ============================================================================

-- Enhanced projects table with comprehensive metadata
CREATE TABLE projects (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    name VARCHAR(255) NOT NULL,
    description TEXT,
    key VARCHAR(20) NOT NULL, -- Project key like "PROJ-001"
    
    -- Organization
    team_id UUID NOT NULL REFERENCES teams(id) ON DELETE CASCADE,
    owner_id UUID NOT NULL REFERENCES users(id),
    
    -- Visual customization
    avatar_url VARCHAR(500),
    cover_image_url VARCHAR(500),
    color VARCHAR(7) DEFAULT '#3B82F6', -- Hex color
    icon VARCHAR(50),
    
    -- Status and progress
    status VARCHAR(50) DEFAULT 'planning' CHECK (status IN ('planning', 'active', 'on-hold', 'completed', 'cancelled')),
    progress INTEGER DEFAULT 0 CHECK (progress >= 0 AND progress <= 100),
    priority VARCHAR(20) DEFAULT 'medium' CHECK (priority IN ('low', 'medium', 'high', 'urgent')),
    
    -- Dates and time tracking
    start_date DATE,
    due_date DATE,
    completed_at TIMESTAMP WITH TIME ZONE,
    
    -- Settings
    is_public BOOLEAN DEFAULT false,
    is_archived BOOLEAN DEFAULT false,
    archived_at TIMESTAMP WITH TIME ZONE,
    archived_by UUID REFERENCES users(id),
    
    -- Metadata and budgeting
    tags TEXT[] DEFAULT '{}',
    category VARCHAR(100),
    budget DECIMAL(15,2),
    estimated_hours INTEGER,
    actual_hours INTEGER DEFAULT 0,
    
    -- Custom fields (flexible JSONB storage)
    custom_fields JSONB DEFAULT '{}',
    
    -- Audit fields
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    created_by UUID REFERENCES users(id),
    updated_by UUID REFERENCES users(id),
    version BIGINT DEFAULT 0,
    
    UNIQUE(team_id, key)
);

-- Project members with granular permissions
CREATE TABLE project_members (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    project_id UUID NOT NULL REFERENCES projects(id) ON DELETE CASCADE,
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    role VARCHAR(50) NOT NULL DEFAULT 'member' CHECK (role IN ('owner', 'admin', 'member', 'viewer')),
    joined_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    added_by UUID REFERENCES users(id),
    is_active BOOLEAN DEFAULT true,
    
    -- Granular permissions
    can_edit_tasks BOOLEAN DEFAULT true,
    can_delete_tasks BOOLEAN DEFAULT false,
    can_invite_members BOOLEAN DEFAULT false,
    can_edit_project BOOLEAN DEFAULT false,
    can_manage_columns BOOLEAN DEFAULT false,
    can_view_time_tracking BOOLEAN DEFAULT true,
    can_manage_custom_fields BOOLEAN DEFAULT false,
    
    UNIQUE(project_id, user_id)
);

-- Project columns/lists (ClickUp Lists equivalent)
CREATE TABLE project_columns (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    project_id UUID NOT NULL REFERENCES projects(id) ON DELETE CASCADE,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    color VARCHAR(7) DEFAULT '#6B7280',
    position INTEGER NOT NULL,
    
    -- Column settings
    is_collapsed BOOLEAN DEFAULT false,
    task_limit INTEGER,
    
    -- Workflow configuration
    is_default BOOLEAN DEFAULT false,
    is_completed BOOLEAN DEFAULT false, -- Tasks in this column are considered completed
    auto_assign_status VARCHAR(50), -- Auto-assign task status when moved to this column
    
    -- Audit fields
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    created_by UUID REFERENCES users(id),
    updated_by UUID REFERENCES users(id),
    
    UNIQUE(project_id, position),
    UNIQUE(project_id, name)
);

-- ============================================================================
-- TASK MANAGEMENT (ClickUp Tasks)
-- ============================================================================

-- Task labels/tags for categorization
CREATE TABLE task_labels (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    name VARCHAR(100) NOT NULL,
    color VARCHAR(7) DEFAULT '#6B7280',
    description TEXT,
    team_id UUID NOT NULL REFERENCES teams(id) ON DELETE CASCADE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    created_by UUID REFERENCES users(id),
    
    UNIQUE(team_id, name)
);

-- Comprehensive tasks table
CREATE TABLE tasks (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    title VARCHAR(255) NOT NULL,
    description TEXT,
    key VARCHAR(20) NOT NULL, -- Task key like "TASK-001"
    
    -- Organization
    project_id UUID NOT NULL REFERENCES projects(id) ON DELETE CASCADE,
    column_id UUID NOT NULL REFERENCES project_columns(id),
    
    -- Assignment and reporting
    assignee_id UUID REFERENCES users(id),
    reporter_id UUID NOT NULL REFERENCES users(id),
    
    -- Status and priority
    status VARCHAR(50) DEFAULT 'todo' CHECK (status IN ('todo', 'in-progress', 'review', 'done', 'cancelled')),
    priority VARCHAR(20) DEFAULT 'medium' CHECK (priority IN ('low', 'medium', 'high', 'urgent')),
    
    -- Dates and time tracking
    due_date TIMESTAMP WITH TIME ZONE,
    start_date TIMESTAMP WITH TIME ZONE,
    completed_at TIMESTAMP WITH TIME ZONE,
    
    -- Progress and estimation
    progress INTEGER DEFAULT 0 CHECK (progress >= 0 AND progress <= 100),
    estimated_hours INTEGER,
    actual_hours INTEGER DEFAULT 0,
    story_points INTEGER,
    
    -- Visual customization
    color VARCHAR(7),
    
    -- Hierarchy and relationships
    parent_task_id UUID REFERENCES tasks(id),
    position INTEGER NOT NULL, -- Position within column
    
    -- Flags and metadata
    is_blocked BOOLEAN DEFAULT false,
    blocked_reason TEXT,
    is_flagged BOOLEAN DEFAULT false,
    is_archived BOOLEAN DEFAULT false,
    archived_at TIMESTAMP WITH TIME ZONE,
    archived_by UUID REFERENCES users(id),
    
    -- Custom fields (flexible JSONB storage)
    custom_fields JSONB DEFAULT '{}',
    
    -- Audit fields
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    created_by UUID REFERENCES users(id),
    updated_by UUID REFERENCES users(id),
    version BIGINT DEFAULT 0,
    
    UNIQUE(project_id, key)
);

-- Task-Label junction table (many-to-many)
CREATE TABLE task_task_labels (
    task_id UUID NOT NULL REFERENCES tasks(id) ON DELETE CASCADE,
    label_id UUID NOT NULL REFERENCES task_labels(id) ON DELETE CASCADE,
    assigned_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    assigned_by UUID REFERENCES users(id),
    PRIMARY KEY (task_id, label_id)
);

-- Task watchers (users following a task)
CREATE TABLE task_watchers (
    task_id UUID NOT NULL REFERENCES tasks(id) ON DELETE CASCADE,
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    added_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    added_by UUID REFERENCES users(id),
    PRIMARY KEY (task_id, user_id)
);

-- Task dependencies
CREATE TABLE task_dependencies (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    dependent_task_id UUID NOT NULL REFERENCES tasks(id) ON DELETE CASCADE,
    dependency_task_id UUID NOT NULL REFERENCES tasks(id) ON DELETE CASCADE,
    dependency_type VARCHAR(20) DEFAULT 'blocks' CHECK (dependency_type IN ('blocks', 'relates_to')),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    created_by UUID REFERENCES users(id),
    
    UNIQUE(dependent_task_id, dependency_task_id)
);

-- Task comments
CREATE TABLE task_comments (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    task_id UUID NOT NULL REFERENCES tasks(id) ON DELETE CASCADE,
    user_id UUID NOT NULL REFERENCES users(id),
    content TEXT NOT NULL,
    
    -- Threading support
    parent_comment_id UUID REFERENCES task_comments(id),
    
    -- Status
    is_edited BOOLEAN DEFAULT false,
    edited_at TIMESTAMP WITH TIME ZONE,
    is_deleted BOOLEAN DEFAULT false,
    deleted_at TIMESTAMP WITH TIME ZONE,
    
    -- Audit fields
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- Task comment reactions
CREATE TABLE task_comment_reactions (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    comment_id UUID NOT NULL REFERENCES task_comments(id) ON DELETE CASCADE,
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    emoji VARCHAR(50) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    
    UNIQUE(comment_id, user_id, emoji)
);

-- Task time tracking entries
CREATE TABLE task_time_entries (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    task_id UUID NOT NULL REFERENCES tasks(id) ON DELETE CASCADE,
    user_id UUID NOT NULL REFERENCES users(id),
    description TEXT,
    hours_spent DECIMAL(8,2) NOT NULL,
    date_worked DATE NOT NULL,
    start_time TIMESTAMP WITH TIME ZONE,
    end_time TIMESTAMP WITH TIME ZONE,
    is_billable BOOLEAN DEFAULT false,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- Task activity log
CREATE TABLE task_activities (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    task_id UUID NOT NULL REFERENCES tasks(id) ON DELETE CASCADE,
    user_id UUID NOT NULL REFERENCES users(id),
    activity_type VARCHAR(50) NOT NULL,
    description TEXT NOT NULL,
    changes JSONB DEFAULT '{}', -- Store field changes
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- ============================================================================
-- INDEXES FOR PROJECT AND TASK MANAGEMENT
-- ============================================================================

-- Project indexes
CREATE INDEX idx_projects_team ON projects(team_id);
CREATE INDEX idx_projects_owner ON projects(owner_id);
CREATE INDEX idx_projects_status ON projects(status);
CREATE INDEX idx_projects_archived ON projects(is_archived);
CREATE INDEX idx_project_members_project ON project_members(project_id);
CREATE INDEX idx_project_members_user ON project_members(user_id);

-- Task indexes
CREATE INDEX idx_tasks_project ON tasks(project_id);
CREATE INDEX idx_tasks_column ON tasks(column_id);
CREATE INDEX idx_tasks_assignee ON tasks(assignee_id);
CREATE INDEX idx_tasks_reporter ON tasks(reporter_id);
CREATE INDEX idx_tasks_status ON tasks(status);
CREATE INDEX idx_tasks_priority ON tasks(priority);
CREATE INDEX idx_tasks_due_date ON tasks(due_date);
CREATE INDEX idx_tasks_parent ON tasks(parent_task_id);
CREATE INDEX idx_tasks_archived ON tasks(is_archived);

-- Composite indexes for common queries
CREATE INDEX idx_tasks_project_status ON tasks(project_id, status);
CREATE INDEX idx_tasks_assignee_status ON tasks(assignee_id, status) WHERE assignee_id IS NOT NULL;

-- ============================================================================
-- TRIGGERS FOR PROJECT AND TASK MANAGEMENT
-- ============================================================================

-- Apply updated_at triggers to new tables
CREATE TRIGGER update_projects_updated_at BEFORE UPDATE ON projects FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();
CREATE TRIGGER update_project_columns_updated_at BEFORE UPDATE ON project_columns FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();
CREATE TRIGGER update_tasks_updated_at BEFORE UPDATE ON tasks FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

-- ============================================================================
-- ADDITIONAL PERMISSIONS FOR PROJECT/TASK MANAGEMENT
-- ============================================================================

-- Insert project and task permissions
INSERT INTO permissions (name, description, resource, action) VALUES
-- Project management
('project.create', 'Create projects', 'project', 'create'),
('project.read', 'View projects', 'project', 'read'),
('project.update', 'Update projects', 'project', 'update'),
('project.delete', 'Delete projects', 'project', 'delete'),
('project.manage_members', 'Manage project members', 'project', 'manage_members'),

-- Task management
('task.create', 'Create tasks', 'task', 'create'),
('task.read', 'View tasks', 'task', 'read'),
('task.update', 'Update tasks', 'task', 'update'),
('task.delete', 'Delete tasks', 'task', 'delete'),
('task.assign', 'Assign tasks', 'task', 'assign')
ON CONFLICT (name) DO NOTHING;

-- Migration completed message
DO $$
BEGIN
    RAISE NOTICE 'SynergySphere V2 Project and Task Management migration completed successfully!';
END $$;
