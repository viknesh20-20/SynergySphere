import React, { useState, useEffect } from 'react'
import { useParams } from 'react-router-dom'
import { 
  Users, 
  Mail, 
  Settings, 
  UserPlus, 
  Link as LinkIcon,
  ArrowLeft,
  Shield,
  MoreVertical
} from 'lucide-react'
import { InvitationModal } from '@/components/InvitationModal'
import { InvitationList } from '@/components/InvitationList'
import { InvitationLinkManager } from '@/components/InvitationLinkManager'
import { useInvitationStore } from '@/stores/invitationStore'

export const TeamManagementPage: React.FC = () => {
  const { teamId } = useParams<{ teamId: string }>()
  const [activeTab, setActiveTab] = useState<'members' | 'invitations' | 'links'>('members')
  const [showInvitationModal, setShowInvitationModal] = useState(false)
  
  const {
    invitations,
    invitationLinks,
    fetchTeamInvitations,
    fetchInvitationLinks,
    isLoading,
  } = useInvitationStore()

  // Mock team data - replace with actual API call
  const team = {
    id: teamId,
    name: 'Development Team',
    description: 'Frontend and backend developers working on core products',
    memberCount: 8,
    isOwner: true,
    members: [
      {
        id: '1',
        name: 'John Doe',
        email: 'john@example.com',
        role: 'ADMIN',
        avatar: null,
        joinedAt: '2024-01-15',
        isActive: true,
      },
      {
        id: '2',
        name: 'Jane Smith',
        email: 'jane@example.com',
        role: 'MEMBER',
        avatar: null,
        joinedAt: '2024-02-01',
        isActive: true,
      },
      {
        id: '3',
        name: 'Bob Johnson',
        email: 'bob@example.com',
        role: 'VIEWER',
        avatar: null,
        joinedAt: '2024-02-15',
        isActive: true,
      },
    ],
  }

  useEffect(() => {
    if (teamId) {
      if (activeTab === 'invitations') {
        fetchTeamInvitations(teamId)
      } else if (activeTab === 'links') {
        fetchInvitationLinks(teamId)
      }
    }
  }, [teamId, activeTab, fetchTeamInvitations, fetchInvitationLinks])

  const handleInvitationsSent = (count: number) => {
    // Refresh invitations list
    if (teamId) {
      fetchTeamInvitations(teamId)
    }
  }

  const handleRefreshInvitations = () => {
    if (teamId) {
      fetchTeamInvitations(teamId)
    }
  }

  const handleRefreshLinks = () => {
    if (teamId) {
      fetchInvitationLinks(teamId)
    }
  }

  const getRoleColor = (role: string) => {
    switch (role) {
      case 'ADMIN':
        return 'bg-red-100 text-red-800'
      case 'MEMBER':
        return 'bg-blue-100 text-blue-800'
      case 'VIEWER':
        return 'bg-gray-100 text-gray-800'
      default:
        return 'bg-gray-100 text-gray-800'
    }
  }

  const getRoleDisplayName = (role: string) => {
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
  }

  if (!team) {
    return (
      <div className="flex items-center justify-center h-64">
        <div className="text-center">
          <p className="text-gray-600">Team not found</p>
        </div>
      </div>
    )
  }

  return (
    <div className="space-y-6">
      {/* Header */}
      <div className="bg-white rounded-lg shadow p-6">
        <div className="flex items-center justify-between">
          <div className="flex items-center space-x-4">
            <button
              onClick={() => window.history.back()}
              className="p-2 text-gray-400 hover:text-gray-600 rounded-md"
            >
              <ArrowLeft className="w-5 h-5" />
            </button>
            <div>
              <h1 className="text-2xl font-bold text-gray-900">{team.name}</h1>
              <p className="text-gray-600">{team.description}</p>
            </div>
          </div>
          
          <div className="flex items-center space-x-3">
            <button
              onClick={() => setShowInvitationModal(true)}
              className="flex items-center px-4 py-2 bg-blue-600 text-white text-sm font-medium rounded-md hover:bg-blue-700"
            >
              <UserPlus className="w-4 h-4 mr-2" />
              Invite Members
            </button>
            <button className="p-2 text-gray-400 hover:text-gray-600 rounded-md">
              <Settings className="w-5 h-5" />
            </button>
          </div>
        </div>

        {/* Stats */}
        <div className="mt-6 grid grid-cols-1 md:grid-cols-4 gap-4">
          <div className="bg-gray-50 rounded-lg p-4">
            <div className="flex items-center">
              <Users className="w-5 h-5 text-gray-400 mr-2" />
              <span className="text-sm text-gray-600">Members</span>
            </div>
            <p className="text-2xl font-semibold text-gray-900 mt-1">{team.memberCount}</p>
          </div>
          <div className="bg-gray-50 rounded-lg p-4">
            <div className="flex items-center">
              <Mail className="w-5 h-5 text-gray-400 mr-2" />
              <span className="text-sm text-gray-600">Pending Invitations</span>
            </div>
            <p className="text-2xl font-semibold text-gray-900 mt-1">
              {invitations.filter(inv => inv.status === 'PENDING').length}
            </p>
          </div>
          <div className="bg-gray-50 rounded-lg p-4">
            <div className="flex items-center">
              <LinkIcon className="w-5 h-5 text-gray-400 mr-2" />
              <span className="text-sm text-gray-600">Active Links</span>
            </div>
            <p className="text-2xl font-semibold text-gray-900 mt-1">
              {invitationLinks.filter(link => link.isActive).length}
            </p>
          </div>
          <div className="bg-gray-50 rounded-lg p-4">
            <div className="flex items-center">
              <Shield className="w-5 h-5 text-gray-400 mr-2" />
              <span className="text-sm text-gray-600">Your Role</span>
            </div>
            <p className="text-lg font-semibold text-gray-900 mt-1">
              {team.isOwner ? 'Owner' : 'Member'}
            </p>
          </div>
        </div>
      </div>

      {/* Tabs */}
      <div className="bg-white rounded-lg shadow">
        <div className="border-b border-gray-200">
          <nav className="-mb-px flex space-x-8 px-6">
            <button
              onClick={() => setActiveTab('members')}
              className={`py-4 px-1 border-b-2 font-medium text-sm ${
                activeTab === 'members'
                  ? 'border-blue-500 text-blue-600'
                  : 'border-transparent text-gray-500 hover:text-gray-700 hover:border-gray-300'
              }`}
            >
              Members ({team.memberCount})
            </button>
            <button
              onClick={() => setActiveTab('invitations')}
              className={`py-4 px-1 border-b-2 font-medium text-sm ${
                activeTab === 'invitations'
                  ? 'border-blue-500 text-blue-600'
                  : 'border-transparent text-gray-500 hover:text-gray-700 hover:border-gray-300'
              }`}
            >
              Invitations ({invitations.length})
            </button>
            <button
              onClick={() => setActiveTab('links')}
              className={`py-4 px-1 border-b-2 font-medium text-sm ${
                activeTab === 'links'
                  ? 'border-blue-500 text-blue-600'
                  : 'border-transparent text-gray-500 hover:text-gray-700 hover:border-gray-300'
              }`}
            >
              Invitation Links ({invitationLinks.length})
            </button>
          </nav>
        </div>

        {/* Tab Content */}
        <div className="p-6">
          {activeTab === 'members' && (
            <div className="space-y-4">
              {team.members.map((member) => (
                <div key={member.id} className="flex items-center justify-between p-4 border border-gray-200 rounded-lg">
                  <div className="flex items-center space-x-4">
                    <div className="w-10 h-10 bg-gray-300 rounded-full flex items-center justify-center">
                      <span className="text-sm font-medium text-gray-700">
                        {member.name.split(' ').map(n => n[0]).join('')}
                      </span>
                    </div>
                    <div>
                      <p className="text-sm font-medium text-gray-900">{member.name}</p>
                      <p className="text-sm text-gray-600">{member.email}</p>
                    </div>
                  </div>
                  
                  <div className="flex items-center space-x-3">
                    <span className={`inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium ${getRoleColor(member.role)}`}>
                      {getRoleDisplayName(member.role)}
                    </span>
                    <span className="text-sm text-gray-500">
                      Joined {new Date(member.joinedAt).toLocaleDateString()}
                    </span>
                    <button className="p-1 text-gray-400 hover:text-gray-600">
                      <MoreVertical className="w-4 h-4" />
                    </button>
                  </div>
                </div>
              ))}
            </div>
          )}

          {activeTab === 'invitations' && (
            <InvitationList
              teamId={team.id!}
              invitations={invitations}
              onRefresh={handleRefreshInvitations}
            />
          )}

          {activeTab === 'links' && (
            <InvitationLinkManager
              teamId={team.id!}
              teamName={team.name}
              invitationLinks={invitationLinks}
              onRefresh={handleRefreshLinks}
            />
          )}
        </div>
      </div>

      {/* Invitation Modal */}
      <InvitationModal
        isOpen={showInvitationModal}
        onClose={() => setShowInvitationModal(false)}
        teamId={team.id!}
        teamName={team.name}
        onInvitationsSent={handleInvitationsSent}
      />
    </div>
  )
}
