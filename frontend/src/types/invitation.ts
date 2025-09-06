// Invitation system types and interfaces

export interface Invitation {
  id: string
  inviterUserId: string
  inviterName: string
  inviterEmail: string
  inviteeEmail: string
  teamId: string
  teamName: string
  role: TeamRole
  status: InvitationStatus
  invitationToken: string
  expiresAt: string
  createdAt: string
  updatedAt: string
  acceptedAt?: string
  rejectedAt?: string
  message?: string
}

export interface PendingInvitation {
  id: string
  inviterName: string
  teamName: string
  role: TeamRole
  message?: string
  expiresAt: string
  createdAt: string
}

export interface InvitationLink {
  id: string
  teamId: string
  teamName: string
  role: TeamRole
  invitationToken: string
  expiresAt: string
  maxUses?: number
  currentUses: number
  isActive: boolean
  createdBy: string
  createdAt: string
}

export enum InvitationStatus {
  PENDING = 'PENDING',
  ACCEPTED = 'ACCEPTED',
  REJECTED = 'REJECTED',
  EXPIRED = 'EXPIRED',
  CANCELLED = 'CANCELLED'
}

export enum TeamRole {
  ADMIN = 'ADMIN',
  MEMBER = 'MEMBER',
  VIEWER = 'VIEWER'
}

// API Request/Response Types
export interface SendInvitationRequest {
  emails: string[]
  teamId: string
  role: TeamRole
  message?: string
  expiresInDays?: number
}

export interface SendInvitationResponse {
  invitations: Invitation[]
  failedEmails: string[]
  message: string
}

export interface AcceptInvitationRequest {
  invitationToken: string
  firstName?: string
  lastName?: string
  password?: string
}

export interface AcceptInvitationResponse {
  success: boolean
  message: string
  user?: {
    id: string
    email: string
    firstName: string
    lastName: string
  }
  team?: {
    id: string
    name: string
    role: TeamRole
  }
}

export interface RejectInvitationRequest {
  invitationToken: string
  reason?: string
}

export interface CreateInvitationLinkRequest {
  teamId: string
  role: TeamRole
  expiresInDays?: number
  maxUses?: number
}

export interface CreateInvitationLinkResponse {
  invitationLink: InvitationLink
  shareableUrl: string
}

export interface JoinViaLinkRequest {
  invitationToken: string
  firstName?: string
  lastName?: string
  password?: string
}

// Component Props Types
export interface InvitationModalProps {
  isOpen: boolean
  onClose: () => void
  teamId: string
  teamName: string
  onInvitationsSent: (invitations: Invitation[]) => void
}

export interface InvitationListProps {
  invitations: Invitation[]
  onResendInvitation: (invitationId: string) => void
  onCancelInvitation: (invitationId: string) => void
  onRefresh: () => void
}

export interface InvitationAcceptanceProps {
  invitationToken: string
  onAccepted: () => void
  onRejected: () => void
}

export interface InvitationLinkManagerProps {
  teamId: string
  teamName: string
  invitationLinks: InvitationLink[]
  onCreateLink: (request: CreateInvitationLinkRequest) => void
  onDeactivateLink: (linkId: string) => void
  onRefresh: () => void
}

// State Management Types
export interface InvitationState {
  invitations: Invitation[]
  pendingInvitations: PendingInvitation[]
  invitationLinks: InvitationLink[]
  isLoading: boolean
  error: string | null
}

export interface InvitationActions {
  sendInvitations: (request: SendInvitationRequest) => Promise<SendInvitationResponse>
  acceptInvitation: (request: AcceptInvitationRequest) => Promise<AcceptInvitationResponse>
  rejectInvitation: (request: RejectInvitationRequest) => Promise<void>
  resendInvitation: (invitationId: string) => Promise<void>
  cancelInvitation: (invitationId: string) => Promise<void>
  createInvitationLink: (request: CreateInvitationLinkRequest) => Promise<CreateInvitationLinkResponse>
  joinViaLink: (request: JoinViaLinkRequest) => Promise<AcceptInvitationResponse>
  deactivateInvitationLink: (linkId: string) => Promise<void>
  fetchTeamInvitations: (teamId: string) => Promise<Invitation[]>
  fetchPendingInvitations: () => Promise<PendingInvitation[]>
  fetchInvitationLinks: (teamId: string) => Promise<InvitationLink[]>
  clearError: () => void
}

// Utility Types
export interface InvitationValidation {
  isValidEmail: (email: string) => boolean
  isValidRole: (role: string) => boolean
  isInvitationExpired: (expiresAt: string) => boolean
  canResendInvitation: (invitation: Invitation) => boolean
  canCancelInvitation: (invitation: Invitation) => boolean
}

export interface InvitationFilters {
  status?: InvitationStatus
  role?: TeamRole
  dateRange?: {
    from: string
    to: string
  }
  search?: string
}

export interface InvitationStats {
  total: number
  pending: number
  accepted: number
  rejected: number
  expired: number
}
