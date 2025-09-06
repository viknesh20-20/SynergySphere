-- Initial data for SynergySphere
-- This script will be executed on application startup

-- Insert default permissions
INSERT INTO permissions (id, name, description, resource, action, created_at, updated_at, version) VALUES
('550e8400-e29b-41d4-a716-446655440001', 'USER_READ', 'Read user information', 'USER', 'READ', NOW(), NOW(), 0),
('550e8400-e29b-41d4-a716-446655440002', 'USER_WRITE', 'Create and update user information', 'USER', 'WRITE', NOW(), NOW(), 0),
('550e8400-e29b-41d4-a716-446655440003', 'USER_DELETE', 'Delete user information', 'USER', 'DELETE', NOW(), NOW(), 0),
('550e8400-e29b-41d4-a716-446655440004', 'TEAM_READ', 'Read team information', 'TEAM', 'READ', NOW(), NOW(), 0),
('550e8400-e29b-41d4-a716-446655440005', 'TEAM_WRITE', 'Create and update team information', 'TEAM', 'WRITE', NOW(), NOW(), 0),
('550e8400-e29b-41d4-a716-446655440006', 'TEAM_DELETE', 'Delete team information', 'TEAM', 'DELETE', NOW(), NOW(), 0),
('550e8400-e29b-41d4-a716-446655440007', 'PROJECT_READ', 'Read project information', 'PROJECT', 'READ', NOW(), NOW(), 0),
('550e8400-e29b-41d4-a716-446655440008', 'PROJECT_WRITE', 'Create and update project information', 'PROJECT', 'WRITE', NOW(), NOW(), 0),
('550e8400-e29b-41d4-a716-446655440009', 'PROJECT_DELETE', 'Delete project information', 'PROJECT', 'DELETE', NOW(), NOW(), 0),
('550e8400-e29b-41d4-a716-446655440010', 'TASK_READ', 'Read task information', 'TASK', 'READ', NOW(), NOW(), 0),
('550e8400-e29b-41d4-a716-446655440011', 'TASK_WRITE', 'Create and update task information', 'TASK', 'WRITE', NOW(), NOW(), 0),
('550e8400-e29b-41d4-a716-446655440012', 'TASK_DELETE', 'Delete task information', 'TASK', 'DELETE', NOW(), NOW(), 0)
ON CONFLICT (id) DO NOTHING;

-- Insert default roles
INSERT INTO roles (id, name, description, created_at, updated_at, version) VALUES
('550e8400-e29b-41d4-a716-446655440020', 'ADMIN', 'System administrator with full access', NOW(), NOW(), 0),
('550e8400-e29b-41d4-a716-446655440021', 'USER', 'Standard user with basic permissions', NOW(), NOW(), 0)
ON CONFLICT (id) DO NOTHING;

-- Assign permissions to ADMIN role
INSERT INTO role_permissions (role_id, permission_id) VALUES
('550e8400-e29b-41d4-a716-446655440020', '550e8400-e29b-41d4-a716-446655440001'),
('550e8400-e29b-41d4-a716-446655440020', '550e8400-e29b-41d4-a716-446655440002'),
('550e8400-e29b-41d4-a716-446655440020', '550e8400-e29b-41d4-a716-446655440003'),
('550e8400-e29b-41d4-a716-446655440020', '550e8400-e29b-41d4-a716-446655440004'),
('550e8400-e29b-41d4-a716-446655440020', '550e8400-e29b-41d4-a716-446655440005'),
('550e8400-e29b-41d4-a716-446655440020', '550e8400-e29b-41d4-a716-446655440006'),
('550e8400-e29b-41d4-a716-446655440020', '550e8400-e29b-41d4-a716-446655440007'),
('550e8400-e29b-41d4-a716-446655440020', '550e8400-e29b-41d4-a716-446655440008'),
('550e8400-e29b-41d4-a716-446655440020', '550e8400-e29b-41d4-a716-446655440009'),
('550e8400-e29b-41d4-a716-446655440020', '550e8400-e29b-41d4-a716-446655440010'),
('550e8400-e29b-41d4-a716-446655440020', '550e8400-e29b-41d4-a716-446655440011'),
('550e8400-e29b-41d4-a716-446655440020', '550e8400-e29b-41d4-a716-446655440012')
ON CONFLICT (role_id, permission_id) DO NOTHING;

-- Assign permissions to USER role
INSERT INTO role_permissions (role_id, permission_id) VALUES
('550e8400-e29b-41d4-a716-446655440021', '550e8400-e29b-41d4-a716-446655440001'),
('550e8400-e29b-41d4-a716-446655440021', '550e8400-e29b-41d4-a716-446655440004'),
('550e8400-e29b-41d4-a716-446655440021', '550e8400-e29b-41d4-a716-446655440005'),
('550e8400-e29b-41d4-a716-446655440021', '550e8400-e29b-41d4-a716-446655440007'),
('550e8400-e29b-41d4-a716-446655440021', '550e8400-e29b-41d4-a716-446655440008'),
('550e8400-e29b-41d4-a716-446655440021', '550e8400-e29b-41d4-a716-446655440010'),
('550e8400-e29b-41d4-a716-446655440021', '550e8400-e29b-41d4-a716-446655440011')
ON CONFLICT (role_id, permission_id) DO NOTHING;

-- Create default admin user
-- Password: admin123 (hashed_-1486607253)
INSERT INTO users (id, first_name, last_name, email, password_hash, is_active, is_email_verified, created_at, updated_at, version) VALUES
('550e8400-e29b-41d4-a716-446655440030', 'System', 'Administrator', 'admin@synergysphere.com', 'hashed_-1486607253', true, true, NOW(), NOW(), 0)
ON CONFLICT (id) DO NOTHING;

-- Assign ADMIN role to default admin user
INSERT INTO user_roles (user_id, role_id) VALUES
('550e8400-e29b-41d4-a716-446655440030', '550e8400-e29b-41d4-a716-446655440020')
ON CONFLICT (user_id, role_id) DO NOTHING;
