import { BaseEntity, TeamRole, Priority, FileInfo } from './common'
import { PublicUser } from './user'

export interface Team extends BaseEntity {
  name: string
  description?: string
  avatar?: string
  coverImage?: string
  ownerId: string
  ownerName: string
  
  // Team settings
  isPublic: boolean
  allowGuestAccess: boolean
  requireApprovalToJoin: boolean
  
  // Statistics
  memberCount: number
  projectCount: number
  channelCount: number
  
  // Metadata
  tags: string[]
  industry?: string
  size?: 'small' | 'medium' | 'large' | 'enterprise'
  timezone?: string
  
  // Status
  isActive: boolean
  isArchived: boolean
  archivedAt?: string
  archivedBy?: string
}

export interface TeamMember {
  id: string
  userId: string
  teamId: string
  user: PublicUser
  role: TeamRole
  title?: string
  department?: string
  
  // Status
  isActive: boolean
  joinedAt: string
  invitedBy?: string
  invitedAt?: string
  
  // Permissions
  permissions: TeamPermission[]
  
  // Activity
  lastActiveAt: string
  contributionScore: number
}

export interface TeamPermission {
  id: string
  name: string
  description: string
  category: 'general' | 'projects' | 'channels' | 'members' | 'settings'
}

export interface TeamSettings {
  general: {
    name: string
    description: string
    avatar?: string
    coverImage?: string
    isPublic: boolean
    allowGuestAccess: boolean
    requireApprovalToJoin: boolean
    tags: string[]
    industry?: string
    size?: string
    timezone?: string
  }
  
  permissions: {
    defaultMemberRole: TeamRole
    allowMemberInvites: boolean
    allowMemberProjectCreation: boolean
    allowMemberChannelCreation: boolean
    requireApprovalForProjects: boolean
  }
  
  notifications: {
    emailDigest: boolean
    mentionNotifications: boolean
    projectUpdates: boolean
    memberJoinLeave: boolean
  }
  
  integrations: {
    slackWebhook?: string
    discordWebhook?: string
    emailIntegration: boolean
    calendarSync: boolean
  }
}

export interface TeamStats {
  overview: {
    totalMembers: number
    activeMembers: number
    totalProjects: number
    activeProjects: number
    completedTasks: number
    totalMessages: number
  }
  
  activity: {
    dailyActiveUsers: number
    weeklyActiveUsers: number
    monthlyActiveUsers: number
    messagesPerDay: number
    tasksCompletedPerDay: number
  }
  
  growth: {
    newMembersThisMonth: number
    newProjectsThisMonth: number
    retentionRate: number
    engagementScore: number
  }
}

export interface TeamActivity {
  id: string
  type: 'member_join' | 'member_leave' | 'project_create' | 'project_complete' | 'channel_create' | 'settings_update'
  description: string
  userId: string
  userName: string
  userAvatar?: string
  timestamp: string
  metadata?: Record<string, any>
}

// Team creation and updates
export interface CreateTeamRequest {
  name: string
  description?: string
  isPublic?: boolean
  tags?: string[]
  industry?: string
  size?: string
  timezone?: string
}

export interface UpdateTeamRequest {
  name?: string
  description?: string
  avatar?: File
  coverImage?: File
  isPublic?: boolean
  allowGuestAccess?: boolean
  requireApprovalToJoin?: boolean
  tags?: string[]
  industry?: string
  size?: string
  timezone?: string
}

// Team member management
export interface AddTeamMemberRequest {
  userId: string
  role: TeamRole
  title?: string
  department?: string
  permissions?: string[]
}

export interface UpdateTeamMemberRequest {
  role?: TeamRole
  title?: string
  department?: string
  permissions?: string[]
  isActive?: boolean
}

export interface RemoveTeamMemberRequest {
  userId: string
  reason?: string
  transferOwnership?: string // userId to transfer ownership to
}

// Team search and filtering
export interface TeamSearchFilters {
  query?: string
  isPublic?: boolean
  tags?: string[]
  industry?: string
  size?: string
  memberCount?: {
    min?: number
    max?: number
  }
  createdAfter?: string
  createdBefore?: string
}

export interface TeamSearchResult {
  teams: Team[]
  total: number
  hasMore: boolean
}

// Team invitations
export interface TeamInvitation {
  id: string
  teamId: string
  teamName: string
  teamAvatar?: string
  invitedBy: string
  invitedByName: string
  invitedByAvatar?: string
  email: string
  role: TeamRole
  message?: string
  status: 'pending' | 'accepted' | 'declined' | 'expired'
  expiresAt: string
  createdAt: string
  acceptedAt?: string
}

export interface SendTeamInvitationRequest {
  emails: string[]
  role: TeamRole
  message?: string
  expiresIn?: number // hours
}

// Team templates
export interface TeamTemplate {
  id: string
  name: string
  description: string
  category: string
  thumbnail?: string
  settings: Partial<TeamSettings>
  defaultChannels: string[]
  defaultRoles: TeamRole[]
  isPopular: boolean
  usageCount: number
}

// Utility types
export type TeamSummary = Pick<Team, 'id' | 'name' | 'description' | 'avatar' | 'memberCount' | 'isPublic'>
export type TeamMemberSummary = Pick<TeamMember, 'id' | 'userId' | 'role' | 'joinedAt'> & { user: PublicUser }

// Team role hierarchy
export const TEAM_ROLE_HIERARCHY: Record<TeamRole, number> = {
  owner: 4,
  admin: 3,
  member: 2,
  viewer: 1,
}

// Helper function to check if user can perform action
export function canPerformAction(userRole: TeamRole, requiredRole: TeamRole): boolean {
  return TEAM_ROLE_HIERARCHY[userRole] >= TEAM_ROLE_HIERARCHY[requiredRole]
}
