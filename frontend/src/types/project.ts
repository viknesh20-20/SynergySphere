import { BaseEntity, Priority, ProjectStatus, TaskStatus, FileInfo, ColorOption } from './common'
import { PublicUser } from './user'
import { TeamSummary } from './team'

export interface Project extends BaseEntity {
  name: string
  description?: string
  key: string // Unique project key (e.g., "PROJ-001")
  
  // Organization
  teamId: string
  team: TeamSummary
  ownerId: string
  owner: PublicUser
  
  // Visual
  avatar?: string
  coverImage?: string
  color: string
  icon?: string
  
  // Status and progress
  status: ProjectStatus
  progress: number // 0-100
  priority: Priority
  
  // Dates
  startDate?: string
  dueDate?: string
  completedAt?: string
  
  // Statistics
  taskCount: number
  completedTaskCount: number
  memberCount: number
  
  // Settings
  isPublic: boolean
  isArchived: boolean
  archivedAt?: string
  archivedBy?: string
  
  // Metadata
  tags: string[]
  category?: string
  budget?: number
  estimatedHours?: number
  actualHours?: number
}

export interface ProjectMember {
  id: string
  projectId: string
  userId: string
  user: PublicUser
  role: 'owner' | 'admin' | 'member' | 'viewer'
  joinedAt: string
  addedBy: string
  isActive: boolean
  
  // Permissions
  canEditTasks: boolean
  canDeleteTasks: boolean
  canInviteMembers: boolean
  canEditProject: boolean
}

export interface ProjectColumn {
  id: string
  projectId: string
  name: string
  description?: string
  color: string
  position: number
  taskCount: number
  
  // Settings
  isCollapsed: boolean
  taskLimit?: number
  
  // Workflow
  isDefault: boolean
  isCompleted: boolean // Tasks in this column are considered completed
}

export interface Task extends BaseEntity {
  title: string
  description?: string
  key: string // Unique task key (e.g., "TASK-001")
  
  // Organization
  projectId: string
  project: Pick<Project, 'id' | 'name' | 'key' | 'color'>
  columnId: string
  column: Pick<ProjectColumn, 'id' | 'name' | 'color'>
  
  // Assignment
  assigneeId?: string
  assignee?: PublicUser
  reporterId: string
  reporter: PublicUser
  
  // Status and priority
  status: TaskStatus
  priority: Priority
  
  // Dates
  dueDate?: string
  startDate?: string
  completedAt?: string
  
  // Progress
  progress: number // 0-100
  estimatedHours?: number
  actualHours?: number
  
  // Visual
  color?: string
  labels: TaskLabel[]
  
  // Hierarchy
  parentTaskId?: string
  parentTask?: Pick<Task, 'id' | 'title' | 'key'>
  subtaskCount: number
  
  // Metadata
  position: number // Position within column
  attachmentCount: number
  commentCount: number
  
  // Flags
  isBlocked: boolean
  blockedReason?: string
  isFlagged: boolean
  isArchived: boolean
}

export interface TaskLabel {
  id: string
  name: string
  color: string
  description?: string
}

export interface TaskComment {
  id: string
  taskId: string
  userId: string
  user: PublicUser
  content: string
  
  // Metadata
  createdAt: string
  updatedAt: string
  editedAt?: string
  
  // Hierarchy
  parentCommentId?: string
  replyCount: number
  
  // Attachments
  attachments: FileInfo[]
  
  // Reactions
  reactions: TaskCommentReaction[]
}

export interface TaskCommentReaction {
  id: string
  commentId: string
  userId: string
  user: PublicUser
  emoji: string
  createdAt: string
}

export interface TaskAttachment extends FileInfo {
  taskId: string
  uploadedBy: string
  uploadedByUser: PublicUser
}

export interface TaskActivity {
  id: string
  taskId: string
  userId: string
  user: PublicUser
  type: 'created' | 'updated' | 'assigned' | 'unassigned' | 'moved' | 'commented' | 'completed' | 'reopened'
  description: string
  changes?: Record<string, { from: any; to: any }>
  createdAt: string
}

// Project creation and updates
export interface CreateProjectRequest {
  name: string
  description?: string
  teamId: string
  color?: string
  icon?: string
  priority?: Priority
  startDate?: string
  dueDate?: string
  isPublic?: boolean
  tags?: string[]
  category?: string
  budget?: number
  estimatedHours?: number
}

export interface UpdateProjectRequest {
  name?: string
  description?: string
  color?: string
  icon?: string
  avatar?: File
  coverImage?: File
  priority?: Priority
  startDate?: string
  dueDate?: string
  status?: ProjectStatus
  isPublic?: boolean
  tags?: string[]
  category?: string
  budget?: number
  estimatedHours?: number
}

// Task creation and updates
export interface CreateTaskRequest {
  title: string
  description?: string
  projectId: string
  columnId: string
  assigneeId?: string
  priority?: Priority
  dueDate?: string
  startDate?: string
  estimatedHours?: number
  labels?: string[]
  parentTaskId?: string
}

export interface UpdateTaskRequest {
  title?: string
  description?: string
  columnId?: string
  assigneeId?: string
  priority?: Priority
  dueDate?: string
  startDate?: string
  status?: TaskStatus
  progress?: number
  estimatedHours?: number
  actualHours?: number
  labels?: string[]
  color?: string
  isBlocked?: boolean
  blockedReason?: string
  isFlagged?: boolean
}

export interface MoveTaskRequest {
  taskId: string
  columnId: string
  position: number
}

export interface BulkUpdateTasksRequest {
  taskIds: string[]
  updates: Partial<UpdateTaskRequest>
}

// Project search and filtering
export interface ProjectSearchFilters {
  query?: string
  teamId?: string
  status?: ProjectStatus[]
  priority?: Priority[]
  tags?: string[]
  category?: string
  ownerId?: string
  memberUserId?: string
  dueDateBefore?: string
  dueDateAfter?: string
  createdAfter?: string
  createdBefore?: string
  isArchived?: boolean
}

export interface TaskSearchFilters {
  query?: string
  projectId?: string
  columnId?: string
  assigneeId?: string
  reporterId?: string
  status?: TaskStatus[]
  priority?: Priority[]
  labels?: string[]
  dueDateBefore?: string
  dueDateAfter?: string
  createdAfter?: string
  createdBefore?: string
  isBlocked?: boolean
  isFlagged?: boolean
  isArchived?: boolean
  hasSubtasks?: boolean
  parentTaskId?: string
}

// Project templates
export interface ProjectTemplate {
  id: string
  name: string
  description: string
  category: string
  thumbnail?: string
  color: string
  icon?: string
  
  // Template data
  columns: Omit<ProjectColumn, 'id' | 'projectId' | 'taskCount'>[]
  defaultLabels: Omit<TaskLabel, 'id'>[]
  sampleTasks?: Omit<Task, 'id' | 'projectId' | 'columnId' | 'createdAt' | 'updatedAt'>[]
  
  // Metadata
  isPopular: boolean
  usageCount: number
  createdBy?: string
  tags: string[]
}

// Project analytics
export interface ProjectAnalytics {
  overview: {
    totalTasks: number
    completedTasks: number
    overdueTasks: number
    tasksInProgress: number
    completionRate: number
    averageTaskDuration: number
  }
  
  timeline: {
    tasksCreated: { date: string; count: number }[]
    tasksCompleted: { date: string; count: number }[]
    burndownChart: { date: string; remaining: number; ideal: number }[]
  }
  
  team: {
    memberProductivity: { userId: string; userName: string; tasksCompleted: number; averageDuration: number }[]
    workloadDistribution: { userId: string; userName: string; assignedTasks: number; completedTasks: number }[]
  }
  
  performance: {
    velocityTrend: { period: string; tasksCompleted: number; storyPoints?: number }[]
    cycleTime: { average: number; median: number; trend: 'up' | 'down' | 'stable' }
    leadTime: { average: number; median: number; trend: 'up' | 'down' | 'stable' }
  }
}

// Utility types
export type ProjectSummary = Pick<Project, 'id' | 'name' | 'key' | 'color' | 'status' | 'progress' | 'taskCount' | 'memberCount'>
export type TaskSummary = Pick<Task, 'id' | 'title' | 'key' | 'status' | 'priority' | 'assigneeId' | 'dueDate'>

// Board view types
export interface BoardColumn extends ProjectColumn {
  tasks: Task[]
}

export interface BoardView {
  columns: BoardColumn[]
  filters: TaskSearchFilters
  groupBy?: 'column' | 'assignee' | 'priority' | 'label'
  sortBy?: 'created' | 'updated' | 'priority' | 'dueDate' | 'title'
  sortOrder?: 'asc' | 'desc'
}
