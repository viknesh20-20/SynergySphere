# Create all tables in remote database
$connectionString = "postgresql://postgres:postgres%40123@13.201.53.157:5432/synergysphereDB"

Write-Host "Creating permissions table..."
docker run --rm postgres:15-alpine psql $connectionString -c "CREATE TABLE permissions (id UUID PRIMARY KEY, name VARCHAR(100) UNIQUE NOT NULL, description TEXT, resource VARCHAR(50) NOT NULL, action VARCHAR(50) NOT NULL, created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP, updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP, version BIGINT DEFAULT 0);"

Write-Host "Creating user_roles table..."
docker run --rm postgres:15-alpine psql $connectionString -c "CREATE TABLE user_roles (user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE, role_id UUID NOT NULL REFERENCES roles(id) ON DELETE CASCADE, PRIMARY KEY (user_id, role_id));"

Write-Host "Creating role_permissions table..."
docker run --rm postgres:15-alpine psql $connectionString -c "CREATE TABLE role_permissions (role_id UUID NOT NULL REFERENCES roles(id) ON DELETE CASCADE, permission_id UUID NOT NULL REFERENCES permissions(id) ON DELETE CASCADE, PRIMARY KEY (role_id, permission_id));"

Write-Host "Creating teams table..."
docker run --rm postgres:15-alpine psql $connectionString -c "CREATE TABLE teams (id UUID PRIMARY KEY, name VARCHAR(255) NOT NULL, description TEXT, owner_id UUID NOT NULL REFERENCES users(id), is_active BOOLEAN DEFAULT true, created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP, updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP, version BIGINT DEFAULT 0);"

Write-Host "Creating team_members table..."
docker run --rm postgres:15-alpine psql $connectionString -c "CREATE TABLE team_members (id UUID PRIMARY KEY, team_id UUID NOT NULL REFERENCES teams(id) ON DELETE CASCADE, user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE, role VARCHAR(50) NOT NULL DEFAULT 'MEMBER', joined_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP, UNIQUE(team_id, user_id));"

Write-Host "Creating projects table..."
docker run --rm postgres:15-alpine psql $connectionString -c "CREATE TABLE projects (id UUID PRIMARY KEY, name VARCHAR(255) NOT NULL, description TEXT, team_id UUID NOT NULL REFERENCES teams(id) ON DELETE CASCADE, owner_id UUID NOT NULL REFERENCES users(id), status VARCHAR(50) NOT NULL DEFAULT 'PLANNING', start_date DATE, end_date DATE, created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP, updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP, version BIGINT DEFAULT 0);"

Write-Host "Creating tasks table..."
docker run --rm postgres:15-alpine psql $connectionString -c "CREATE TABLE tasks (id UUID PRIMARY KEY, title VARCHAR(255) NOT NULL, description TEXT, project_id UUID NOT NULL REFERENCES projects(id) ON DELETE CASCADE, assignee_id UUID REFERENCES users(id), reporter_id UUID NOT NULL REFERENCES users(id), status VARCHAR(50) NOT NULL DEFAULT 'TODO', priority VARCHAR(50) NOT NULL DEFAULT 'MEDIUM', due_date TIMESTAMP WITH TIME ZONE, created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP, updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP, version BIGINT DEFAULT 0);"

Write-Host "Creating chat_channels table..."
docker run --rm postgres:15-alpine psql $connectionString -c "CREATE TABLE chat_channels (id UUID PRIMARY KEY, name VARCHAR(255) NOT NULL, description TEXT, type VARCHAR(50) NOT NULL DEFAULT 'PUBLIC', team_id UUID REFERENCES teams(id) ON DELETE CASCADE, project_id UUID REFERENCES projects(id) ON DELETE CASCADE, created_by UUID NOT NULL REFERENCES users(id), is_active BOOLEAN DEFAULT true, created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP, updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP, version BIGINT DEFAULT 0);"

Write-Host "Creating messages table..."
docker run --rm postgres:15-alpine psql $connectionString -c "CREATE TABLE messages (id UUID PRIMARY KEY, content TEXT NOT NULL, channel_id UUID NOT NULL REFERENCES chat_channels(id) ON DELETE CASCADE, sender_id UUID NOT NULL REFERENCES users(id), type VARCHAR(50) NOT NULL DEFAULT 'TEXT', parent_message_id UUID REFERENCES messages(id), is_edited BOOLEAN DEFAULT false, created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP, updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP, version BIGINT DEFAULT 0);"

Write-Host "Creating file_metadata table..."
docker run --rm postgres:15-alpine psql $connectionString -c "CREATE TABLE file_metadata (id UUID PRIMARY KEY, original_name VARCHAR(255) NOT NULL, stored_name VARCHAR(255) NOT NULL, file_path VARCHAR(500) NOT NULL, file_size BIGINT NOT NULL, mime_type VARCHAR(100) NOT NULL, file_type VARCHAR(50) NOT NULL, uploaded_by UUID NOT NULL REFERENCES users(id), team_id UUID REFERENCES teams(id) ON DELETE CASCADE, project_id UUID REFERENCES projects(id) ON DELETE CASCADE, task_id UUID REFERENCES tasks(id) ON DELETE CASCADE, access_level VARCHAR(50) NOT NULL DEFAULT 'TEAM', is_active BOOLEAN DEFAULT true, created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP, updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP, version BIGINT DEFAULT 0);"

Write-Host "All tables created successfully!"
