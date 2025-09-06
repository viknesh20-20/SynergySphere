import { api } from './api'
import {
  Invitation,
  PendingInvitation,
  InvitationLink,
  SendInvitationRequest,
  SendInvitationResponse,
  AcceptInvitationRequest,
  AcceptInvitationResponse,
  RejectInvitationRequest,
  CreateInvitationLinkRequest,
  CreateInvitationLinkResponse,
  JoinViaLinkRequest,
} from '@/types/invitation'

// Invitation API endpoints
export const invitationApi = {
  // Send email invitations
  sendInvitations: async (request: SendInvitationRequest): Promise<SendInvitationResponse> => {
    const response = await api.post('/invitations/send', request)
    return response.data
  },

  // Accept invitation (for both existing and new users)
  acceptInvitation: async (request: AcceptInvitationRequest): Promise<AcceptInvitationResponse> => {
    const response = await api.post('/invitations/accept', request)
    return response.data
  },

  // Reject invitation
  rejectInvitation: async (request: RejectInvitationRequest): Promise<void> => {
    await api.post('/invitations/reject', request)
  },

  // Get invitation details by token (for acceptance page)
  getInvitationByToken: async (token: string): Promise<Invitation> => {
    const response = await api.get(`/invitations/token/${token}`)
    return response.data
  },

  // Resend invitation
  resendInvitation: async (invitationId: string): Promise<void> => {
    await api.post(`/invitations/${invitationId}/resend`)
  },

  // Cancel invitation
  cancelInvitation: async (invitationId: string): Promise<void> => {
    await api.delete(`/invitations/${invitationId}`)
  },

  // Get all invitations for a team (admin/owner only)
  getTeamInvitations: async (teamId: string): Promise<Invitation[]> => {
    const response = await api.get(`/teams/${teamId}/invitations`)
    return response.data
  },

  // Get pending invitations for current user
  getPendingInvitations: async (): Promise<PendingInvitation[]> => {
    const response = await api.get('/invitations/pending')
    return response.data
  },

  // Create invitation link
  createInvitationLink: async (request: CreateInvitationLinkRequest): Promise<CreateInvitationLinkResponse> => {
    const response = await api.post('/invitations/links', request)
    return response.data
  },

  // Join team via invitation link
  joinViaLink: async (request: JoinViaLinkRequest): Promise<AcceptInvitationResponse> => {
    const response = await api.post('/invitations/links/join', request)
    return response.data
  },

  // Get invitation links for a team
  getInvitationLinks: async (teamId: string): Promise<InvitationLink[]> => {
    const response = await api.get(`/teams/${teamId}/invitation-links`)
    return response.data
  },

  // Deactivate invitation link
  deactivateInvitationLink: async (linkId: string): Promise<void> => {
    await api.patch(`/invitations/links/${linkId}/deactivate`)
  },

  // Get invitation link details by token
  getInvitationLinkByToken: async (token: string): Promise<InvitationLink> => {
    const response = await api.get(`/invitations/links/token/${token}`)
    return response.data
  },

  // Bulk operations
  bulkCancelInvitations: async (invitationIds: string[]): Promise<void> => {
    await api.post('/invitations/bulk/cancel', { invitationIds })
  },

  bulkResendInvitations: async (invitationIds: string[]): Promise<void> => {
    await api.post('/invitations/bulk/resend', { invitationIds })
  },

  // Statistics
  getInvitationStats: async (teamId: string): Promise<{
    total: number
    pending: number
    accepted: number
    rejected: number
    expired: number
  }> => {
    const response = await api.get(`/teams/${teamId}/invitations/stats`)
    return response.data
  },
}

// Utility functions for invitation validation
export const invitationUtils = {
  isValidEmail: (email: string): boolean => {
    const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/
    return emailRegex.test(email)
  },

  isValidRole: (role: string): boolean => {
    return ['ADMIN', 'MEMBER', 'VIEWER'].includes(role)
  },

  isInvitationExpired: (expiresAt: string): boolean => {
    return new Date(expiresAt) < new Date()
  },

  canResendInvitation: (invitation: Invitation): boolean => {
    return invitation.status === 'PENDING' && !invitationUtils.isInvitationExpired(invitation.expiresAt)
  },

  canCancelInvitation: (invitation: Invitation): boolean => {
    return invitation.status === 'PENDING'
  },

  formatExpirationTime: (expiresAt: string): string => {
    const now = new Date()
    const expiry = new Date(expiresAt)
    const diffMs = expiry.getTime() - now.getTime()
    
    if (diffMs <= 0) {
      return 'Expired'
    }
    
    const diffDays = Math.floor(diffMs / (1000 * 60 * 60 * 24))
    const diffHours = Math.floor((diffMs % (1000 * 60 * 60 * 24)) / (1000 * 60 * 60))
    
    if (diffDays > 0) {
      return `${diffDays} day${diffDays > 1 ? 's' : ''} remaining`
    } else if (diffHours > 0) {
      return `${diffHours} hour${diffHours > 1 ? 's' : ''} remaining`
    } else {
      const diffMinutes = Math.floor((diffMs % (1000 * 60 * 60)) / (1000 * 60))
      return `${diffMinutes} minute${diffMinutes > 1 ? 's' : ''} remaining`
    }
  },

  getRoleDisplayName: (role: string): string => {
    switch (role) {
      case 'ADMIN':
        return 'Administrator'
      case 'MEMBER':
        return 'Member'
      case 'VIEWER':
        return 'Viewer'
      default:
        return role
    }
  },

  getStatusDisplayName: (status: string): string => {
    switch (status) {
      case 'PENDING':
        return 'Pending'
      case 'ACCEPTED':
        return 'Accepted'
      case 'REJECTED':
        return 'Rejected'
      case 'EXPIRED':
        return 'Expired'
      case 'CANCELLED':
        return 'Cancelled'
      default:
        return status
    }
  },

  getStatusColor: (status: string): string => {
    switch (status) {
      case 'PENDING':
        return 'text-yellow-600 bg-yellow-100'
      case 'ACCEPTED':
        return 'text-green-600 bg-green-100'
      case 'REJECTED':
        return 'text-red-600 bg-red-100'
      case 'EXPIRED':
        return 'text-gray-600 bg-gray-100'
      case 'CANCELLED':
        return 'text-gray-600 bg-gray-100'
      default:
        return 'text-gray-600 bg-gray-100'
    }
  },

  validateInvitationEmails: (emails: string[]): { valid: string[], invalid: string[] } => {
    const valid: string[] = []
    const invalid: string[] = []
    
    emails.forEach(email => {
      const trimmedEmail = email.trim().toLowerCase()
      if (invitationUtils.isValidEmail(trimmedEmail)) {
        valid.push(trimmedEmail)
      } else {
        invalid.push(email)
      }
    })
    
    return { valid, invalid }
  },

  generateShareableUrl: (token: string): string => {
    const baseUrl = window.location.origin
    return `${baseUrl}/invite/${token}`
  },
}
