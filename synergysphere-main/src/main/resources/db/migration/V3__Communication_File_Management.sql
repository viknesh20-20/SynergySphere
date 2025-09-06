-- SynergySphere Communication and File Management Migration
-- Version: 3.0.0
-- Description: Add comprehensive chat, messaging, and file management features

-- ============================================================================
-- COMMUNICATION & CHAT
-- ============================================================================

-- Chat channels (Slack-style)
CREATE TABLE chat_channels (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    name VARCHAR(255) NOT NULL,
    description TEXT,
    topic TEXT,
    
    -- Organization
    team_id UUID NOT NULL REFERENCES teams(id) ON DELETE CASCADE,
    created_by UUID NOT NULL REFERENCES users(id),
    
    -- Channel type and privacy
    type VARCHAR(20) DEFAULT 'public' CHECK (type IN ('public', 'private', 'direct')),
    is_archived BOOLEAN DEFAULT false,
    archived_at TIMESTAMP WITH TIME ZONE,
    archived_by UUID REFERENCES users(id),
    
    -- Settings
    allow_threads BOOLEAN DEFAULT true,
    allow_reactions BOOLEAN DEFAULT true,
    allow_file_uploads BOOLEAN DEFAULT true,
    is_read_only BOOLEAN DEFAULT false,
    
    -- Metadata
    last_message_at TIMESTAMP WITH TIME ZONE,
    
    -- Audit fields
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    version BIGINT DEFAULT 0,
    
    UNIQUE(team_id, name)
);

-- Channel members
CREATE TABLE channel_members (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    channel_id UUID NOT NULL REFERENCES chat_channels(id) ON DELETE CASCADE,
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    role VARCHAR(20) DEFAULT 'member' CHECK (role IN ('admin', 'member')),
    joined_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    added_by UUID REFERENCES users(id),
    
    -- Status and preferences
    is_active BOOLEAN DEFAULT true,
    last_read_at TIMESTAMP WITH TIME ZONE,
    
    -- Notification settings
    is_muted BOOLEAN DEFAULT false,
    muted_until TIMESTAMP WITH TIME ZONE,
    notification_level VARCHAR(20) DEFAULT 'all' CHECK (notification_level IN ('all', 'mentions', 'none')),
    
    UNIQUE(channel_id, user_id)
);

-- Messages
CREATE TABLE messages (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    content TEXT NOT NULL,
    
    -- Organization
    channel_id UUID NOT NULL REFERENCES chat_channels(id) ON DELETE CASCADE,
    sender_id UUID NOT NULL REFERENCES users(id),
    
    -- Message type
    type VARCHAR(20) DEFAULT 'text' CHECK (type IN ('text', 'file', 'image', 'system', 'call', 'poll')),
    
    -- Threading
    parent_message_id UUID REFERENCES messages(id),
    thread_count INTEGER DEFAULT 0,
    is_thread_root BOOLEAN DEFAULT false,
    
    -- Status
    is_edited BOOLEAN DEFAULT false,
    edited_at TIMESTAMP WITH TIME ZONE,
    is_deleted BOOLEAN DEFAULT false,
    deleted_at TIMESTAMP WITH TIME ZONE,
    deleted_by UUID REFERENCES users(id),
    
    -- Special content (stored as JSONB for flexibility)
    poll_data JSONB,
    call_data JSONB,
    
    -- Audit fields
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    version BIGINT DEFAULT 0
);

-- Message mentions (@user, @channel, @everyone)
CREATE TABLE message_mentions (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    message_id UUID NOT NULL REFERENCES messages(id) ON DELETE CASCADE,
    user_id UUID REFERENCES users(id), -- NULL for @channel, @everyone
    mention_type VARCHAR(20) NOT NULL CHECK (mention_type IN ('user', 'channel', 'everyone', 'here')),
    start_index INTEGER NOT NULL,
    end_index INTEGER NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- Message reactions
CREATE TABLE message_reactions (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    message_id UUID NOT NULL REFERENCES messages(id) ON DELETE CASCADE,
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    emoji VARCHAR(50) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    
    UNIQUE(message_id, user_id, emoji)
);

-- Message read receipts
CREATE TABLE message_reads (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    message_id UUID NOT NULL REFERENCES messages(id) ON DELETE CASCADE,
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    read_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    
    UNIQUE(message_id, user_id)
);

-- Direct message conversations
CREATE TABLE direct_conversations (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    participant_1_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    participant_2_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    last_message_at TIMESTAMP WITH TIME ZONE,
    is_archived_by_1 BOOLEAN DEFAULT false,
    is_archived_by_2 BOOLEAN DEFAULT false,
    is_muted_by_1 BOOLEAN DEFAULT false,
    is_muted_by_2 BOOLEAN DEFAULT false,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    
    UNIQUE(participant_1_id, participant_2_id),
    CHECK (participant_1_id < participant_2_id) -- Ensure consistent ordering
);

-- Typing indicators
CREATE TABLE typing_indicators (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    channel_id UUID REFERENCES chat_channels(id) ON DELETE CASCADE,
    conversation_id UUID REFERENCES direct_conversations(id) ON DELETE CASCADE,
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    started_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    expires_at TIMESTAMP WITH TIME ZONE NOT NULL,
    
    CHECK ((channel_id IS NOT NULL AND conversation_id IS NULL) OR 
           (channel_id IS NULL AND conversation_id IS NOT NULL))
);

-- ============================================================================
-- FILE MANAGEMENT
-- ============================================================================

-- Comprehensive file metadata
CREATE TABLE file_metadata (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    original_name VARCHAR(255) NOT NULL,
    stored_name VARCHAR(255) NOT NULL,
    file_path VARCHAR(500) NOT NULL,
    file_size BIGINT NOT NULL,
    mime_type VARCHAR(100) NOT NULL,
    file_type VARCHAR(50) NOT NULL,
    checksum VARCHAR(64), -- SHA-256 hash for integrity
    
    -- Organization and access
    uploaded_by UUID NOT NULL REFERENCES users(id),
    team_id UUID REFERENCES teams(id) ON DELETE CASCADE,
    project_id UUID REFERENCES projects(id) ON DELETE CASCADE,
    task_id UUID REFERENCES tasks(id) ON DELETE CASCADE,
    message_id UUID REFERENCES messages(id) ON DELETE CASCADE,
    
    -- Access control
    access_level VARCHAR(20) DEFAULT 'team' CHECK (access_level IN ('public', 'team', 'project', 'private')),
    
    -- File processing
    thumbnail_url VARCHAR(500),
    preview_url VARCHAR(500),
    processing_status VARCHAR(20) DEFAULT 'completed' CHECK (processing_status IN ('pending', 'processing', 'completed', 'failed')),
    
    -- Metadata
    description TEXT,
    tags TEXT[] DEFAULT '{}',
    
    -- Status
    is_active BOOLEAN DEFAULT true,
    is_deleted BOOLEAN DEFAULT false,
    deleted_at TIMESTAMP WITH TIME ZONE,
    deleted_by UUID REFERENCES users(id),
    
    -- Audit fields
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    version BIGINT DEFAULT 0
);

-- File sharing permissions
CREATE TABLE file_shares (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    file_id UUID NOT NULL REFERENCES file_metadata(id) ON DELETE CASCADE,
    shared_with_user_id UUID REFERENCES users(id) ON DELETE CASCADE,
    shared_with_team_id UUID REFERENCES teams(id) ON DELETE CASCADE,
    permission_level VARCHAR(20) DEFAULT 'view' CHECK (permission_level IN ('view', 'comment', 'edit')),
    shared_by UUID NOT NULL REFERENCES users(id),
    expires_at TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    
    CHECK ((shared_with_user_id IS NOT NULL AND shared_with_team_id IS NULL) OR 
           (shared_with_user_id IS NULL AND shared_with_team_id IS NOT NULL))
);

-- File versions for version control
CREATE TABLE file_versions (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    file_id UUID NOT NULL REFERENCES file_metadata(id) ON DELETE CASCADE,
    version_number INTEGER NOT NULL,
    stored_name VARCHAR(255) NOT NULL,
    file_path VARCHAR(500) NOT NULL,
    file_size BIGINT NOT NULL,
    checksum VARCHAR(64),
    change_description TEXT,
    uploaded_by UUID NOT NULL REFERENCES users(id),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    
    UNIQUE(file_id, version_number)
);

-- ============================================================================
-- INDEXES FOR COMMUNICATION AND FILE MANAGEMENT
-- ============================================================================

-- Chat indexes
CREATE INDEX idx_chat_channels_team ON chat_channels(team_id);
CREATE INDEX idx_chat_channels_type ON chat_channels(type);
CREATE INDEX idx_channel_members_channel ON channel_members(channel_id);
CREATE INDEX idx_channel_members_user ON channel_members(user_id);
CREATE INDEX idx_messages_channel ON messages(channel_id);
CREATE INDEX idx_messages_sender ON messages(sender_id);
CREATE INDEX idx_messages_created ON messages(created_at);
CREATE INDEX idx_messages_thread ON messages(parent_message_id);

-- File indexes
CREATE INDEX idx_file_metadata_team ON file_metadata(team_id);
CREATE INDEX idx_file_metadata_project ON file_metadata(project_id);
CREATE INDEX idx_file_metadata_task ON file_metadata(task_id);
CREATE INDEX idx_file_metadata_uploaded_by ON file_metadata(uploaded_by);
CREATE INDEX idx_file_metadata_active ON file_metadata(is_active);

-- Composite indexes for common queries
CREATE INDEX idx_messages_channel_created ON messages(channel_id, created_at);

-- ============================================================================
-- TRIGGERS FOR COMMUNICATION AND FILE MANAGEMENT
-- ============================================================================

-- Apply updated_at triggers to new tables
CREATE TRIGGER update_chat_channels_updated_at BEFORE UPDATE ON chat_channels FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();
CREATE TRIGGER update_messages_updated_at BEFORE UPDATE ON messages FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();
CREATE TRIGGER update_file_metadata_updated_at BEFORE UPDATE ON file_metadata FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

-- ============================================================================
-- ADDITIONAL PERMISSIONS FOR COMMUNICATION AND FILE MANAGEMENT
-- ============================================================================

-- Insert communication and file permissions
INSERT INTO permissions (name, description, resource, action) VALUES
-- Channel management
('channel.create', 'Create channels', 'channel', 'create'),
('channel.read', 'View channels', 'channel', 'read'),
('channel.update', 'Update channels', 'channel', 'update'),
('channel.delete', 'Delete channels', 'channel', 'delete'),
('channel.manage_members', 'Manage channel members', 'channel', 'manage_members'),

-- Message management
('message.create', 'Send messages', 'message', 'create'),
('message.read', 'Read messages', 'message', 'read'),
('message.update', 'Edit messages', 'message', 'update'),
('message.delete', 'Delete messages', 'message', 'delete'),

-- File management
('file.upload', 'Upload files', 'file', 'upload'),
('file.read', 'View files', 'file', 'read'),
('file.update', 'Update file metadata', 'file', 'update'),
('file.delete', 'Delete files', 'file', 'delete'),
('file.share', 'Share files', 'file', 'share')
ON CONFLICT (name) DO NOTHING;

-- Migration completed message
DO $$
BEGIN
    RAISE NOTICE 'SynergySphere V3 Communication and File Management migration completed successfully!';
END $$;
