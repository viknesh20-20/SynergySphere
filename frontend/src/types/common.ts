/**
 * Common type definitions used across the application
 */

// Base entity interface
export interface BaseEntity {
  id: string
  createdAt: string
  updatedAt: string
}

// API Response wrapper
export interface ApiResponse<T = any> {
  data: T
  message?: string
  success: boolean
  timestamp: string
}

// Paginated response
export interface PaginatedResponse<T> {
  data: T[]
  pagination: {
    page: number
    limit: number
    total: number
    totalPages: number
    hasNext: boolean
    hasPrev: boolean
  }
}

// Error response
export interface ApiError {
  message: string
  code?: string
  details?: Record<string, any>
  timestamp: string
}

// Loading states
export type LoadingState = 'idle' | 'loading' | 'success' | 'error'

// Generic async state
export interface AsyncState<T = any> {
  data: T | null
  loading: boolean
  error: string | null
}

// File upload types
export interface FileUpload {
  file: File
  progress: number
  status: 'pending' | 'uploading' | 'success' | 'error'
  error?: string
}

// Search and filter types
export interface SearchFilters {
  query?: string
  tags?: string[]
  dateRange?: {
    start: string
    end: string
  }
  sortBy?: string
  sortOrder?: 'asc' | 'desc'
}

// Notification types
export type NotificationType = 'info' | 'success' | 'warning' | 'error'

export interface Notification {
  id: string
  type: NotificationType
  title: string
  message: string
  duration?: number
  actions?: NotificationAction[]
  createdAt: string
  read: boolean
}

export interface NotificationAction {
  label: string
  action: () => void
  variant?: 'primary' | 'secondary'
}

// Theme types
export type ThemeMode = 'light' | 'dark' | 'system'

// Status types
export type OnlineStatus = 'online' | 'away' | 'busy' | 'offline'

// Permission types
export type Permission = 
  | 'read'
  | 'write'
  | 'delete'
  | 'admin'
  | 'invite'
  | 'manage_members'
  | 'manage_settings'

// Role types
export type UserRole = 'admin' | 'member' | 'viewer' | 'guest'
export type TeamRole = 'owner' | 'admin' | 'member' | 'viewer'

// Priority levels
export type Priority = 'low' | 'medium' | 'high' | 'urgent'

// Task/Project status
export type TaskStatus = 'todo' | 'in-progress' | 'review' | 'done' | 'cancelled'
export type ProjectStatus = 'planning' | 'active' | 'on-hold' | 'completed' | 'cancelled'

// File types
export interface FileInfo {
  id: string
  name: string
  size: number
  type: string
  url: string
  thumbnailUrl?: string
  uploadedBy: string
  uploadedAt: string
}

// Color types
export interface ColorOption {
  id: string
  name: string
  value: string
  textColor?: string
}

// Dropdown/Select option
export interface SelectOption<T = string> {
  label: string
  value: T
  disabled?: boolean
  icon?: string
}

// Form field types
export type FormFieldType = 
  | 'text'
  | 'email'
  | 'password'
  | 'number'
  | 'textarea'
  | 'select'
  | 'multiselect'
  | 'checkbox'
  | 'radio'
  | 'date'
  | 'datetime'
  | 'file'
  | 'color'

// Modal types
export interface ModalProps {
  isOpen: boolean
  onClose: () => void
  title?: string
  size?: 'sm' | 'md' | 'lg' | 'xl' | 'full'
  closeOnOverlayClick?: boolean
  closeOnEscape?: boolean
}

// Toast types
export interface ToastOptions {
  type?: NotificationType
  duration?: number
  position?: 'top-left' | 'top-right' | 'bottom-left' | 'bottom-right' | 'top-center' | 'bottom-center'
  dismissible?: boolean
}

// Navigation types
export interface NavItem {
  id: string
  label: string
  icon?: string
  href?: string
  onClick?: () => void
  children?: NavItem[]
  badge?: string | number
  disabled?: boolean
  external?: boolean
}

// Breadcrumb types
export interface BreadcrumbItem {
  label: string
  href?: string
  current?: boolean
}

// Table types
export interface TableColumn<T = any> {
  key: keyof T | string
  label: string
  sortable?: boolean
  width?: string | number
  align?: 'left' | 'center' | 'right'
  render?: (value: any, row: T) => React.ReactNode
}

export interface TableProps<T = any> {
  data: T[]
  columns: TableColumn<T>[]
  loading?: boolean
  sortBy?: string
  sortOrder?: 'asc' | 'desc'
  onSort?: (key: string) => void
  onRowClick?: (row: T) => void
  emptyMessage?: string
  className?: string
}

// Chart/Analytics types
export interface ChartDataPoint {
  label: string
  value: number
  color?: string
}

export interface TimeSeriesDataPoint {
  timestamp: string
  value: number
  label?: string
}

// Keyboard shortcut types
export interface KeyboardShortcut {
  key: string
  ctrlKey?: boolean
  altKey?: boolean
  shiftKey?: boolean
  metaKey?: boolean
  description: string
  action: () => void
}

// Drag and drop types
export interface DragItem {
  id: string
  type: string
  data: any
}

export interface DropResult {
  dragId: string
  dropId: string
  position?: 'before' | 'after' | 'inside'
}

// WebSocket message types
export interface WebSocketMessage<T = any> {
  type: string
  payload: T
  timestamp: string
  userId?: string
}

// Activity/Audit log types
export interface ActivityLog {
  id: string
  userId: string
  userName: string
  userAvatar?: string
  action: string
  resource: string
  resourceId: string
  details?: Record<string, any>
  timestamp: string
  ipAddress?: string
  userAgent?: string
}

// Export utility types
export type Prettify<T> = {
  [K in keyof T]: T[K]
} & {}

export type Optional<T, K extends keyof T> = Omit<T, K> & Partial<Pick<T, K>>

export type RequiredFields<T, K extends keyof T> = T & Required<Pick<T, K>>

export type DeepPartial<T> = {
  [P in keyof T]?: T[P] extends object ? DeepPartial<T[P]> : T[P]
}
