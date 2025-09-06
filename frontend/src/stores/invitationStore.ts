import { create } from 'zustand'
import { devtools } from 'zustand/middleware'
import {
  Invitation,
  PendingInvitation,
  InvitationLink,
  InvitationState,
  InvitationActions,
  SendInvitationRequest,
  AcceptInvitationRequest,
  RejectInvitationRequest,
  CreateInvitationLinkRequest,
  JoinViaLinkRequest,
} from '@/types/invitation'
import { invitationApi } from '@/lib/invitationApi'

interface InvitationStore extends InvitationState, InvitationActions {}

export const useInvitationStore = create<InvitationStore>()(
  devtools(
    (set, get) => ({
      // Initial state
      invitations: [],
      pendingInvitations: [],
      invitationLinks: [],
      isLoading: false,
      error: null,

      // Actions
      sendInvitations: async (request: SendInvitationRequest) => {
        set({ isLoading: true, error: null })
        try {
          const response = await invitationApi.sendInvitations(request)
          
          // Update invitations list if we're viewing the same team
          const currentInvitations = get().invitations
          const updatedInvitations = [...currentInvitations, ...response.invitations]
          
          set({ 
            invitations: updatedInvitations,
            isLoading: false 
          })
          
          return response
        } catch (error: any) {
          const errorMessage = error.response?.data?.message || 'Failed to send invitations'
          set({ error: errorMessage, isLoading: false })
          throw error
        }
      },

      acceptInvitation: async (request: AcceptInvitationRequest) => {
        set({ isLoading: true, error: null })
        try {
          const response = await invitationApi.acceptInvitation(request)
          
          // Remove from pending invitations if it exists
          const currentPending = get().pendingInvitations
          const updatedPending = currentPending.filter(
            inv => inv.id !== request.invitationToken
          )
          
          set({ 
            pendingInvitations: updatedPending,
            isLoading: false 
          })
          
          return response
        } catch (error: any) {
          const errorMessage = error.response?.data?.message || 'Failed to accept invitation'
          set({ error: errorMessage, isLoading: false })
          throw error
        }
      },

      rejectInvitation: async (request: RejectInvitationRequest) => {
        set({ isLoading: true, error: null })
        try {
          await invitationApi.rejectInvitation(request)
          
          // Remove from pending invitations
          const currentPending = get().pendingInvitations
          const updatedPending = currentPending.filter(
            inv => inv.id !== request.invitationToken
          )
          
          set({ 
            pendingInvitations: updatedPending,
            isLoading: false 
          })
        } catch (error: any) {
          const errorMessage = error.response?.data?.message || 'Failed to reject invitation'
          set({ error: errorMessage, isLoading: false })
          throw error
        }
      },

      resendInvitation: async (invitationId: string) => {
        set({ isLoading: true, error: null })
        try {
          await invitationApi.resendInvitation(invitationId)
          
          // Update the invitation status or timestamp if needed
          const currentInvitations = get().invitations
          const updatedInvitations = currentInvitations.map(inv =>
            inv.id === invitationId 
              ? { ...inv, updatedAt: new Date().toISOString() }
              : inv
          )
          
          set({ 
            invitations: updatedInvitations,
            isLoading: false 
          })
        } catch (error: any) {
          const errorMessage = error.response?.data?.message || 'Failed to resend invitation'
          set({ error: errorMessage, isLoading: false })
          throw error
        }
      },

      cancelInvitation: async (invitationId: string) => {
        set({ isLoading: true, error: null })
        try {
          await invitationApi.cancelInvitation(invitationId)
          
          // Remove from invitations list
          const currentInvitations = get().invitations
          const updatedInvitations = currentInvitations.filter(
            inv => inv.id !== invitationId
          )
          
          set({ 
            invitations: updatedInvitations,
            isLoading: false 
          })
        } catch (error: any) {
          const errorMessage = error.response?.data?.message || 'Failed to cancel invitation'
          set({ error: errorMessage, isLoading: false })
          throw error
        }
      },

      createInvitationLink: async (request: CreateInvitationLinkRequest) => {
        set({ isLoading: true, error: null })
        try {
          const response = await invitationApi.createInvitationLink(request)
          
          // Add to invitation links list
          const currentLinks = get().invitationLinks
          const updatedLinks = [...currentLinks, response.invitationLink]
          
          set({ 
            invitationLinks: updatedLinks,
            isLoading: false 
          })
          
          return response
        } catch (error: any) {
          const errorMessage = error.response?.data?.message || 'Failed to create invitation link'
          set({ error: errorMessage, isLoading: false })
          throw error
        }
      },

      joinViaLink: async (request: JoinViaLinkRequest) => {
        set({ isLoading: true, error: null })
        try {
          const response = await invitationApi.joinViaLink(request)
          set({ isLoading: false })
          return response
        } catch (error: any) {
          const errorMessage = error.response?.data?.message || 'Failed to join via link'
          set({ error: errorMessage, isLoading: false })
          throw error
        }
      },

      deactivateInvitationLink: async (linkId: string) => {
        set({ isLoading: true, error: null })
        try {
          await invitationApi.deactivateInvitationLink(linkId)
          
          // Update the link status
          const currentLinks = get().invitationLinks
          const updatedLinks = currentLinks.map(link =>
            link.id === linkId 
              ? { ...link, isActive: false }
              : link
          )
          
          set({ 
            invitationLinks: updatedLinks,
            isLoading: false 
          })
        } catch (error: any) {
          const errorMessage = error.response?.data?.message || 'Failed to deactivate invitation link'
          set({ error: errorMessage, isLoading: false })
          throw error
        }
      },

      fetchTeamInvitations: async (teamId: string) => {
        set({ isLoading: true, error: null })
        try {
          const invitations = await invitationApi.getTeamInvitations(teamId)
          set({ 
            invitations,
            isLoading: false 
          })
          return invitations
        } catch (error: any) {
          const errorMessage = error.response?.data?.message || 'Failed to fetch team invitations'
          set({ error: errorMessage, isLoading: false })
          throw error
        }
      },

      fetchPendingInvitations: async () => {
        set({ isLoading: true, error: null })
        try {
          const pendingInvitations = await invitationApi.getPendingInvitations()
          set({ 
            pendingInvitations,
            isLoading: false 
          })
          return pendingInvitations
        } catch (error: any) {
          const errorMessage = error.response?.data?.message || 'Failed to fetch pending invitations'
          set({ error: errorMessage, isLoading: false })
          throw error
        }
      },

      fetchInvitationLinks: async (teamId: string) => {
        set({ isLoading: true, error: null })
        try {
          const invitationLinks = await invitationApi.getInvitationLinks(teamId)
          set({ 
            invitationLinks,
            isLoading: false 
          })
          return invitationLinks
        } catch (error: any) {
          const errorMessage = error.response?.data?.message || 'Failed to fetch invitation links'
          set({ error: errorMessage, isLoading: false })
          throw error
        }
      },

      clearError: () => {
        set({ error: null })
      },
    }),
    {
      name: 'invitation-store',
    }
  )
)
