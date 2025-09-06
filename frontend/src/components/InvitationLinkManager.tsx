import React, { useState } from 'react'
import { 
  Link, 
  Plus, 
  Copy, 
  Eye, 
  EyeOff, 
  MoreVertical, 
  Calendar,
  Users,
  Shield,
  CheckCircle,
  AlertCircle
} from 'lucide-react'
import { InvitationLink, TeamRole, CreateInvitationLinkRequest } from '@/types/invitation'
import { useInvitationStore } from '@/stores/invitationStore'
import { invitationUtils } from '@/lib/invitationApi'

interface InvitationLinkManagerProps {
  teamId: string
  teamName: string
  invitationLinks: InvitationLink[]
  onRefresh: () => void
}

export const InvitationLinkManager: React.FC<InvitationLinkManagerProps> = ({
  teamId,
  teamName,
  invitationLinks,
  onRefresh,
}) => {
  const [showCreateForm, setShowCreateForm] = useState(false)
  const [newLinkRole, setNewLinkRole] = useState<TeamRole>(TeamRole.MEMBER)
  const [newLinkExpiry, setNewLinkExpiry] = useState(7)
  const [newLinkMaxUses, setNewLinkMaxUses] = useState<number | undefined>(undefined)
  const [copiedLinkId, setCopiedLinkId] = useState<string | null>(null)
  const [actionMenuOpen, setActionMenuOpen] = useState<string | null>(null)

  const { createInvitationLink, deactivateInvitationLink, isLoading } = useInvitationStore()

  const handleCreateLink = async (e: React.FormEvent) => {
    e.preventDefault()
    
    try {
      const request: CreateInvitationLinkRequest = {
        teamId,
        role: newLinkRole,
        expiresInDays: newLinkExpiry,
        maxUses: newLinkMaxUses,
      }
      
      await createInvitationLink(request)
      setShowCreateForm(false)
      setNewLinkRole(TeamRole.MEMBER)
      setNewLinkExpiry(7)
      setNewLinkMaxUses(undefined)
      onRefresh()
    } catch (error) {
      console.error('Failed to create invitation link:', error)
    }
  }

  const handleCopyLink = async (link: InvitationLink) => {
    const shareableUrl = invitationUtils.generateShareableUrl(link.invitationToken)
    
    try {
      await navigator.clipboard.writeText(shareableUrl)
      setCopiedLinkId(link.id)
      setTimeout(() => setCopiedLinkId(null), 2000)
    } catch (error) {
      console.error('Failed to copy link:', error)
    }
  }

  const handleDeactivateLink = async (linkId: string) => {
    if (window.confirm('Are you sure you want to deactivate this invitation link?')) {
      try {
        await deactivateInvitationLink(linkId)
        setActionMenuOpen(null)
        onRefresh()
      } catch (error) {
        console.error('Failed to deactivate link:', error)
      }
    }
  }

  const formatDate = (dateString: string) => {
    return new Date(dateString).toLocaleDateString('en-US', {
      year: 'numeric',
      month: 'short',
      day: 'numeric',
    })
  }

  const isLinkExpired = (expiresAt: string) => {
    return new Date(expiresAt) < new Date()
  }

  const isLinkMaxedOut = (link: InvitationLink) => {
    return link.maxUses !== undefined && link.currentUses >= link.maxUses
  }

  return (
    <div className="bg-white rounded-lg shadow">
      {/* Header */}
      <div className="px-6 py-4 border-b border-gray-200">
        <div className="flex items-center justify-between">
          <div>
            <h3 className="text-lg font-medium text-gray-900">
              Invitation Links
            </h3>
            <p className="text-sm text-gray-600 mt-1">
              Create shareable links for team invitations
            </p>
          </div>
          <button
            onClick={() => setShowCreateForm(true)}
            className="flex items-center px-4 py-2 bg-blue-600 text-white text-sm font-medium rounded-md hover:bg-blue-700"
          >
            <Plus className="w-4 h-4 mr-2" />
            Create Link
          </button>
        </div>
      </div>

      {/* Create Link Form */}
      {showCreateForm && (
        <div className="px-6 py-4 border-b border-gray-200 bg-gray-50">
          <form onSubmit={handleCreateLink} className="space-y-4">
            <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">
                  Role
                </label>
                <select
                  value={newLinkRole}
                  onChange={(e) => setNewLinkRole(e.target.value as TeamRole)}
                  className="w-full px-3 py-2 border border-gray-300 rounded-md focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                >
                  <option value={TeamRole.VIEWER}>Viewer</option>
                  <option value={TeamRole.MEMBER}>Member</option>
                  <option value={TeamRole.ADMIN}>Admin</option>
                </select>
              </div>
              
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">
                  Expires In
                </label>
                <select
                  value={newLinkExpiry}
                  onChange={(e) => setNewLinkExpiry(Number(e.target.value))}
                  className="w-full px-3 py-2 border border-gray-300 rounded-md focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                >
                  <option value={1}>1 day</option>
                  <option value={3}>3 days</option>
                  <option value={7}>7 days</option>
                  <option value={14}>14 days</option>
                  <option value={30}>30 days</option>
                </select>
              </div>
              
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">
                  Max Uses (Optional)
                </label>
                <input
                  type="number"
                  min="1"
                  value={newLinkMaxUses || ''}
                  onChange={(e) => setNewLinkMaxUses(e.target.value ? Number(e.target.value) : undefined)}
                  placeholder="Unlimited"
                  className="w-full px-3 py-2 border border-gray-300 rounded-md focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                />
              </div>
            </div>
            
            <div className="flex justify-end space-x-3">
              <button
                type="button"
                onClick={() => setShowCreateForm(false)}
                className="px-4 py-2 text-sm font-medium text-gray-700 bg-white border border-gray-300 rounded-md hover:bg-gray-50"
              >
                Cancel
              </button>
              <button
                type="submit"
                disabled={isLoading}
                className="px-4 py-2 text-sm font-medium text-white bg-blue-600 border border-transparent rounded-md hover:bg-blue-700 disabled:opacity-50"
              >
                {isLoading ? 'Creating...' : 'Create Link'}
              </button>
            </div>
          </form>
        </div>
      )}

      {/* Links List */}
      <div className="divide-y divide-gray-200">
        {invitationLinks.length === 0 ? (
          <div className="px-6 py-12 text-center">
            <Link className="w-12 h-12 text-gray-400 mx-auto mb-4" />
            <h3 className="text-lg font-medium text-gray-900 mb-2">No invitation links</h3>
            <p className="text-gray-600 mb-4">
              Create shareable links to invite people to your team.
            </p>
            <button
              onClick={() => setShowCreateForm(true)}
              className="inline-flex items-center px-4 py-2 bg-blue-600 text-white text-sm font-medium rounded-md hover:bg-blue-700"
            >
              <Plus className="w-4 h-4 mr-2" />
              Create Your First Link
            </button>
          </div>
        ) : (
          invitationLinks.map((link) => {
            const isExpired = isLinkExpired(link.expiresAt)
            const isMaxedOut = isLinkMaxedOut(link)
            const isInactive = !link.isActive || isExpired || isMaxedOut
            
            return (
              <div key={link.id} className="px-6 py-4">
                <div className="flex items-center justify-between">
                  <div className="flex-1">
                    <div className="flex items-center space-x-3 mb-2">
                      <div className={`flex-shrink-0 w-3 h-3 rounded-full ${
                        isInactive ? 'bg-red-400' : 'bg-green-400'
                      }`} />
                      <div>
                        <div className="flex items-center space-x-2">
                          <Shield className="w-4 h-4 text-gray-400" />
                          <span className="text-sm font-medium text-gray-900">
                            {invitationUtils.getRoleDisplayName(link.role)} Access
                          </span>
                        </div>
                        <div className="flex items-center space-x-4 text-xs text-gray-500 mt-1">
                          <div className="flex items-center">
                            <Calendar className="w-3 h-3 mr-1" />
                            <span>
                              {isExpired ? 'Expired' : `Expires ${formatDate(link.expiresAt)}`}
                            </span>
                          </div>
                          <div className="flex items-center">
                            <Users className="w-3 h-3 mr-1" />
                            <span>
                              {link.currentUses} use{link.currentUses !== 1 ? 's' : ''}
                              {link.maxUses && ` / ${link.maxUses} max`}
                            </span>
                          </div>
                          <span>Created {formatDate(link.createdAt)}</span>
                        </div>
                      </div>
                    </div>

                    {/* Link URL */}
                    <div className="bg-gray-50 rounded-md p-3 flex items-center justify-between">
                      <code className="text-sm text-gray-700 flex-1 mr-3 truncate">
                        {invitationUtils.generateShareableUrl(link.invitationToken)}
                      </code>
                      <button
                        onClick={() => handleCopyLink(link)}
                        className="flex items-center px-3 py-1 text-sm font-medium text-gray-700 bg-white border border-gray-300 rounded hover:bg-gray-50"
                      >
                        {copiedLinkId === link.id ? (
                          <>
                            <CheckCircle className="w-4 h-4 mr-1 text-green-500" />
                            Copied!
                          </>
                        ) : (
                          <>
                            <Copy className="w-4 h-4 mr-1" />
                            Copy
                          </>
                        )}
                      </button>
                    </div>

                    {/* Status Indicators */}
                    {isInactive && (
                      <div className="mt-2 flex items-center text-sm text-red-600">
                        <AlertCircle className="w-4 h-4 mr-1" />
                        {!link.isActive && 'Deactivated'}
                        {link.isActive && isExpired && 'Expired'}
                        {link.isActive && !isExpired && isMaxedOut && 'Maximum uses reached'}
                      </div>
                    )}
                  </div>

                  {/* Action Menu */}
                  <div className="relative ml-4">
                    <button
                      onClick={() => setActionMenuOpen(
                        actionMenuOpen === link.id ? null : link.id
                      )}
                      className="p-1 text-gray-400 hover:text-gray-600"
                    >
                      <MoreVertical className="w-4 h-4" />
                    </button>

                    {actionMenuOpen === link.id && (
                      <div className="absolute right-0 mt-2 w-48 bg-white rounded-md shadow-lg z-10 border border-gray-200">
                        <div className="py-1">
                          <button
                            onClick={() => handleCopyLink(link)}
                            className="block w-full text-left px-4 py-2 text-sm text-gray-700 hover:bg-gray-100"
                          >
                            Copy Link
                          </button>
                          {link.isActive && !isExpired && !isMaxedOut && (
                            <button
                              onClick={() => handleDeactivateLink(link.id)}
                              className="block w-full text-left px-4 py-2 text-sm text-red-700 hover:bg-red-50"
                            >
                              Deactivate Link
                            </button>
                          )}
                        </div>
                      </div>
                    )}
                  </div>
                </div>
              </div>
            )
          })
        )}
      </div>
    </div>
  )
}
