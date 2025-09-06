import { BaseEntity, OnlineStatus, UserRole } from './common'

export interface User extends BaseEntity {
  email: string
  firstName: string
  lastName: string
  displayName: string
  avatar?: string
  bio?: string
  title?: string
  department?: string
  location?: string
  timezone?: string
  phoneNumber?: string
  
  // Status and preferences
  status: OnlineStatus
  lastActiveAt: string
  isEmailVerified: boolean
  isActive: boolean
  
  // Preferences
  preferences: UserPreferences
  
  // Metadata
  loginCount: number
  lastLoginAt?: string
  lastLoginIp?: string
}

export interface UserPreferences {
  theme: 'light' | 'dark' | 'system'
  language: string
  timezone: string
  
  // Notification preferences
  notifications: {
    email: boolean
    push: boolean
    desktop: boolean
    mentions: boolean
    directMessages: boolean
    teamUpdates: boolean
    projectUpdates: boolean
    taskAssignments: boolean
    taskDeadlines: boolean
    weeklyDigest: boolean
  }
  
  // UI preferences
  sidebarCollapsed: boolean
  compactMode: boolean
  showAvatars: boolean
  showOnlineStatus: boolean
  
  // Chat preferences
  enterToSend: boolean
  showTypingIndicators: boolean
  showReadReceipts: boolean
  autoPlayGifs: boolean
  
  // Privacy settings
  profileVisibility: 'public' | 'team' | 'private'
  showEmail: boolean
  showPhoneNumber: boolean
  allowDirectMessages: boolean
}

export interface UserProfile {
  user: User
  teams: UserTeamMembership[]
  recentActivity: UserActivity[]
  stats: UserStats
}

export interface UserTeamMembership {
  teamId: string
  teamName: string
  teamAvatar?: string
  role: UserRole
  joinedAt: string
  isActive: boolean
}

export interface UserActivity {
  id: string
  type: 'login' | 'logout' | 'team_join' | 'team_leave' | 'project_create' | 'task_complete' | 'message_send'
  description: string
  timestamp: string
  metadata?: Record<string, any>
}

export interface UserStats {
  teamsCount: number
  projectsCount: number
  tasksCompleted: number
  messagesCount: number
  filesUploaded: number
  totalLoginTime: number // in minutes
}

// Authentication types
export interface LoginRequest {
  email: string
  password: string
  rememberMe?: boolean
}

export interface RegisterRequest {
  email: string
  password: string
  firstName: string
  lastName: string
  invitationToken?: string
}

export interface ForgotPasswordRequest {
  email: string
}

export interface ResetPasswordRequest {
  token: string
  password: string
  confirmPassword: string
}

export interface ChangePasswordRequest {
  currentPassword: string
  newPassword: string
  confirmPassword: string
}

export interface AuthResponse {
  user: User
  accessToken: string
  refreshToken: string
  expiresIn: number
}

export interface RefreshTokenRequest {
  refreshToken: string
}

// Profile update types
export interface UpdateProfileRequest {
  firstName?: string
  lastName?: string
  displayName?: string
  bio?: string
  title?: string
  department?: string
  location?: string
  timezone?: string
  phoneNumber?: string
  avatar?: File
}

export interface UpdatePreferencesRequest {
  preferences: Partial<UserPreferences>
}

// User search and filtering
export interface UserSearchFilters {
  query?: string
  teamId?: string
  role?: UserRole
  status?: OnlineStatus
  department?: string
  location?: string
  isActive?: boolean
}

export interface UserSearchResult {
  users: User[]
  total: number
  hasMore: boolean
}

// User invitation types
export interface InviteUserRequest {
  email: string
  firstName?: string
  lastName?: string
  role: UserRole
  teamIds?: string[]
  message?: string
}

export interface UserInvitation {
  id: string
  email: string
  firstName?: string
  lastName?: string
  role: UserRole
  invitedBy: string
  invitedByName: string
  teamIds: string[]
  message?: string
  status: 'pending' | 'accepted' | 'declined' | 'expired'
  expiresAt: string
  createdAt: string
  acceptedAt?: string
}

// User session types
export interface UserSession {
  id: string
  userId: string
  deviceInfo: {
    browser: string
    os: string
    device: string
    ip: string
    location?: string
  }
  isActive: boolean
  isCurrent: boolean
  createdAt: string
  lastActiveAt: string
  expiresAt: string
}

// User contact types
export interface UserContact {
  id: string
  userId: string
  contactUserId: string
  contactUser: User
  nickname?: string
  isFavorite: boolean
  isBlocked: boolean
  addedAt: string
}

// Export utility types for users
export type PublicUser = Pick<User, 'id' | 'firstName' | 'lastName' | 'displayName' | 'avatar' | 'title' | 'status'>
export type UserSummary = Pick<User, 'id' | 'firstName' | 'lastName' | 'displayName' | 'avatar' | 'email'>
export type CreateUserRequest = Omit<User, 'id' | 'createdAt' | 'updatedAt' | 'status' | 'lastActiveAt' | 'preferences' | 'loginCount'>
