/**
 * Application constants and configuration
 */

// API Configuration
export const API_CONFIG = {
  BASE_URL: import.meta.env.VITE_API_BASE_URL || '/api',
  TIMEOUT: 30000,
  RETRY_ATTEMPTS: 3,
} as const

// WebSocket Configuration
export const WS_CONFIG = {
  BASE_URL: import.meta.env.VITE_WS_BASE_URL || 'ws://localhost:8080/ws',
  RECONNECT_INTERVAL: 5000,
  MAX_RECONNECT_ATTEMPTS: 10,
} as const

// Application Routes
export const ROUTES = {
  // Auth
  LOGIN: '/login',
  REGISTER: '/register',
  FORGOT_PASSWORD: '/forgot-password',
  RESET_PASSWORD: '/reset-password',
  
  // Main App
  DASHBOARD: '/dashboard',
  
  // Teams & Workspaces
  TEAMS: '/teams',
  TEAM_DETAIL: '/teams/:teamId',
  TEAM_SETTINGS: '/teams/:teamId/settings',
  
  // Projects & Tasks
  PROJECTS: '/projects',
  PROJECT_DETAIL: '/projects/:projectId',
  PROJECT_BOARD: '/projects/:projectId/board',
  
  // Communication
  CHANNELS: '/channels',
  CHANNEL_DETAIL: '/channels/:channelId',
  DIRECT_MESSAGES: '/messages',
  DM_CONVERSATION: '/messages/:userId',
  
  // Files
  FILES: '/files',
  FILE_DETAIL: '/files/:fileId',
  
  // User & Settings
  PROFILE: '/profile',
  SETTINGS: '/settings',
  NOTIFICATIONS: '/notifications',
  
  // Admin
  ADMIN: '/admin',
  ADMIN_USERS: '/admin/users',
  ADMIN_TEAMS: '/admin/teams',
  
  // Invitations
  INVITE_ACCEPT: '/invite/:token',
} as const

// UI Constants
export const UI_CONFIG = {
  SIDEBAR_WIDTH: 280,
  SIDEBAR_COLLAPSED_WIDTH: 64,
  HEADER_HEIGHT: 64,
  MOBILE_BREAKPOINT: 768,
  TABLET_BREAKPOINT: 1024,
  DESKTOP_BREAKPOINT: 1280,
} as const

// Theme Configuration
export const THEME_CONFIG = {
  DEFAULT_THEME: 'light',
  STORAGE_KEY: 'synergysphere-theme',
  THEMES: ['light', 'dark', 'system'] as const,
} as const

// File Upload Configuration
export const FILE_CONFIG = {
  MAX_FILE_SIZE: 50 * 1024 * 1024, // 50MB
  MAX_FILES_PER_UPLOAD: 10,
  ALLOWED_IMAGE_TYPES: ['image/jpeg', 'image/png', 'image/gif', 'image/webp'],
  ALLOWED_DOCUMENT_TYPES: [
    'application/pdf',
    'application/msword',
    'application/vnd.openxmlformats-officedocument.wordprocessingml.document',
    'application/vnd.ms-excel',
    'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet',
    'text/plain',
    'text/csv',
  ],
  ALLOWED_ARCHIVE_TYPES: [
    'application/zip',
    'application/x-rar-compressed',
    'application/x-7z-compressed',
  ],
} as const

// Notification Configuration
export const NOTIFICATION_CONFIG = {
  DEFAULT_DURATION: 5000,
  SUCCESS_DURATION: 3000,
  ERROR_DURATION: 8000,
  MAX_NOTIFICATIONS: 5,
} as const

// Chat Configuration
export const CHAT_CONFIG = {
  MESSAGE_PAGE_SIZE: 50,
  MAX_MESSAGE_LENGTH: 4000,
  TYPING_INDICATOR_TIMEOUT: 3000,
  FILE_PREVIEW_SIZE: 200,
  EMOJI_PICKER_RECENT_COUNT: 24,
} as const

// Task/Project Configuration
export const PROJECT_CONFIG = {
  DEFAULT_COLUMNS: [
    { id: 'todo', title: 'To Do', color: '#6B7280' },
    { id: 'in-progress', title: 'In Progress', color: '#3B82F6' },
    { id: 'review', title: 'Review', color: '#F59E0B' },
    { id: 'done', title: 'Done', color: '#10B981' },
  ],
  TASK_PRIORITIES: [
    { id: 'low', label: 'Low', color: '#6B7280' },
    { id: 'medium', label: 'Medium', color: '#F59E0B' },
    { id: 'high', label: 'High', color: '#EF4444' },
    { id: 'urgent', label: 'Urgent', color: '#DC2626' },
  ],
  TASK_LABELS: [
    { id: 'bug', label: 'Bug', color: '#EF4444' },
    { id: 'feature', label: 'Feature', color: '#3B82F6' },
    { id: 'improvement', label: 'Improvement', color: '#10B981' },
    { id: 'documentation', label: 'Documentation', color: '#8B5CF6' },
    { id: 'testing', label: 'Testing', color: '#F59E0B' },
  ],
} as const

// Search Configuration
export const SEARCH_CONFIG = {
  DEBOUNCE_DELAY: 300,
  MIN_SEARCH_LENGTH: 2,
  MAX_RESULTS: 50,
  FUSE_OPTIONS: {
    threshold: 0.3,
    location: 0,
    distance: 100,
    maxPatternLength: 32,
    minMatchCharLength: 2,
  },
} as const

// Animation Configuration
export const ANIMATION_CONFIG = {
  DURATION: {
    FAST: 0.15,
    NORMAL: 0.3,
    SLOW: 0.5,
  },
  EASING: {
    EASE_OUT: [0.0, 0.0, 0.2, 1],
    EASE_IN_OUT: [0.4, 0.0, 0.2, 1],
    BOUNCE: [0.68, -0.55, 0.265, 1.55],
  },
} as const

// Local Storage Keys
export const STORAGE_KEYS = {
  AUTH_TOKEN: 'synergysphere-auth-token',
  REFRESH_TOKEN: 'synergysphere-refresh-token',
  USER_PREFERENCES: 'synergysphere-user-preferences',
  SIDEBAR_STATE: 'synergysphere-sidebar-state',
  RECENT_SEARCHES: 'synergysphere-recent-searches',
  DRAFT_MESSAGES: 'synergysphere-draft-messages',
} as const

// Error Messages
export const ERROR_MESSAGES = {
  NETWORK_ERROR: 'Network error. Please check your connection.',
  UNAUTHORIZED: 'You are not authorized to perform this action.',
  FORBIDDEN: 'Access denied.',
  NOT_FOUND: 'The requested resource was not found.',
  SERVER_ERROR: 'Server error. Please try again later.',
  VALIDATION_ERROR: 'Please check your input and try again.',
  FILE_TOO_LARGE: 'File size exceeds the maximum limit.',
  INVALID_FILE_TYPE: 'Invalid file type.',
} as const

// Success Messages
export const SUCCESS_MESSAGES = {
  LOGIN_SUCCESS: 'Welcome back!',
  LOGOUT_SUCCESS: 'You have been logged out successfully.',
  PROFILE_UPDATED: 'Profile updated successfully.',
  PASSWORD_CHANGED: 'Password changed successfully.',
  INVITATION_SENT: 'Invitation sent successfully.',
  TASK_CREATED: 'Task created successfully.',
  PROJECT_CREATED: 'Project created successfully.',
  FILE_UPLOADED: 'File uploaded successfully.',
  MESSAGE_SENT: 'Message sent.',
} as const

// Feature Flags
export const FEATURE_FLAGS = {
  ENABLE_DARK_MODE: true,
  ENABLE_NOTIFICATIONS: true,
  ENABLE_FILE_SHARING: true,
  ENABLE_VIDEO_CALLS: false, // Future feature
  ENABLE_AI_ASSISTANT: false, // Future feature
  ENABLE_ANALYTICS: false, // Future feature
} as const
