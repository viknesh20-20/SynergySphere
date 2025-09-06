-- SynergySphere Notifications, Search, and Advanced Features Migration
-- Version: 4.0.0
-- Description: Add notifications, search, activity logs, integrations, and custom fields

-- ============================================================================
-- NOTIFICATIONS SYSTEM
-- ============================================================================

-- Notification types and templates
CREATE TABLE notification_types (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    name VARCHAR(100) UNIQUE NOT NULL,
    description TEXT,
    template_subject VARCHAR(255),
    template_body TEXT,
    default_channels TEXT[] DEFAULT '{}', -- email, push, in_app
    is_active BOOLEAN DEFAULT true,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- User notifications
CREATE TABLE notifications (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    type_id UUID NOT NULL REFERENCES notification_types(id),
    title VARCHAR(255) NOT NULL,
    message TEXT NOT NULL,
    
    -- Related entities (flexible references)
    related_entity_type VARCHAR(50), -- 'task', 'project', 'message', etc.
    related_entity_id UUID,
    
    -- Delivery channels
    channels TEXT[] DEFAULT '{}', -- email, push, in_app
    
    -- Status
    is_read BOOLEAN DEFAULT false,
    read_at TIMESTAMP WITH TIME ZONE,
    is_delivered BOOLEAN DEFAULT false,
    delivered_at TIMESTAMP WITH TIME ZONE,
    
    -- Metadata
    data JSONB DEFAULT '{}', -- Additional notification data
    
    -- Audit fields
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- Notification preferences per user
CREATE TABLE notification_preferences (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    type_id UUID NOT NULL REFERENCES notification_types(id) ON DELETE CASCADE,
    channels TEXT[] DEFAULT '{}', -- Override default channels
    is_enabled BOOLEAN DEFAULT true,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    
    UNIQUE(user_id, type_id)
);

-- ============================================================================
-- ACTIVITY & AUDIT LOGS
-- ============================================================================

-- Global activity log for all entities
CREATE TABLE activity_logs (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    user_id UUID REFERENCES users(id),
    entity_type VARCHAR(50) NOT NULL, -- 'user', 'team', 'project', 'task', etc.
    entity_id UUID NOT NULL,
    action VARCHAR(50) NOT NULL, -- 'created', 'updated', 'deleted', etc.
    description TEXT NOT NULL,
    changes JSONB DEFAULT '{}', -- Store field changes
    ip_address INET,
    user_agent TEXT,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- Team activity feed
CREATE TABLE team_activities (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    team_id UUID NOT NULL REFERENCES teams(id) ON DELETE CASCADE,
    user_id UUID REFERENCES users(id),
    activity_type VARCHAR(50) NOT NULL,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    entity_type VARCHAR(50), -- Related entity type
    entity_id UUID, -- Related entity ID
    data JSONB DEFAULT '{}',
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- ============================================================================
-- SEARCH & INDEXING
-- ============================================================================

-- Search index for full-text search
CREATE TABLE search_index (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    entity_type VARCHAR(50) NOT NULL,
    entity_id UUID NOT NULL,
    title VARCHAR(255),
    content TEXT,
    tags TEXT[] DEFAULT '{}',
    team_id UUID REFERENCES teams(id) ON DELETE CASCADE,
    project_id UUID REFERENCES projects(id) ON DELETE CASCADE,
    created_by UUID REFERENCES users(id),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    
    -- Full-text search vector
    search_vector tsvector,
    
    UNIQUE(entity_type, entity_id)
);

-- ============================================================================
-- INTEGRATIONS & WEBHOOKS
-- ============================================================================

-- External integrations
CREATE TABLE integrations (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    name VARCHAR(100) NOT NULL,
    type VARCHAR(50) NOT NULL, -- 'github', 'slack', 'jira', etc.
    team_id UUID NOT NULL REFERENCES teams(id) ON DELETE CASCADE,
    config JSONB NOT NULL DEFAULT '{}',
    credentials JSONB DEFAULT '{}', -- Encrypted credentials
    is_active BOOLEAN DEFAULT true,
    created_by UUID NOT NULL REFERENCES users(id),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- Webhooks for external notifications
CREATE TABLE webhooks (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    name VARCHAR(100) NOT NULL,
    url VARCHAR(500) NOT NULL,
    secret VARCHAR(255),
    team_id UUID NOT NULL REFERENCES teams(id) ON DELETE CASCADE,
    events TEXT[] NOT NULL DEFAULT '{}', -- Array of event types to listen for
    is_active BOOLEAN DEFAULT true,
    created_by UUID NOT NULL REFERENCES users(id),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- Webhook delivery log
CREATE TABLE webhook_deliveries (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    webhook_id UUID NOT NULL REFERENCES webhooks(id) ON DELETE CASCADE,
    event_type VARCHAR(50) NOT NULL,
    payload JSONB NOT NULL,
    response_status INTEGER,
    response_body TEXT,
    delivered_at TIMESTAMP WITH TIME ZONE,
    attempts INTEGER DEFAULT 0,
    max_attempts INTEGER DEFAULT 3,
    next_retry_at TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- ============================================================================
-- CUSTOM FIELDS SYSTEM
-- ============================================================================

-- Custom field definitions
CREATE TABLE custom_fields (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    name VARCHAR(100) NOT NULL,
    field_type VARCHAR(20) NOT NULL CHECK (field_type IN ('text', 'number', 'date', 'boolean', 'select', 'multi_select', 'user', 'url')),
    description TEXT,
    team_id UUID NOT NULL REFERENCES teams(id) ON DELETE CASCADE,
    entity_type VARCHAR(50) NOT NULL, -- 'task', 'project', etc.
    
    -- Field configuration
    is_required BOOLEAN DEFAULT false,
    default_value TEXT,
    options JSONB DEFAULT '{}', -- For select/multi_select fields
    validation_rules JSONB DEFAULT '{}',
    
    -- Display settings
    position INTEGER DEFAULT 0,
    is_visible BOOLEAN DEFAULT true,
    
    -- Audit fields
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    created_by UUID REFERENCES users(id),
    
    UNIQUE(team_id, entity_type, name)
);

-- ============================================================================
-- COMPREHENSIVE INDEXES FOR ADVANCED FEATURES
-- ============================================================================

-- Notification indexes
CREATE INDEX idx_notifications_user ON notifications(user_id);
CREATE INDEX idx_notifications_read ON notifications(is_read);
CREATE INDEX idx_notifications_created ON notifications(created_at);

-- Activity log indexes
CREATE INDEX idx_activity_logs_user ON activity_logs(user_id);
CREATE INDEX idx_activity_logs_entity ON activity_logs(entity_type, entity_id);
CREATE INDEX idx_activity_logs_created ON activity_logs(created_at);
CREATE INDEX idx_team_activities_team ON team_activities(team_id);
CREATE INDEX idx_team_activities_created ON team_activities(created_at);

-- Search indexes
CREATE INDEX idx_search_index_entity ON search_index(entity_type, entity_id);
CREATE INDEX idx_search_index_team ON search_index(team_id);
CREATE INDEX idx_search_index_vector ON search_index USING gin(search_vector);

-- Composite indexes for common queries
CREATE INDEX idx_notifications_user_read ON notifications(user_id, is_read);

-- Partial indexes for better performance on filtered queries
CREATE INDEX idx_notifications_unread ON notifications(user_id, created_at) WHERE is_read = false;

-- ============================================================================
-- ADVANCED TRIGGERS AND FUNCTIONS
-- ============================================================================

-- Function to update search index
CREATE OR REPLACE FUNCTION update_search_index()
RETURNS TRIGGER AS $$
BEGIN
    -- Update search vector based on entity type
    IF TG_TABLE_NAME = 'tasks' THEN
        INSERT INTO search_index (entity_type, entity_id, title, content, team_id, project_id, created_by, search_vector)
        VALUES ('task', NEW.id, NEW.title, NEW.description, 
                (SELECT team_id FROM projects WHERE id = NEW.project_id),
                NEW.project_id, NEW.created_by,
                to_tsvector('english', COALESCE(NEW.title, '') || ' ' || COALESCE(NEW.description, '')))
        ON CONFLICT (entity_type, entity_id) 
        DO UPDATE SET 
            title = NEW.title,
            content = NEW.description,
            updated_at = CURRENT_TIMESTAMP,
            search_vector = to_tsvector('english', COALESCE(NEW.title, '') || ' ' || COALESCE(NEW.description, ''));
    ELSIF TG_TABLE_NAME = 'projects' THEN
        INSERT INTO search_index (entity_type, entity_id, title, content, team_id, project_id, created_by, search_vector)
        VALUES ('project', NEW.id, NEW.name, NEW.description, NEW.team_id, NEW.id, NEW.created_by,
                to_tsvector('english', COALESCE(NEW.name, '') || ' ' || COALESCE(NEW.description, '')))
        ON CONFLICT (entity_type, entity_id) 
        DO UPDATE SET 
            title = NEW.name,
            content = NEW.description,
            updated_at = CURRENT_TIMESTAMP,
            search_vector = to_tsvector('english', COALESCE(NEW.name, '') || ' ' || COALESCE(NEW.description, ''));
    END IF;
    
    RETURN NEW;
END;
$$ language 'plpgsql';

-- Apply updated_at triggers to new tables
CREATE TRIGGER update_notifications_updated_at BEFORE UPDATE ON notifications FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();
CREATE TRIGGER update_notification_preferences_updated_at BEFORE UPDATE ON notification_preferences FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();
CREATE TRIGGER update_integrations_updated_at BEFORE UPDATE ON integrations FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();
CREATE TRIGGER update_webhooks_updated_at BEFORE UPDATE ON webhooks FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();
CREATE TRIGGER update_custom_fields_updated_at BEFORE UPDATE ON custom_fields FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

-- Apply search index triggers
CREATE TRIGGER update_task_search_index AFTER INSERT OR UPDATE ON tasks FOR EACH ROW EXECUTE FUNCTION update_search_index();
CREATE TRIGGER update_project_search_index AFTER INSERT OR UPDATE ON projects FOR EACH ROW EXECUTE FUNCTION update_search_index();

-- ============================================================================
-- INITIAL NOTIFICATION TYPES DATA
-- ============================================================================

-- Insert default notification types
INSERT INTO notification_types (name, description, template_subject, template_body, default_channels) VALUES
('task_assigned', 'Task assigned to user', 'New task assigned: {{task_title}}', 'You have been assigned a new task: {{task_title}}', ARRAY['email', 'in_app']),
('task_due_soon', 'Task due date approaching', 'Task due soon: {{task_title}}', 'Your task "{{task_title}}" is due {{due_date}}', ARRAY['email', 'in_app']),
('task_completed', 'Task marked as completed', 'Task completed: {{task_title}}', 'Task "{{task_title}}" has been completed', ARRAY['in_app']),
('message_mention', 'User mentioned in message', 'You were mentioned in {{channel_name}}', '{{sender_name}} mentioned you in {{channel_name}}', ARRAY['email', 'push', 'in_app']),
('project_invitation', 'Invited to project', 'Invitation to join {{project_name}}', 'You have been invited to join the project "{{project_name}}"', ARRAY['email', 'in_app']),
('team_invitation', 'Invited to team', 'Invitation to join {{team_name}}', 'You have been invited to join the team "{{team_name}}"', ARRAY['email', 'in_app']),
('file_shared', 'File shared with user', 'File shared: {{file_name}}', '{{sharer_name}} shared a file with you: {{file_name}}', ARRAY['in_app']),
('comment_added', 'Comment added to task', 'New comment on {{task_title}}', '{{commenter_name}} added a comment to "{{task_title}}"', ARRAY['in_app'])
ON CONFLICT (name) DO NOTHING;

-- ============================================================================
-- VIEWS FOR COMMON QUERIES
-- ============================================================================

-- View for user with role information
CREATE OR REPLACE VIEW user_roles_view AS
SELECT 
    u.id,
    u.email,
    u.first_name,
    u.last_name,
    u.display_name,
    u.status,
    u.is_active,
    array_agg(r.name) as roles
FROM users u
LEFT JOIN user_roles ur ON u.id = ur.user_id
LEFT JOIN roles r ON ur.role_id = r.id
GROUP BY u.id, u.email, u.first_name, u.last_name, u.display_name, u.status, u.is_active;

-- View for unread notifications count per user
CREATE OR REPLACE VIEW user_notification_counts AS
SELECT 
    user_id,
    COUNT(*) as total_notifications,
    COUNT(*) FILTER (WHERE is_read = false) as unread_count
FROM notifications
GROUP BY user_id;

-- Migration completed message
DO $$
BEGIN
    RAISE NOTICE 'SynergySphere V4 Notifications, Search, and Advanced Features migration completed successfully!';
    RAISE NOTICE 'Database schema is now complete and ready for production use!';
END $$;
