import React, { useState } from 'react'
import { 
  Mail, 
  MoreVertical, 
  RefreshCw, 
  X, 
  Clock, 
  CheckCircle, 
  XCircle,
  AlertCircle,
  Search,
  Filter
} from 'lucide-react'
import { Invitation, InvitationStatus, TeamRole } from '@/types/invitation'
import { useInvitationStore } from '@/stores/invitationStore'
import { invitationUtils } from '@/lib/invitationApi'

interface InvitationListProps {
  teamId: string
  invitations: Invitation[]
  onRefresh: () => void
}

export const InvitationList: React.FC<InvitationListProps> = ({
  teamId,
  invitations,
  onRefresh,
}) => {
  const [searchTerm, setSearchTerm] = useState('')
  const [statusFilter, setStatusFilter] = useState<InvitationStatus | 'ALL'>('ALL')
  const [roleFilter, setRoleFilter] = useState<TeamRole | 'ALL'>('ALL')
  const [selectedInvitations, setSelectedInvitations] = useState<string[]>([])
  const [actionMenuOpen, setActionMenuOpen] = useState<string | null>(null)

  const { resendInvitation, cancelInvitation, isLoading } = useInvitationStore()

  // Filter invitations based on search and filters
  const filteredInvitations = invitations.filter(invitation => {
    const matchesSearch = 
      invitation.inviteeEmail.toLowerCase().includes(searchTerm.toLowerCase()) ||
      invitation.inviterName.toLowerCase().includes(searchTerm.toLowerCase())
    
    const matchesStatus = statusFilter === 'ALL' || invitation.status === statusFilter
    const matchesRole = roleFilter === 'ALL' || invitation.role === roleFilter
    
    return matchesSearch && matchesStatus && matchesRole
  })

  const handleResendInvitation = async (invitationId: string) => {
    try {
      await resendInvitation(invitationId)
      setActionMenuOpen(null)
      onRefresh()
    } catch (error) {
      console.error('Failed to resend invitation:', error)
    }
  }

  const handleCancelInvitation = async (invitationId: string) => {
    if (window.confirm('Are you sure you want to cancel this invitation?')) {
      try {
        await cancelInvitation(invitationId)
        setActionMenuOpen(null)
        onRefresh()
      } catch (error) {
        console.error('Failed to cancel invitation:', error)
      }
    }
  }

  const toggleInvitationSelection = (invitationId: string) => {
    setSelectedInvitations(prev =>
      prev.includes(invitationId)
        ? prev.filter(id => id !== invitationId)
        : [...prev, invitationId]
    )
  }

  const selectAllInvitations = () => {
    if (selectedInvitations.length === filteredInvitations.length) {
      setSelectedInvitations([])
    } else {
      setSelectedInvitations(filteredInvitations.map(inv => inv.id))
    }
  }

  const getStatusIcon = (status: InvitationStatus) => {
    switch (status) {
      case InvitationStatus.PENDING:
        return <Clock className="w-4 h-4 text-yellow-500" />
      case InvitationStatus.ACCEPTED:
        return <CheckCircle className="w-4 h-4 text-green-500" />
      case InvitationStatus.REJECTED:
        return <XCircle className="w-4 h-4 text-red-500" />
      case InvitationStatus.EXPIRED:
        return <AlertCircle className="w-4 h-4 text-gray-500" />
      case InvitationStatus.CANCELLED:
        return <X className="w-4 h-4 text-gray-500" />
      default:
        return <Clock className="w-4 h-4 text-gray-500" />
    }
  }

  const formatDate = (dateString: string) => {
    return new Date(dateString).toLocaleDateString('en-US', {
      year: 'numeric',
      month: 'short',
      day: 'numeric',
      hour: '2-digit',
      minute: '2-digit',
    })
  }

  return (
    <div className="bg-white rounded-lg shadow">
      {/* Header */}
      <div className="px-6 py-4 border-b border-gray-200">
        <div className="flex items-center justify-between">
          <h3 className="text-lg font-medium text-gray-900">
            Team Invitations ({filteredInvitations.length})
          </h3>
          <button
            onClick={onRefresh}
            disabled={isLoading}
            className="flex items-center px-3 py-2 text-sm font-medium text-gray-700 bg-white border border-gray-300 rounded-md hover:bg-gray-50 disabled:opacity-50"
          >
            <RefreshCw className={`w-4 h-4 mr-2 ${isLoading ? 'animate-spin' : ''}`} />
            Refresh
          </button>
        </div>

        {/* Search and Filters */}
        <div className="mt-4 flex flex-col sm:flex-row gap-4">
          <div className="flex-1 relative">
            <Search className="absolute left-3 top-1/2 transform -translate-y-1/2 text-gray-400 w-4 h-4" />
            <input
              type="text"
              placeholder="Search by email or inviter name..."
              value={searchTerm}
              onChange={(e) => setSearchTerm(e.target.value)}
              className="w-full pl-10 pr-4 py-2 border border-gray-300 rounded-md focus:ring-2 focus:ring-blue-500 focus:border-transparent"
            />
          </div>
          
          <div className="flex gap-2">
            <select
              value={statusFilter}
              onChange={(e) => setStatusFilter(e.target.value as InvitationStatus | 'ALL')}
              className="px-3 py-2 border border-gray-300 rounded-md focus:ring-2 focus:ring-blue-500 focus:border-transparent"
            >
              <option value="ALL">All Status</option>
              <option value={InvitationStatus.PENDING}>Pending</option>
              <option value={InvitationStatus.ACCEPTED}>Accepted</option>
              <option value={InvitationStatus.REJECTED}>Rejected</option>
              <option value={InvitationStatus.EXPIRED}>Expired</option>
              <option value={InvitationStatus.CANCELLED}>Cancelled</option>
            </select>
            
            <select
              value={roleFilter}
              onChange={(e) => setRoleFilter(e.target.value as TeamRole | 'ALL')}
              className="px-3 py-2 border border-gray-300 rounded-md focus:ring-2 focus:ring-blue-500 focus:border-transparent"
            >
              <option value="ALL">All Roles</option>
              <option value={TeamRole.ADMIN}>Admin</option>
              <option value={TeamRole.MEMBER}>Member</option>
              <option value={TeamRole.VIEWER}>Viewer</option>
            </select>
          </div>
        </div>
      </div>

      {/* Bulk Actions */}
      {selectedInvitations.length > 0 && (
        <div className="px-6 py-3 bg-blue-50 border-b border-gray-200">
          <div className="flex items-center justify-between">
            <span className="text-sm text-blue-700">
              {selectedInvitations.length} invitation{selectedInvitations.length > 1 ? 's' : ''} selected
            </span>
            <div className="flex gap-2">
              <button
                onClick={() => {
                  // Implement bulk resend
                  console.log('Bulk resend:', selectedInvitations)
                }}
                className="px-3 py-1 text-sm font-medium text-blue-700 bg-blue-100 rounded hover:bg-blue-200"
              >
                Resend Selected
              </button>
              <button
                onClick={() => {
                  // Implement bulk cancel
                  console.log('Bulk cancel:', selectedInvitations)
                }}
                className="px-3 py-1 text-sm font-medium text-red-700 bg-red-100 rounded hover:bg-red-200"
              >
                Cancel Selected
              </button>
            </div>
          </div>
        </div>
      )}

      {/* Invitations List */}
      <div className="divide-y divide-gray-200">
        {filteredInvitations.length === 0 ? (
          <div className="px-6 py-12 text-center">
            <Mail className="w-12 h-12 text-gray-400 mx-auto mb-4" />
            <h3 className="text-lg font-medium text-gray-900 mb-2">No invitations found</h3>
            <p className="text-gray-600">
              {invitations.length === 0 
                ? "No invitations have been sent yet."
                : "No invitations match your current filters."
              }
            </p>
          </div>
        ) : (
          <>
            {/* Select All Header */}
            <div className="px-6 py-3 bg-gray-50">
              <label className="flex items-center">
                <input
                  type="checkbox"
                  checked={selectedInvitations.length === filteredInvitations.length}
                  onChange={selectAllInvitations}
                  className="rounded border-gray-300 text-blue-600 focus:ring-blue-500"
                />
                <span className="ml-2 text-sm font-medium text-gray-700">
                  Select All
                </span>
              </label>
            </div>

            {filteredInvitations.map((invitation) => (
              <div key={invitation.id} className="px-6 py-4 hover:bg-gray-50">
                <div className="flex items-center justify-between">
                  <div className="flex items-center space-x-4">
                    <input
                      type="checkbox"
                      checked={selectedInvitations.includes(invitation.id)}
                      onChange={() => toggleInvitationSelection(invitation.id)}
                      className="rounded border-gray-300 text-blue-600 focus:ring-blue-500"
                    />
                    
                    <div className="flex-1">
                      <div className="flex items-center space-x-3">
                        <div className="flex-shrink-0">
                          {getStatusIcon(invitation.status)}
                        </div>
                        <div>
                          <p className="text-sm font-medium text-gray-900">
                            {invitation.inviteeEmail}
                          </p>
                          <p className="text-sm text-gray-600">
                            Invited by {invitation.inviterName} • {invitationUtils.getRoleDisplayName(invitation.role)}
                          </p>
                        </div>
                      </div>
                      
                      <div className="mt-2 flex items-center space-x-4 text-xs text-gray-500">
                        <span>Sent {formatDate(invitation.createdAt)}</span>
                        {invitation.status === InvitationStatus.PENDING && (
                          <span className="text-yellow-600">
                            {invitationUtils.formatExpirationTime(invitation.expiresAt)}
                          </span>
                        )}
                        {invitation.acceptedAt && (
                          <span className="text-green-600">
                            Accepted {formatDate(invitation.acceptedAt)}
                          </span>
                        )}
                        {invitation.rejectedAt && (
                          <span className="text-red-600">
                            Rejected {formatDate(invitation.rejectedAt)}
                          </span>
                        )}
                      </div>
                    </div>
                  </div>

                  <div className="flex items-center space-x-2">
                    <span className={`inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium ${invitationUtils.getStatusColor(invitation.status)}`}>
                      {invitationUtils.getStatusDisplayName(invitation.status)}
                    </span>

                    {/* Action Menu */}
                    {invitation.status === InvitationStatus.PENDING && (
                      <div className="relative">
                        <button
                          onClick={() => setActionMenuOpen(
                            actionMenuOpen === invitation.id ? null : invitation.id
                          )}
                          className="p-1 text-gray-400 hover:text-gray-600"
                        >
                          <MoreVertical className="w-4 h-4" />
                        </button>

                        {actionMenuOpen === invitation.id && (
                          <div className="absolute right-0 mt-2 w-48 bg-white rounded-md shadow-lg z-10 border border-gray-200">
                            <div className="py-1">
                              {invitationUtils.canResendInvitation(invitation) && (
                                <button
                                  onClick={() => handleResendInvitation(invitation.id)}
                                  className="block w-full text-left px-4 py-2 text-sm text-gray-700 hover:bg-gray-100"
                                >
                                  Resend Invitation
                                </button>
                              )}
                              {invitationUtils.canCancelInvitation(invitation) && (
                                <button
                                  onClick={() => handleCancelInvitation(invitation.id)}
                                  className="block w-full text-left px-4 py-2 text-sm text-red-700 hover:bg-red-50"
                                >
                                  Cancel Invitation
                                </button>
                              )}
                            </div>
                          </div>
                        )}
                      </div>
                    )}
                  </div>
                </div>

                {invitation.message && (
                  <div className="mt-3 ml-8 p-3 bg-gray-50 rounded-md">
                    <p className="text-sm text-gray-700 italic">"{invitation.message}"</p>
                  </div>
                )}
              </div>
            ))}
          </>
        )}
      </div>
    </div>
  )
}
