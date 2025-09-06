import React, { useState } from 'react'
import { X, Mail, Plus, Trash2, AlertCircle, CheckCircle } from 'lucide-react'
import { TeamRole, SendInvitationRequest } from '@/types/invitation'
import { useInvitationStore } from '@/stores/invitationStore'
import { invitationUtils } from '@/lib/invitationApi'

interface InvitationModalProps {
  isOpen: boolean
  onClose: () => void
  teamId: string
  teamName: string
  onInvitationsSent?: (count: number) => void
}

export const InvitationModal: React.FC<InvitationModalProps> = ({
  isOpen,
  onClose,
  teamId,
  teamName,
  onInvitationsSent,
}) => {
  const [emails, setEmails] = useState<string[]>([''])
  const [role, setRole] = useState<TeamRole>(TeamRole.MEMBER)
  const [message, setMessage] = useState('')
  const [expiresInDays, setExpiresInDays] = useState(7)
  const [validationErrors, setValidationErrors] = useState<string[]>([])
  const [isSubmitting, setIsSubmitting] = useState(false)
  const [successMessage, setSuccessMessage] = useState('')

  const { sendInvitations, error, clearError } = useInvitationStore()

  const addEmailField = () => {
    setEmails([...emails, ''])
  }

  const removeEmailField = (index: number) => {
    if (emails.length > 1) {
      const newEmails = emails.filter((_, i) => i !== index)
      setEmails(newEmails)
    }
  }

  const updateEmail = (index: number, value: string) => {
    const newEmails = [...emails]
    newEmails[index] = value
    setEmails(newEmails)
    
    // Clear validation errors when user starts typing
    if (validationErrors.length > 0) {
      setValidationErrors([])
    }
  }

  const validateForm = (): boolean => {
    const errors: string[] = []
    const nonEmptyEmails = emails.filter(email => email.trim() !== '')
    
    if (nonEmptyEmails.length === 0) {
      errors.push('At least one email address is required')
    }
    
    const { valid, invalid } = invitationUtils.validateInvitationEmails(nonEmptyEmails)
    
    if (invalid.length > 0) {
      errors.push(`Invalid email addresses: ${invalid.join(', ')}`)
    }
    
    if (valid.length === 0) {
      errors.push('No valid email addresses provided')
    }
    
    setValidationErrors(errors)
    return errors.length === 0
  }

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault()
    
    if (!validateForm()) {
      return
    }
    
    setIsSubmitting(true)
    clearError()
    setSuccessMessage('')
    
    try {
      const nonEmptyEmails = emails.filter(email => email.trim() !== '')
      const { valid } = invitationUtils.validateInvitationEmails(nonEmptyEmails)
      
      const request: SendInvitationRequest = {
        emails: valid,
        teamId,
        role,
        message: message.trim() || undefined,
        expiresInDays,
      }
      
      const response = await sendInvitations(request)
      
      if (response.invitations.length > 0) {
        setSuccessMessage(
          `Successfully sent ${response.invitations.length} invitation${
            response.invitations.length > 1 ? 's' : ''
          }`
        )
        
        if (response.failedEmails.length > 0) {
          setValidationErrors([
            `Failed to send invitations to: ${response.failedEmails.join(', ')}`
          ])
        }
        
        onInvitationsSent?.(response.invitations.length)
        
        // Reset form after successful submission
        setTimeout(() => {
          setEmails([''])
          setMessage('')
          setSuccessMessage('')
          setValidationErrors([])
          onClose()
        }, 2000)
      }
    } catch (error) {
      console.error('Failed to send invitations:', error)
    } finally {
      setIsSubmitting(false)
    }
  }

  const handleClose = () => {
    if (!isSubmitting) {
      setEmails([''])
      setMessage('')
      setValidationErrors([])
      setSuccessMessage('')
      clearError()
      onClose()
    }
  }

  if (!isOpen) return null

  return (
    <div className="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50">
      <div className="bg-white rounded-lg shadow-xl w-full max-w-2xl mx-4 max-h-[90vh] overflow-y-auto">
        <div className="flex items-center justify-between p-6 border-b">
          <div>
            <h2 className="text-xl font-semibold text-gray-900">
              Invite Members to {teamName}
            </h2>
            <p className="text-sm text-gray-600 mt-1">
              Send invitations to join your team
            </p>
          </div>
          <button
            onClick={handleClose}
            disabled={isSubmitting}
            className="text-gray-400 hover:text-gray-600 disabled:opacity-50"
          >
            <X className="w-6 h-6" />
          </button>
        </div>

        <form onSubmit={handleSubmit} className="p-6 space-y-6">
          {/* Email Addresses */}
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-2">
              Email Addresses
            </label>
            <div className="space-y-2">
              {emails.map((email, index) => (
                <div key={index} className="flex items-center space-x-2">
                  <div className="flex-1 relative">
                    <Mail className="absolute left-3 top-1/2 transform -translate-y-1/2 text-gray-400 w-4 h-4" />
                    <input
                      type="email"
                      value={email}
                      onChange={(e) => updateEmail(index, e.target.value)}
                      placeholder="Enter email address"
                      className="w-full pl-10 pr-4 py-2 border border-gray-300 rounded-md focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                      disabled={isSubmitting}
                    />
                  </div>
                  {emails.length > 1 && (
                    <button
                      type="button"
                      onClick={() => removeEmailField(index)}
                      disabled={isSubmitting}
                      className="p-2 text-gray-400 hover:text-red-600 disabled:opacity-50"
                    >
                      <Trash2 className="w-4 h-4" />
                    </button>
                  )}
                </div>
              ))}
            </div>
            <button
              type="button"
              onClick={addEmailField}
              disabled={isSubmitting}
              className="mt-2 flex items-center text-sm text-blue-600 hover:text-blue-700 disabled:opacity-50"
            >
              <Plus className="w-4 h-4 mr-1" />
              Add another email
            </button>
          </div>

          {/* Role Selection */}
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-2">
              Role
            </label>
            <select
              value={role}
              onChange={(e) => setRole(e.target.value as TeamRole)}
              disabled={isSubmitting}
              className="w-full px-3 py-2 border border-gray-300 rounded-md focus:ring-2 focus:ring-blue-500 focus:border-transparent disabled:opacity-50"
            >
              <option value={TeamRole.VIEWER}>Viewer - Can view team content</option>
              <option value={TeamRole.MEMBER}>Member - Can create and edit content</option>
              <option value={TeamRole.ADMIN}>Admin - Full team management access</option>
            </select>
          </div>

          {/* Personal Message */}
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-2">
              Personal Message (Optional)
            </label>
            <textarea
              value={message}
              onChange={(e) => setMessage(e.target.value)}
              placeholder="Add a personal message to your invitation..."
              rows={3}
              disabled={isSubmitting}
              className="w-full px-3 py-2 border border-gray-300 rounded-md focus:ring-2 focus:ring-blue-500 focus:border-transparent disabled:opacity-50"
            />
          </div>

          {/* Expiration */}
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-2">
              Invitation Expires In
            </label>
            <select
              value={expiresInDays}
              onChange={(e) => setExpiresInDays(Number(e.target.value))}
              disabled={isSubmitting}
              className="w-full px-3 py-2 border border-gray-300 rounded-md focus:ring-2 focus:ring-blue-500 focus:border-transparent disabled:opacity-50"
            >
              <option value={1}>1 day</option>
              <option value={3}>3 days</option>
              <option value={7}>7 days</option>
              <option value={14}>14 days</option>
              <option value={30}>30 days</option>
            </select>
          </div>

          {/* Error Messages */}
          {(validationErrors.length > 0 || error) && (
            <div className="bg-red-50 border border-red-200 rounded-md p-4">
              <div className="flex">
                <AlertCircle className="w-5 h-5 text-red-400 mr-2 flex-shrink-0 mt-0.5" />
                <div className="text-sm text-red-700">
                  {validationErrors.map((err, index) => (
                    <div key={index}>{err}</div>
                  ))}
                  {error && <div>{error}</div>}
                </div>
              </div>
            </div>
          )}

          {/* Success Message */}
          {successMessage && (
            <div className="bg-green-50 border border-green-200 rounded-md p-4">
              <div className="flex">
                <CheckCircle className="w-5 h-5 text-green-400 mr-2 flex-shrink-0" />
                <div className="text-sm text-green-700">{successMessage}</div>
              </div>
            </div>
          )}

          {/* Actions */}
          <div className="flex justify-end space-x-3 pt-4 border-t">
            <button
              type="button"
              onClick={handleClose}
              disabled={isSubmitting}
              className="px-4 py-2 text-sm font-medium text-gray-700 bg-white border border-gray-300 rounded-md hover:bg-gray-50 disabled:opacity-50"
            >
              Cancel
            </button>
            <button
              type="submit"
              disabled={isSubmitting}
              className="px-4 py-2 text-sm font-medium text-white bg-blue-600 border border-transparent rounded-md hover:bg-blue-700 disabled:opacity-50 disabled:cursor-not-allowed"
            >
              {isSubmitting ? 'Sending...' : 'Send Invitations'}
            </button>
          </div>
        </form>
      </div>
    </div>
  )
}
