import React from 'react'
import { Link, useLocation } from 'react-router-dom'
import { motion } from 'framer-motion'
import {
  Home,
  Users,
  FolderOpen,
  MessageSquare,
  Files,
  Settings,
  Bell,
  Search,
  Plus,
  ChevronLeft,
  ChevronRight,
  Hash,
  Lock,
  Volume2,
  VolumeX,
} from 'lucide-react'
import { cn } from '../../lib/utils'
import { ROUTES } from '../../config/constants'
import { Button, IconButton } from '../ui/Button'
import { useAuthStore } from '../../stores/authStore'

export interface SidebarProps {
  collapsed?: boolean
  onToggle?: () => void
  className?: string
}

interface NavItem {
  id: string
  label: string
  icon: React.ReactNode
  href: string
  badge?: string | number
  children?: NavItem[]
}

interface TeamChannel {
  id: string
  name: string
  type: 'public' | 'private'
  unreadCount?: number
  isMuted?: boolean
}

export const Sidebar: React.FC<SidebarProps> = ({
  collapsed = false,
  onToggle,
  className,
}) => {
  const location = useLocation()
  const { user } = useAuthStore()

  // Mock data - replace with real data from stores
  const navItems: NavItem[] = [
    {
      id: 'dashboard',
      label: 'Dashboard',
      icon: <Home className="h-5 w-5" />,
      href: ROUTES.DASHBOARD,
    },
    {
      id: 'teams',
      label: 'Teams',
      icon: <Users className="h-5 w-5" />,
      href: ROUTES.TEAMS,
      badge: '3',
    },
    {
      id: 'projects',
      label: 'Projects',
      icon: <FolderOpen className="h-5 w-5" />,
      href: ROUTES.PROJECTS,
      badge: '12',
    },
    {
      id: 'channels',
      label: 'Channels',
      icon: <MessageSquare className="h-5 w-5" />,
      href: ROUTES.CHANNELS,
      badge: '5',
    },
    {
      id: 'files',
      label: 'Files',
      icon: <Files className="h-5 w-5" />,
      href: ROUTES.FILES,
    },
  ]

  const channels: TeamChannel[] = [
    { id: '1', name: 'general', type: 'public', unreadCount: 3 },
    { id: '2', name: 'development', type: 'public', unreadCount: 1 },
    { id: '3', name: 'design', type: 'private' },
    { id: '4', name: 'marketing', type: 'public', isMuted: true },
    { id: '5', name: 'random', type: 'public' },
  ]

  const isActive = (href: string) => {
    return location.pathname === href || location.pathname.startsWith(href + '/')
  }

  const sidebarVariants = {
    expanded: {
      width: 280,
      transition: { duration: 0.3, ease: 'easeInOut' }
    },
    collapsed: {
      width: 64,
      transition: { duration: 0.3, ease: 'easeInOut' }
    }
  }

  return (
    <motion.aside
      variants={sidebarVariants}
      animate={collapsed ? 'collapsed' : 'expanded'}
      className={cn(
        'flex h-full flex-col bg-gray-900 text-white',
        'border-r border-gray-800',
        className
      )}
    >
      {/* Header */}
      <div className="flex h-16 items-center justify-between px-4 border-b border-gray-800">
        {!collapsed && (
          <motion.div
            initial={{ opacity: 0 }}
            animate={{ opacity: 1 }}
            exit={{ opacity: 0 }}
            className="flex items-center space-x-2"
          >
            <div className="h-8 w-8 rounded bg-primary-500 flex items-center justify-center">
              <span className="text-sm font-bold">S</span>
            </div>
            <span className="text-lg font-semibold">SynergySphere</span>
          </motion.div>
        )}
        
        {collapsed && (
          <div className="h-8 w-8 rounded bg-primary-500 flex items-center justify-center mx-auto">
            <span className="text-sm font-bold">S</span>
          </div>
        )}

        {!collapsed && (
          <IconButton
            icon={<ChevronLeft className="h-4 w-4" />}
            variant="ghost"
            size="sm"
            onClick={onToggle}
            aria-label="Collapse sidebar"
            className="text-gray-400 hover:text-white"
          />
        )}
      </div>

      {/* User Info */}
      {!collapsed && user && (
        <div className="px-4 py-3 border-b border-gray-800">
          <div className="flex items-center space-x-3">
            <div className="h-8 w-8 rounded-full bg-primary-500 flex items-center justify-center">
              <span className="text-sm font-medium">
                {user.firstName.charAt(0)}{user.lastName.charAt(0)}
              </span>
            </div>
            <div className="flex-1 min-w-0">
              <p className="text-sm font-medium text-white truncate">
                {user.firstName} {user.lastName}
              </p>
              <p className="text-xs text-gray-400 truncate">
                {user.email}
              </p>
            </div>
          </div>
        </div>
      )}

      {/* Navigation */}
      <nav className="flex-1 px-2 py-4 space-y-1 overflow-y-auto scrollbar-thin">
        {/* Main Navigation */}
        <div className="space-y-1">
          {navItems.map((item) => (
            <Link
              key={item.id}
              to={item.href}
              className={cn(
                'group flex items-center px-2 py-2 text-sm font-medium rounded-md transition-colors',
                isActive(item.href)
                  ? 'bg-primary-600 text-white'
                  : 'text-gray-300 hover:bg-gray-800 hover:text-white'
              )}
            >
              <span className="flex-shrink-0">
                {item.icon}
              </span>
              
              {!collapsed && (
                <>
                  <span className="ml-3 flex-1">{item.label}</span>
                  {item.badge && (
                    <span className="ml-auto inline-flex items-center justify-center px-2 py-1 text-xs font-bold leading-none text-white bg-red-600 rounded-full">
                      {item.badge}
                    </span>
                  )}
                </>
              )}
            </Link>
          ))}
        </div>

        {/* Channels Section */}
        {!collapsed && (
          <div className="mt-8">
            <div className="flex items-center justify-between px-2 mb-2">
              <h3 className="text-xs font-semibold text-gray-400 uppercase tracking-wider">
                Channels
              </h3>
              <IconButton
                icon={<Plus className="h-3 w-3" />}
                variant="ghost"
                size="xs"
                className="text-gray-400 hover:text-white"
                aria-label="Add channel"
              />
            </div>
            
            <div className="space-y-1">
              {channels.map((channel) => (
                <Link
                  key={channel.id}
                  to={`${ROUTES.CHANNELS}/${channel.id}`}
                  className={cn(
                    'group flex items-center px-2 py-1.5 text-sm rounded-md transition-colors',
                    isActive(`${ROUTES.CHANNELS}/${channel.id}`)
                      ? 'bg-primary-600 text-white'
                      : 'text-gray-300 hover:bg-gray-800 hover:text-white'
                  )}
                >
                  <span className="flex-shrink-0 mr-2">
                    {channel.type === 'private' ? (
                      <Lock className="h-4 w-4" />
                    ) : (
                      <Hash className="h-4 w-4" />
                    )}
                  </span>
                  
                  <span className="flex-1 truncate">{channel.name}</span>
                  
                  <div className="flex items-center space-x-1">
                    {channel.isMuted && (
                      <VolumeX className="h-3 w-3 text-gray-500" />
                    )}
                    {channel.unreadCount && channel.unreadCount > 0 && (
                      <span className="inline-flex items-center justify-center px-1.5 py-0.5 text-xs font-bold leading-none text-white bg-red-600 rounded-full">
                        {channel.unreadCount}
                      </span>
                    )}
                  </div>
                </Link>
              ))}
            </div>
          </div>
        )}
      </nav>

      {/* Bottom Actions */}
      <div className="border-t border-gray-800 p-2">
        {collapsed ? (
          <div className="space-y-2">
            <IconButton
              icon={<Search className="h-4 w-4" />}
              variant="ghost"
              size="sm"
              className="w-full text-gray-400 hover:text-white"
              aria-label="Search"
            />
            <IconButton
              icon={<Bell className="h-4 w-4" />}
              variant="ghost"
              size="sm"
              className="w-full text-gray-400 hover:text-white"
              aria-label="Notifications"
            />
            <IconButton
              icon={<Settings className="h-4 w-4" />}
              variant="ghost"
              size="sm"
              className="w-full text-gray-400 hover:text-white"
              aria-label="Settings"
            />
            <IconButton
              icon={<ChevronRight className="h-4 w-4" />}
              variant="ghost"
              size="sm"
              onClick={onToggle}
              className="w-full text-gray-400 hover:text-white"
              aria-label="Expand sidebar"
            />
          </div>
        ) : (
          <div className="space-y-1">
            <Link
              to={ROUTES.NOTIFICATIONS}
              className={cn(
                'group flex items-center px-2 py-2 text-sm font-medium rounded-md transition-colors',
                isActive(ROUTES.NOTIFICATIONS)
                  ? 'bg-primary-600 text-white'
                  : 'text-gray-300 hover:bg-gray-800 hover:text-white'
              )}
            >
              <Bell className="h-4 w-4 mr-3" />
              <span>Notifications</span>
            </Link>
            
            <Link
              to={ROUTES.SETTINGS}
              className={cn(
                'group flex items-center px-2 py-2 text-sm font-medium rounded-md transition-colors',
                isActive(ROUTES.SETTINGS)
                  ? 'bg-primary-600 text-white'
                  : 'text-gray-300 hover:bg-gray-800 hover:text-white'
              )}
            >
              <Settings className="h-4 w-4 mr-3" />
              <span>Settings</span>
            </Link>
          </div>
        )}
      </div>
    </motion.aside>
  )
}
