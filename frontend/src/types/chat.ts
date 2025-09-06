import { BaseEntity, FileInfo } from './common'
import { PublicUser } from './user'
import { TeamSummary } from './team'

export interface Channel extends BaseEntity {
  name: string
  description?: string
  topic?: string
  
  // Organization
  teamId: string
  team: TeamSummary
  createdBy: string
  creator: PublicUser
  
  // Type and privacy
  type: 'public' | 'private' | 'direct'
  isArchived: boolean
  archivedAt?: string
  archivedBy?: string
  
  // Statistics
  memberCount: number
  messageCount: number
  unreadCount?: number // For current user
  
  // Settings
  allowThreads: boolean
  allowReactions: boolean
  allowFileUploads: boolean
  isReadOnly: boolean
  
  // Metadata
  lastMessageAt?: string
  lastMessage?: Pick<Message, 'id' | 'content' | 'senderId' | 'createdAt'>
  
  // Notifications
  isMuted: boolean
  mutedUntil?: string
  notificationLevel: 'all' | 'mentions' | 'none'
}

export interface ChannelMember {
  id: string
  channelId: string
  userId: string
  user: PublicUser
  role: 'admin' | 'member'
  joinedAt: string
  addedBy?: string
  
  // Status
  isActive: boolean
  lastReadAt?: string
  
  // Notifications
  isMuted: boolean
  mutedUntil?: string
  notificationLevel: 'all' | 'mentions' | 'none'
}

export interface Message extends BaseEntity {
  content: string
  
  // Organization
  channelId: string
  channel: Pick<Channel, 'id' | 'name' | 'type'>
  senderId: string
  sender: PublicUser
  
  // Message type
  type: 'text' | 'file' | 'image' | 'system' | 'call' | 'poll'
  
  // Threading
  parentMessageId?: string
  parentMessage?: Pick<Message, 'id' | 'content' | 'senderId'>
  threadCount: number
  isThreadRoot: boolean
  
  // Content
  attachments: MessageAttachment[]
  mentions: MessageMention[]
  reactions: MessageReaction[]
  
  // Status
  isEdited: boolean
  editedAt?: string
  isDeleted: boolean
  deletedAt?: string
  deletedBy?: string
  
  // Metadata
  readBy: MessageRead[]
  deliveredTo: string[] // User IDs
  
  // Special content
  poll?: MessagePoll
  callInfo?: MessageCall
}

export interface MessageAttachment extends FileInfo {
  messageId: string
  caption?: string
  isInline: boolean
}

export interface MessageMention {
  id: string
  messageId: string
  userId: string
  user: PublicUser
  type: 'user' | 'channel' | 'everyone' | 'here'
  startIndex: number
  endIndex: number
}

export interface MessageReaction {
  id: string
  messageId: string
  userId: string
  user: PublicUser
  emoji: string
  createdAt: string
}

export interface MessageRead {
  id: string
  messageId: string
  userId: string
  user: PublicUser
  readAt: string
}

export interface MessagePoll {
  id: string
  question: string
  options: MessagePollOption[]
  allowMultiple: boolean
  isAnonymous: boolean
  expiresAt?: string
  createdBy: string
  totalVotes: number
}

export interface MessagePollOption {
  id: string
  text: string
  votes: MessagePollVote[]
  voteCount: number
}

export interface MessagePollVote {
  id: string
  optionId: string
  userId: string
  user: PublicUser
  createdAt: string
}

export interface MessageCall {
  id: string
  type: 'audio' | 'video' | 'screen_share'
  status: 'started' | 'ended' | 'missed'
  duration?: number // in seconds
  participants: string[] // User IDs
  startedAt: string
  endedAt?: string
}

// Direct message conversation
export interface DirectConversation extends BaseEntity {
  participants: PublicUser[]
  lastMessageAt?: string
  lastMessage?: Pick<Message, 'id' | 'content' | 'senderId' | 'createdAt'>
  unreadCount: number
  isMuted: boolean
  mutedUntil?: string
  isArchived: boolean
  archivedAt?: string
}

// Typing indicators
export interface TypingIndicator {
  channelId: string
  userId: string
  user: PublicUser
  startedAt: string
}

// Message drafts
export interface MessageDraft {
  id: string
  channelId: string
  content: string
  attachments: File[]
  parentMessageId?: string
  updatedAt: string
}

// Channel creation and updates
export interface CreateChannelRequest {
  name: string
  description?: string
  topic?: string
  teamId: string
  type: 'public' | 'private'
  memberIds?: string[]
  allowThreads?: boolean
  allowReactions?: boolean
  allowFileUploads?: boolean
}

export interface UpdateChannelRequest {
  name?: string
  description?: string
  topic?: string
  allowThreads?: boolean
  allowReactions?: boolean
  allowFileUploads?: boolean
  isReadOnly?: boolean
}

// Message operations
export interface SendMessageRequest {
  content: string
  channelId: string
  parentMessageId?: string
  attachments?: File[]
  mentions?: string[] // User IDs
  poll?: CreatePollRequest
}

export interface CreatePollRequest {
  question: string
  options: string[]
  allowMultiple?: boolean
  isAnonymous?: boolean
  expiresIn?: number // hours
}

export interface UpdateMessageRequest {
  content: string
  attachments?: File[]
}

export interface ReactToMessageRequest {
  messageId: string
  emoji: string
}

// Search and filtering
export interface MessageSearchFilters {
  query?: string
  channelId?: string
  senderId?: string
  messageType?: Message['type']
  hasAttachments?: boolean
  hasMentions?: boolean
  hasReactions?: boolean
  isThread?: boolean
  dateAfter?: string
  dateBefore?: string
}

export interface ChannelSearchFilters {
  query?: string
  teamId?: string
  type?: Channel['type']
  isArchived?: boolean
  createdBy?: string
  memberUserId?: string
  hasUnread?: boolean
}

// Channel member management
export interface AddChannelMemberRequest {
  userIds: string[]
  role?: 'admin' | 'member'
}

export interface UpdateChannelMemberRequest {
  role?: 'admin' | 'member'
  notificationLevel?: 'all' | 'mentions' | 'none'
}

// Notification settings
export interface ChannelNotificationSettings {
  channelId: string
  isMuted: boolean
  mutedUntil?: string
  notificationLevel: 'all' | 'mentions' | 'none'
  emailNotifications: boolean
  pushNotifications: boolean
  desktopNotifications: boolean
}

// Chat analytics
export interface ChatAnalytics {
  overview: {
    totalMessages: number
    totalChannels: number
    activeUsers: number
    messagesPerDay: number
  }
  
  activity: {
    messagesByHour: { hour: number; count: number }[]
    messagesByDay: { date: string; count: number }[]
    activeUsersByDay: { date: string; count: number }[]
  }
  
  engagement: {
    topChannels: { channelId: string; channelName: string; messageCount: number }[]
    topUsers: { userId: string; userName: string; messageCount: number }[]
    reactionStats: { emoji: string; count: number }[]
  }
}

// Real-time events
export interface ChatEvent {
  type: 'message_sent' | 'message_updated' | 'message_deleted' | 'reaction_added' | 'reaction_removed' | 'typing_start' | 'typing_stop' | 'user_joined' | 'user_left'
  channelId: string
  userId: string
  data: any
  timestamp: string
}

// Voice/Video call types
export interface CallSession {
  id: string
  channelId: string
  type: 'audio' | 'video'
  status: 'waiting' | 'active' | 'ended'
  participants: CallParticipant[]
  startedBy: string
  startedAt: string
  endedAt?: string
  duration?: number
  recordingUrl?: string
}

export interface CallParticipant {
  userId: string
  user: PublicUser
  joinedAt: string
  leftAt?: string
  isMuted: boolean
  isVideoEnabled: boolean
  isScreenSharing: boolean
  connectionQuality: 'excellent' | 'good' | 'fair' | 'poor'
}

// Utility types
export type ChannelSummary = Pick<Channel, 'id' | 'name' | 'type' | 'memberCount' | 'unreadCount'>
export type MessageSummary = Pick<Message, 'id' | 'content' | 'senderId' | 'createdAt' | 'type'>

// Message formatting
export interface MessageFormat {
  bold: boolean
  italic: boolean
  strikethrough: boolean
  code: boolean
  codeBlock: boolean
  quote: boolean
  link?: string
}

// Message search result
export interface MessageSearchResult {
  messages: Message[]
  total: number
  hasMore: boolean
  channels: ChannelSummary[]
}
