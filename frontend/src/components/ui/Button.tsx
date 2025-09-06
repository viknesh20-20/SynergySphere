import React from 'react'
import { motion } from 'framer-motion'
import { Loader2 } from 'lucide-react'
import { cn } from '../../lib/utils'

export interface ButtonProps extends React.ButtonHTMLAttributes<HTMLButtonElement> {
  variant?: 'primary' | 'secondary' | 'outline' | 'ghost' | 'destructive' | 'success'
  size?: 'xs' | 'sm' | 'md' | 'lg' | 'xl'
  loading?: boolean
  leftIcon?: React.ReactNode
  rightIcon?: React.ReactNode
  fullWidth?: boolean
  rounded?: boolean
  animate?: boolean
}

const buttonVariants = {
  primary: 'bg-primary-500 text-white hover:bg-primary-600 focus:ring-primary-200 dark:focus:ring-primary-800',
  secondary: 'bg-secondary-100 text-secondary-900 hover:bg-secondary-200 focus:ring-secondary-200 dark:bg-secondary-800 dark:text-secondary-100 dark:hover:bg-secondary-700',
  outline: 'border border-gray-300 bg-white text-gray-700 hover:bg-gray-50 focus:ring-gray-200 dark:border-gray-600 dark:bg-gray-800 dark:text-gray-300 dark:hover:bg-gray-700',
  ghost: 'text-gray-700 hover:bg-gray-100 focus:ring-gray-200 dark:text-gray-300 dark:hover:bg-gray-800',
  destructive: 'bg-error-500 text-white hover:bg-error-600 focus:ring-error-200 dark:focus:ring-error-800',
  success: 'bg-success-500 text-white hover:bg-success-600 focus:ring-success-200 dark:focus:ring-success-800',
}

const buttonSizes = {
  xs: 'px-2 py-1 text-xs',
  sm: 'px-3 py-1.5 text-sm',
  md: 'px-4 py-2 text-sm',
  lg: 'px-6 py-3 text-base',
  xl: 'px-8 py-4 text-lg',
}

export const Button = React.forwardRef<HTMLButtonElement, ButtonProps>(
  ({
    className,
    variant = 'primary',
    size = 'md',
    loading = false,
    leftIcon,
    rightIcon,
    fullWidth = false,
    rounded = false,
    animate = true,
    children,
    disabled,
    ...props
  }, ref) => {
    const isDisabled = disabled || loading

    const buttonContent = (
      <>
        {loading && (
          <Loader2 className="mr-2 h-4 w-4 animate-spin" />
        )}
        {!loading && leftIcon && (
          <span className="mr-2 flex items-center">
            {leftIcon}
          </span>
        )}
        {children}
        {!loading && rightIcon && (
          <span className="ml-2 flex items-center">
            {rightIcon}
          </span>
        )}
      </>
    )

    const buttonClasses = cn(
      // Base styles
      'inline-flex items-center justify-center font-medium transition-all duration-200 focus:outline-none focus:ring-2 focus:ring-offset-2 disabled:opacity-50 disabled:cursor-not-allowed',
      
      // Variant styles
      buttonVariants[variant],
      
      // Size styles
      buttonSizes[size],
      
      // Shape styles
      rounded ? 'rounded-full' : 'rounded-md',
      
      // Width styles
      fullWidth && 'w-full',
      
      // Custom className
      className
    )

    if (animate) {
      return (
        <motion.button
          ref={ref}
          className={buttonClasses}
          disabled={isDisabled}
          whileHover={!isDisabled ? { scale: 1.02 } : undefined}
          whileTap={!isDisabled ? { scale: 0.98 } : undefined}
          transition={{ duration: 0.1 }}
          {...props}
        >
          {buttonContent}
        </motion.button>
      )
    }

    return (
      <button
        ref={ref}
        className={buttonClasses}
        disabled={isDisabled}
        {...props}
      >
        {buttonContent}
      </button>
    )
  }
)

Button.displayName = 'Button'

// Icon button variant
export interface IconButtonProps extends Omit<ButtonProps, 'leftIcon' | 'rightIcon' | 'children'> {
  icon: React.ReactNode
  'aria-label': string
}

export const IconButton = React.forwardRef<HTMLButtonElement, IconButtonProps>(
  ({ icon, size = 'md', rounded = true, ...props }, ref) => {
    const iconSizes = {
      xs: 'h-3 w-3',
      sm: 'h-4 w-4',
      md: 'h-5 w-5',
      lg: 'h-6 w-6',
      xl: 'h-7 w-7',
    }

    return (
      <Button
        ref={ref}
        size={size}
        rounded={rounded}
        {...props}
      >
        <span className={cn('flex items-center justify-center', iconSizes[size])}>
          {icon}
        </span>
      </Button>
    )
  }
)

IconButton.displayName = 'IconButton'

// Button group component
export interface ButtonGroupProps {
  children: React.ReactNode
  className?: string
  orientation?: 'horizontal' | 'vertical'
  size?: ButtonProps['size']
  variant?: ButtonProps['variant']
}

export const ButtonGroup: React.FC<ButtonGroupProps> = ({
  children,
  className,
  orientation = 'horizontal',
  size,
  variant,
}) => {
  const groupClasses = cn(
    'inline-flex',
    orientation === 'horizontal' ? 'flex-row' : 'flex-col',
    className
  )

  return (
    <div className={groupClasses} role="group">
      {React.Children.map(children, (child, index) => {
        if (React.isValidElement(child) && child.type === Button) {
          const isFirst = index === 0
          const isLast = index === React.Children.count(children) - 1
          
          let roundedClasses = ''
          if (orientation === 'horizontal') {
            if (isFirst) roundedClasses = 'rounded-r-none'
            else if (isLast) roundedClasses = 'rounded-l-none'
            else roundedClasses = 'rounded-none'
          } else {
            if (isFirst) roundedClasses = 'rounded-b-none'
            else if (isLast) roundedClasses = 'rounded-t-none'
            else roundedClasses = 'rounded-none'
          }

          return React.cloneElement(child, {
            size: size || child.props.size,
            variant: variant || child.props.variant,
            className: cn(
              child.props.className,
              roundedClasses,
              !isFirst && orientation === 'horizontal' && '-ml-px',
              !isFirst && orientation === 'vertical' && '-mt-px'
            ),
          })
        }
        return child
      })}
    </div>
  )
}

// Loading button component
export interface LoadingButtonProps extends ButtonProps {
  loadingText?: string
}

export const LoadingButton: React.FC<LoadingButtonProps> = ({
  loading,
  loadingText,
  children,
  ...props
}) => {
  return (
    <Button loading={loading} {...props}>
      {loading && loadingText ? loadingText : children}
    </Button>
  )
}

// Async button component that handles promise-based actions
export interface AsyncButtonProps extends Omit<ButtonProps, 'onClick' | 'loading'> {
  onClick: () => Promise<void> | void
  loadingText?: string
  successText?: string
  errorText?: string
  showFeedback?: boolean
}

export const AsyncButton: React.FC<AsyncButtonProps> = ({
  onClick,
  loadingText,
  successText,
  errorText,
  showFeedback = false,
  children,
  ...props
}) => {
  const [state, setState] = React.useState<'idle' | 'loading' | 'success' | 'error'>('idle')

  const handleClick = async () => {
    try {
      setState('loading')
      await onClick()
      
      if (showFeedback) {
        setState('success')
        setTimeout(() => setState('idle'), 2000)
      } else {
        setState('idle')
      }
    } catch (error) {
      if (showFeedback) {
        setState('error')
        setTimeout(() => setState('idle'), 2000)
      } else {
        setState('idle')
      }
    }
  }

  const getButtonText = () => {
    switch (state) {
      case 'loading':
        return loadingText || children
      case 'success':
        return successText || children
      case 'error':
        return errorText || children
      default:
        return children
    }
  }

  const getVariant = (): ButtonProps['variant'] => {
    if (state === 'success') return 'success'
    if (state === 'error') return 'destructive'
    return props.variant
  }

  return (
    <Button
      {...props}
      variant={getVariant()}
      loading={state === 'loading'}
      onClick={handleClick}
      disabled={props.disabled || state === 'loading'}
    >
      {getButtonText()}
    </Button>
  )
}
