import React, { useState, useEffect } from 'react'
import { useParams, useNavigate } from 'react-router-dom'
import { 
  Users, 
  Mail, 
  Shield, 
  CheckCircle, 
  XCircle, 
  AlertCircle,
  Eye,
  EyeOff,
  Loader2
} from 'lucide-react'
import { Invitation, AcceptInvitationRequest } from '@/types/invitation'
import { useInvitationStore } from '@/stores/invitationStore'
import { useAuthStore } from '@/stores/authStore'
import { invitationApi, invitationUtils } from '@/lib/invitationApi'

export const InvitationAcceptancePage: React.FC = () => {
  const { token } = useParams<{ token: string }>()
  const navigate = useNavigate()
  
  const [invitation, setInvitation] = useState<Invitation | null>(null)
  const [isLoading, setIsLoading] = useState(true)
  const [isSubmitting, setIsSubmitting] = useState(false)
  const [error, setError] = useState<string | null>(null)
  const [showPassword, setShowPassword] = useState(false)
  
  // Form state for new users
  const [firstName, setFirstName] = useState('')
  const [lastName, setLastName] = useState('')
  const [password, setPassword] = useState('')
  const [confirmPassword, setConfirmPassword] = useState('')
  
  const { acceptInvitation, rejectInvitation } = useInvitationStore()
  const { user, isAuthenticated } = useAuthStore()

  useEffect(() => {
    if (token) {
      loadInvitation()
    }
  }, [token])

  const loadInvitation = async () => {
    if (!token) return
    
    setIsLoading(true)
    setError(null)
    
    try {
      const invitationData = await invitationApi.getInvitationByToken(token)
      setInvitation(invitationData)
      
      // Check if invitation is expired
      if (invitationUtils.isInvitationExpired(invitationData.expiresAt)) {
        setError('This invitation has expired.')
      }
      
      // Check if invitation is not pending
      if (invitationData.status !== 'PENDING') {
        setError(`This invitation has already been ${invitationData.status.toLowerCase()}.`)
      }
    } catch (error: any) {
      setError(error.response?.data?.message || 'Failed to load invitation details.')
    } finally {
      setIsLoading(false)
    }
  }

  const handleAccept = async () => {
    if (!token || !invitation) return
    
    // Validation for new users
    if (!isAuthenticated) {
      if (!firstName.trim() || !lastName.trim()) {
        setError('First name and last name are required.')
        return
      }
      
      if (!password || password.length < 8) {
        setError('Password must be at least 8 characters long.')
        return
      }
      
      if (password !== confirmPassword) {
        setError('Passwords do not match.')
        return
      }
    }
    
    setIsSubmitting(true)
    setError(null)
    
    try {
      const request: AcceptInvitationRequest = {
        invitationToken: token,
        ...(isAuthenticated ? {} : {
          firstName: firstName.trim(),
          lastName: lastName.trim(),
          password,
        }),
      }
      
      const response = await acceptInvitation(request)
      
      if (response.success) {
        // Redirect to team dashboard or login page
        if (isAuthenticated) {
          navigate(`/teams/${invitation.teamId}`)
        } else {
          navigate('/login', { 
            state: { 
              message: 'Account created successfully! Please log in to continue.',
              email: invitation.inviteeEmail 
            }
          })
        }
      }
    } catch (error: any) {
      setError(error.response?.data?.message || 'Failed to accept invitation.')
    } finally {
      setIsSubmitting(false)
    }
  }

  const handleReject = async () => {
    if (!token) return
    
    if (!window.confirm('Are you sure you want to reject this invitation?')) {
      return
    }
    
    setIsSubmitting(true)
    setError(null)
    
    try {
      await rejectInvitation({ invitationToken: token })
      navigate('/', { 
        state: { 
          message: 'Invitation rejected successfully.' 
        }
      })
    } catch (error: any) {
      setError(error.response?.data?.message || 'Failed to reject invitation.')
    } finally {
      setIsSubmitting(false)
    }
  }

  if (isLoading) {
    return (
      <div className="min-h-screen bg-gray-50 flex items-center justify-center">
        <div className="text-center">
          <Loader2 className="w-8 h-8 text-blue-600 animate-spin mx-auto mb-4" />
          <p className="text-gray-600">Loading invitation details...</p>
        </div>
      </div>
    )
  }

  if (error && !invitation) {
    return (
      <div className="min-h-screen bg-gray-50 flex items-center justify-center">
        <div className="max-w-md w-full bg-white rounded-lg shadow-md p-6 text-center">
          <XCircle className="w-16 h-16 text-red-500 mx-auto mb-4" />
          <h2 className="text-xl font-semibold text-gray-900 mb-2">Invalid Invitation</h2>
          <p className="text-gray-600 mb-6">{error}</p>
          <button
            onClick={() => navigate('/')}
            className="w-full px-4 py-2 bg-blue-600 text-white rounded-md hover:bg-blue-700"
          >
            Go to Home
          </button>
        </div>
      </div>
    )
  }

  if (!invitation) {
    return null
  }

  return (
    <div className="min-h-screen bg-gray-50 flex items-center justify-center py-12 px-4 sm:px-6 lg:px-8">
      <div className="max-w-md w-full space-y-8">
        <div className="bg-white rounded-lg shadow-md p-6">
          {/* Header */}
          <div className="text-center mb-6">
            <div className="mx-auto flex items-center justify-center h-12 w-12 rounded-full bg-blue-100 mb-4">
              <Users className="h-6 w-6 text-blue-600" />
            </div>
            <h2 className="text-2xl font-bold text-gray-900">Team Invitation</h2>
            <p className="text-gray-600 mt-2">You've been invited to join a team</p>
          </div>

          {/* Invitation Details */}
          <div className="bg-gray-50 rounded-lg p-4 mb-6">
            <div className="space-y-3">
              <div className="flex items-center">
                <Users className="w-4 h-4 text-gray-400 mr-2" />
                <span className="text-sm text-gray-600">Team:</span>
                <span className="text-sm font-medium text-gray-900 ml-2">
                  {invitation.teamName}
                </span>
              </div>
              
              <div className="flex items-center">
                <Mail className="w-4 h-4 text-gray-400 mr-2" />
                <span className="text-sm text-gray-600">Invited by:</span>
                <span className="text-sm font-medium text-gray-900 ml-2">
                  {invitation.inviterName}
                </span>
              </div>
              
              <div className="flex items-center">
                <Shield className="w-4 h-4 text-gray-400 mr-2" />
                <span className="text-sm text-gray-600">Role:</span>
                <span className="text-sm font-medium text-gray-900 ml-2">
                  {invitationUtils.getRoleDisplayName(invitation.role)}
                </span>
              </div>
              
              <div className="flex items-center">
                <AlertCircle className="w-4 h-4 text-gray-400 mr-2" />
                <span className="text-sm text-gray-600">Expires:</span>
                <span className="text-sm font-medium text-gray-900 ml-2">
                  {invitationUtils.formatExpirationTime(invitation.expiresAt)}
                </span>
              </div>
            </div>

            {invitation.message && (
              <div className="mt-4 p-3 bg-blue-50 rounded-md">
                <p className="text-sm text-blue-800 italic">"{invitation.message}"</p>
              </div>
            )}
          </div>

          {/* Form for new users */}
          {!isAuthenticated && (
            <div className="space-y-4 mb-6">
              <h3 className="text-lg font-medium text-gray-900">Create Your Account</h3>
              
              <div className="grid grid-cols-2 gap-4">
                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-1">
                    First Name
                  </label>
                  <input
                    type="text"
                    value={firstName}
                    onChange={(e) => setFirstName(e.target.value)}
                    className="w-full px-3 py-2 border border-gray-300 rounded-md focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                    disabled={isSubmitting}
                  />
                </div>
                
                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-1">
                    Last Name
                  </label>
                  <input
                    type="text"
                    value={lastName}
                    onChange={(e) => setLastName(e.target.value)}
                    className="w-full px-3 py-2 border border-gray-300 rounded-md focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                    disabled={isSubmitting}
                  />
                </div>
              </div>
              
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">
                  Email
                </label>
                <input
                  type="email"
                  value={invitation.inviteeEmail}
                  disabled
                  className="w-full px-3 py-2 border border-gray-300 rounded-md bg-gray-50 text-gray-500"
                />
              </div>
              
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">
                  Password
                </label>
                <div className="relative">
                  <input
                    type={showPassword ? 'text' : 'password'}
                    value={password}
                    onChange={(e) => setPassword(e.target.value)}
                    className="w-full px-3 py-2 pr-10 border border-gray-300 rounded-md focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                    disabled={isSubmitting}
                  />
                  <button
                    type="button"
                    onClick={() => setShowPassword(!showPassword)}
                    className="absolute inset-y-0 right-0 pr-3 flex items-center"
                  >
                    {showPassword ? (
                      <EyeOff className="h-4 w-4 text-gray-400" />
                    ) : (
                      <Eye className="h-4 w-4 text-gray-400" />
                    )}
                  </button>
                </div>
              </div>
              
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">
                  Confirm Password
                </label>
                <input
                  type="password"
                  value={confirmPassword}
                  onChange={(e) => setConfirmPassword(e.target.value)}
                  className="w-full px-3 py-2 border border-gray-300 rounded-md focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                  disabled={isSubmitting}
                />
              </div>
            </div>
          )}

          {/* Current user info */}
          {isAuthenticated && user && (
            <div className="bg-green-50 rounded-lg p-4 mb-6">
              <div className="flex items-center">
                <CheckCircle className="w-5 h-5 text-green-500 mr-2" />
                <div>
                  <p className="text-sm font-medium text-green-800">
                    Logged in as {user.firstName} {user.lastName}
                  </p>
                  <p className="text-sm text-green-600">{user.email}</p>
                </div>
              </div>
            </div>
          )}

          {/* Error Message */}
          {error && (
            <div className="bg-red-50 border border-red-200 rounded-md p-4 mb-6">
              <div className="flex">
                <AlertCircle className="w-5 h-5 text-red-400 mr-2 flex-shrink-0" />
                <div className="text-sm text-red-700">{error}</div>
              </div>
            </div>
          )}

          {/* Actions */}
          <div className="flex space-x-3">
            <button
              onClick={handleAccept}
              disabled={isSubmitting}
              className="flex-1 flex items-center justify-center px-4 py-2 bg-blue-600 text-white text-sm font-medium rounded-md hover:bg-blue-700 disabled:opacity-50 disabled:cursor-not-allowed"
            >
              {isSubmitting ? (
                <Loader2 className="w-4 h-4 animate-spin mr-2" />
              ) : (
                <CheckCircle className="w-4 h-4 mr-2" />
              )}
              Accept Invitation
            </button>
            
            <button
              onClick={handleReject}
              disabled={isSubmitting}
              className="flex-1 flex items-center justify-center px-4 py-2 bg-white text-gray-700 text-sm font-medium border border-gray-300 rounded-md hover:bg-gray-50 disabled:opacity-50 disabled:cursor-not-allowed"
            >
              <XCircle className="w-4 h-4 mr-2" />
              Reject
            </button>
          </div>
        </div>
      </div>
    </div>
  )
}
