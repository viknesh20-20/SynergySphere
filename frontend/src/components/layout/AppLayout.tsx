import React from 'react'
import { motion, AnimatePresence } from 'framer-motion'
import { useMediaQuery } from '../../hooks/useMediaQuery'
import { useLocalStorage } from '../../hooks/useLocalStorage'
import { STORAGE_KEYS, UI_CONFIG } from '../../config/constants'
import { cn } from '../../lib/utils'
import { Sidebar } from './Sidebar'
import { Header } from './Header'
import { MobileSidebar } from './MobileSidebar'

export interface AppLayoutProps {
  children: React.ReactNode
  className?: string
}

export const AppLayout: React.FC<AppLayoutProps> = ({ children, className }) => {
  const isMobile = useMediaQuery('(max-width: 768px)')
  const [sidebarCollapsed, setSidebarCollapsed] = useLocalStorage(
    STORAGE_KEYS.SIDEBAR_STATE,
    false
  )
  const [mobileSidebarOpen, setMobileSidebarOpen] = React.useState(false)

  // Close mobile sidebar when switching to desktop
  React.useEffect(() => {
    if (!isMobile) {
      setMobileSidebarOpen(false)
    }
  }, [isMobile])

  const toggleSidebar = () => {
    if (isMobile) {
      setMobileSidebarOpen(!mobileSidebarOpen)
    } else {
      setSidebarCollapsed(!sidebarCollapsed)
    }
  }

  const closeMobileSidebar = () => {
    setMobileSidebarOpen(false)
  }

  const sidebarWidth = sidebarCollapsed 
    ? UI_CONFIG.SIDEBAR_COLLAPSED_WIDTH 
    : UI_CONFIG.SIDEBAR_WIDTH

  return (
    <div className="flex h-screen bg-gray-50 dark:bg-gray-900">
      {/* Desktop Sidebar */}
      {!isMobile && (
        <motion.div
          initial={false}
          animate={{
            width: sidebarWidth,
          }}
          transition={{
            duration: 0.3,
            ease: 'easeInOut',
          }}
          className="relative z-30 flex-shrink-0"
        >
          <Sidebar
            collapsed={sidebarCollapsed}
            onToggle={toggleSidebar}
          />
        </motion.div>
      )}

      {/* Mobile Sidebar Overlay */}
      <AnimatePresence>
        {isMobile && mobileSidebarOpen && (
          <>
            {/* Backdrop */}
            <motion.div
              initial={{ opacity: 0 }}
              animate={{ opacity: 1 }}
              exit={{ opacity: 0 }}
              transition={{ duration: 0.2 }}
              className="fixed inset-0 z-40 bg-black bg-opacity-50"
              onClick={closeMobileSidebar}
            />
            
            {/* Mobile Sidebar */}
            <motion.div
              initial={{ x: -UI_CONFIG.SIDEBAR_WIDTH }}
              animate={{ x: 0 }}
              exit={{ x: -UI_CONFIG.SIDEBAR_WIDTH }}
              transition={{
                duration: 0.3,
                ease: 'easeInOut',
              }}
              className="fixed inset-y-0 left-0 z-50 w-sidebar"
            >
              <MobileSidebar onClose={closeMobileSidebar} />
            </motion.div>
          </>
        )}
      </AnimatePresence>

      {/* Main Content Area */}
      <div className="flex flex-1 flex-col overflow-hidden">
        {/* Header */}
        <Header
          onMenuClick={toggleSidebar}
          showMenuButton={isMobile}
        />

        {/* Page Content */}
        <main
          className={cn(
            'flex-1 overflow-auto bg-white dark:bg-gray-900',
            'focus:outline-none',
            className
          )}
        >
          <motion.div
            initial={{ opacity: 0, y: 20 }}
            animate={{ opacity: 1, y: 0 }}
            transition={{ duration: 0.3 }}
            className="h-full"
          >
            {children}
          </motion.div>
        </main>
      </div>
    </div>
  )
}

// Page container component for consistent spacing
export interface PageContainerProps {
  children: React.ReactNode
  className?: string
  maxWidth?: 'sm' | 'md' | 'lg' | 'xl' | '2xl' | 'full'
  padding?: 'none' | 'sm' | 'md' | 'lg'
}

export const PageContainer: React.FC<PageContainerProps> = ({
  children,
  className,
  maxWidth = 'full',
  padding = 'md',
}) => {
  const maxWidthClasses = {
    sm: 'max-w-sm',
    md: 'max-w-md',
    lg: 'max-w-lg',
    xl: 'max-w-xl',
    '2xl': 'max-w-2xl',
    full: 'max-w-full',
  }

  const paddingClasses = {
    none: '',
    sm: 'p-4',
    md: 'p-6',
    lg: 'p-8',
  }

  return (
    <div
      className={cn(
        'mx-auto w-full',
        maxWidthClasses[maxWidth],
        paddingClasses[padding],
        className
      )}
    >
      {children}
    </div>
  )
}

// Content section component
export interface ContentSectionProps {
  children: React.ReactNode
  className?: string
  title?: string
  description?: string
  action?: React.ReactNode
  noPadding?: boolean
}

export const ContentSection: React.FC<ContentSectionProps> = ({
  children,
  className,
  title,
  description,
  action,
  noPadding = false,
}) => {
  return (
    <section className={cn('bg-white dark:bg-gray-800 rounded-lg shadow-sm', className)}>
      {(title || description || action) && (
        <div className="border-b border-gray-200 dark:border-gray-700 px-6 py-4">
          <div className="flex items-center justify-between">
            <div>
              {title && (
                <h2 className="text-lg font-semibold text-gray-900 dark:text-white">
                  {title}
                </h2>
              )}
              {description && (
                <p className="mt-1 text-sm text-gray-500 dark:text-gray-400">
                  {description}
                </p>
              )}
            </div>
            {action && (
              <div className="flex-shrink-0">
                {action}
              </div>
            )}
          </div>
        </div>
      )}
      
      <div className={noPadding ? '' : 'p-6'}>
        {children}
      </div>
    </section>
  )
}

// Split layout component (like Slack)
export interface SplitLayoutProps {
  sidebar: React.ReactNode
  main: React.ReactNode
  sidebarWidth?: number
  className?: string
  resizable?: boolean
}

export const SplitLayout: React.FC<SplitLayoutProps> = ({
  sidebar,
  main,
  sidebarWidth = 300,
  className,
  resizable = false,
}) => {
  const [width, setWidth] = React.useState(sidebarWidth)
  const [isResizing, setIsResizing] = React.useState(false)

  const handleMouseDown = (e: React.MouseEvent) => {
    if (!resizable) return
    
    setIsResizing(true)
    e.preventDefault()
  }

  React.useEffect(() => {
    if (!resizable || !isResizing) return

    const handleMouseMove = (e: MouseEvent) => {
      const newWidth = e.clientX
      if (newWidth >= 200 && newWidth <= 500) {
        setWidth(newWidth)
      }
    }

    const handleMouseUp = () => {
      setIsResizing(false)
    }

    document.addEventListener('mousemove', handleMouseMove)
    document.addEventListener('mouseup', handleMouseUp)

    return () => {
      document.removeEventListener('mousemove', handleMouseMove)
      document.removeEventListener('mouseup', handleMouseUp)
    }
  }, [isResizing, resizable])

  return (
    <div className={cn('flex h-full', className)}>
      {/* Sidebar */}
      <div
        className="flex-shrink-0 bg-gray-50 dark:bg-gray-800 border-r border-gray-200 dark:border-gray-700"
        style={{ width }}
      >
        {sidebar}
      </div>

      {/* Resizer */}
      {resizable && (
        <div
          className={cn(
            'w-1 bg-gray-200 dark:bg-gray-700 cursor-col-resize hover:bg-primary-500 transition-colors',
            isResizing && 'bg-primary-500'
          )}
          onMouseDown={handleMouseDown}
        />
      )}

      {/* Main Content */}
      <div className="flex-1 overflow-hidden">
        {main}
      </div>
    </div>
  )
}

// Stack layout component for mobile-first responsive design
export interface StackLayoutProps {
  children: React.ReactNode
  className?: string
  spacing?: 'none' | 'sm' | 'md' | 'lg' | 'xl'
  direction?: 'vertical' | 'horizontal'
  align?: 'start' | 'center' | 'end' | 'stretch'
  justify?: 'start' | 'center' | 'end' | 'between' | 'around' | 'evenly'
}

export const StackLayout: React.FC<StackLayoutProps> = ({
  children,
  className,
  spacing = 'md',
  direction = 'vertical',
  align = 'stretch',
  justify = 'start',
}) => {
  const spacingClasses = {
    none: '',
    sm: direction === 'vertical' ? 'space-y-2' : 'space-x-2',
    md: direction === 'vertical' ? 'space-y-4' : 'space-x-4',
    lg: direction === 'vertical' ? 'space-y-6' : 'space-x-6',
    xl: direction === 'vertical' ? 'space-y-8' : 'space-x-8',
  }

  const alignClasses = {
    start: 'items-start',
    center: 'items-center',
    end: 'items-end',
    stretch: 'items-stretch',
  }

  const justifyClasses = {
    start: 'justify-start',
    center: 'justify-center',
    end: 'justify-end',
    between: 'justify-between',
    around: 'justify-around',
    evenly: 'justify-evenly',
  }

  return (
    <div
      className={cn(
        'flex',
        direction === 'vertical' ? 'flex-col' : 'flex-row',
        spacingClasses[spacing],
        alignClasses[align],
        justifyClasses[justify],
        className
      )}
    >
      {children}
    </div>
  )
}
