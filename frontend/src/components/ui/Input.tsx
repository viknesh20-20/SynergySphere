import React from 'react'
import { Eye, EyeOff, Search, X } from 'lucide-react'
import { cn } from '../../lib/utils'

export interface InputProps extends React.InputHTMLAttributes<HTMLInputElement> {
  label?: string
  error?: string
  helperText?: string
  leftIcon?: React.ReactNode
  rightIcon?: React.ReactNode
  clearable?: boolean
  onClear?: () => void
  containerClassName?: string
  labelClassName?: string
  errorClassName?: string
  helperClassName?: string
}

export const Input = React.forwardRef<HTMLInputElement, InputProps>(
  ({
    className,
    containerClassName,
    labelClassName,
    errorClassName,
    helperClassName,
    type = 'text',
    label,
    error,
    helperText,
    leftIcon,
    rightIcon,
    clearable = false,
    onClear,
    disabled,
    value,
    ...props
  }, ref) => {
    const [showPassword, setShowPassword] = React.useState(false)
    const isPassword = type === 'password'
    const inputType = isPassword && showPassword ? 'text' : type
    const hasError = !!error
    const hasValue = value !== undefined && value !== ''

    const inputClasses = cn(
      // Base styles
      'flex h-10 w-full rounded-md border bg-white px-3 py-2 text-sm transition-colors',
      'placeholder:text-gray-400 focus:outline-none focus:ring-2 focus:ring-offset-2',
      'disabled:cursor-not-allowed disabled:opacity-50',
      
      // Icon padding
      leftIcon && 'pl-10',
      (rightIcon || clearable || isPassword) && 'pr-10',
      
      // State styles
      hasError
        ? 'border-error-300 focus:border-error-500 focus:ring-error-200'
        : 'border-gray-300 focus:border-primary-500 focus:ring-primary-200',
      
      // Dark mode
      'dark:bg-gray-800 dark:border-gray-600 dark:text-white dark:placeholder:text-gray-400',
      hasError
        ? 'dark:border-error-600 dark:focus:border-error-500 dark:focus:ring-error-800'
        : 'dark:focus:border-primary-500 dark:focus:ring-primary-800',
      
      className
    )

    const containerClasses = cn('relative w-full', containerClassName)

    const labelClasses = cn(
      'block text-sm font-medium text-gray-700 dark:text-gray-300 mb-1',
      hasError && 'text-error-700 dark:text-error-400',
      labelClassName
    )

    const errorClasses = cn(
      'mt-1 text-sm text-error-600 dark:text-error-400',
      errorClassName
    )

    const helperClasses = cn(
      'mt-1 text-sm text-gray-500 dark:text-gray-400',
      helperClassName
    )

    const handleClear = () => {
      if (onClear) {
        onClear()
      }
    }

    const togglePasswordVisibility = () => {
      setShowPassword(!showPassword)
    }

    return (
      <div className={containerClasses}>
        {label && (
          <label className={labelClasses} htmlFor={props.id}>
            {label}
          </label>
        )}
        
        <div className="relative">
          {leftIcon && (
            <div className="absolute left-3 top-1/2 -translate-y-1/2 text-gray-400">
              {leftIcon}
            </div>
          )}
          
          <input
            ref={ref}
            type={inputType}
            className={inputClasses}
            disabled={disabled}
            value={value}
            {...props}
          />
          
          <div className="absolute right-3 top-1/2 -translate-y-1/2 flex items-center space-x-1">
            {clearable && hasValue && !disabled && (
              <button
                type="button"
                onClick={handleClear}
                className="text-gray-400 hover:text-gray-600 dark:hover:text-gray-300 transition-colors"
                tabIndex={-1}
              >
                <X className="h-4 w-4" />
              </button>
            )}
            
            {isPassword && (
              <button
                type="button"
                onClick={togglePasswordVisibility}
                className="text-gray-400 hover:text-gray-600 dark:hover:text-gray-300 transition-colors"
                tabIndex={-1}
              >
                {showPassword ? (
                  <EyeOff className="h-4 w-4" />
                ) : (
                  <Eye className="h-4 w-4" />
                )}
              </button>
            )}
            
            {rightIcon && !clearable && !isPassword && (
              <div className="text-gray-400">
                {rightIcon}
              </div>
            )}
          </div>
        </div>
        
        {error && (
          <p className={errorClasses}>
            {error}
          </p>
        )}
        
        {helperText && !error && (
          <p className={helperClasses}>
            {helperText}
          </p>
        )}
      </div>
    )
  }
)

Input.displayName = 'Input'

// Search input component
export interface SearchInputProps extends Omit<InputProps, 'leftIcon' | 'type'> {
  onSearch?: (value: string) => void
  searchDelay?: number
}

export const SearchInput = React.forwardRef<HTMLInputElement, SearchInputProps>(
  ({ onSearch, searchDelay = 300, placeholder = 'Search...', ...props }, ref) => {
    const [searchValue, setSearchValue] = React.useState('')
    const timeoutRef = React.useRef<NodeJS.Timeout>()

    React.useEffect(() => {
      if (onSearch) {
        if (timeoutRef.current) {
          clearTimeout(timeoutRef.current)
        }
        
        timeoutRef.current = setTimeout(() => {
          onSearch(searchValue)
        }, searchDelay)
      }
      
      return () => {
        if (timeoutRef.current) {
          clearTimeout(timeoutRef.current)
        }
      }
    }, [searchValue, onSearch, searchDelay])

    const handleChange = (e: React.ChangeEvent<HTMLInputElement>) => {
      setSearchValue(e.target.value)
      props.onChange?.(e)
    }

    const handleClear = () => {
      setSearchValue('')
      onSearch?.('')
      props.onClear?.()
    }

    return (
      <Input
        ref={ref}
        type="search"
        placeholder={placeholder}
        leftIcon={<Search className="h-4 w-4" />}
        clearable
        value={searchValue}
        onChange={handleChange}
        onClear={handleClear}
        {...props}
      />
    )
  }
)

SearchInput.displayName = 'SearchInput'

// Textarea component
export interface TextareaProps extends React.TextareaHTMLAttributes<HTMLTextAreaElement> {
  label?: string
  error?: string
  helperText?: string
  resize?: 'none' | 'vertical' | 'horizontal' | 'both'
  containerClassName?: string
  labelClassName?: string
  errorClassName?: string
  helperClassName?: string
}

export const Textarea = React.forwardRef<HTMLTextAreaElement, TextareaProps>(
  ({
    className,
    containerClassName,
    labelClassName,
    errorClassName,
    helperClassName,
    label,
    error,
    helperText,
    resize = 'vertical',
    disabled,
    ...props
  }, ref) => {
    const hasError = !!error

    const textareaClasses = cn(
      // Base styles
      'flex min-h-[80px] w-full rounded-md border bg-white px-3 py-2 text-sm transition-colors',
      'placeholder:text-gray-400 focus:outline-none focus:ring-2 focus:ring-offset-2',
      'disabled:cursor-not-allowed disabled:opacity-50',
      
      // Resize styles
      resize === 'none' && 'resize-none',
      resize === 'vertical' && 'resize-y',
      resize === 'horizontal' && 'resize-x',
      resize === 'both' && 'resize',
      
      // State styles
      hasError
        ? 'border-error-300 focus:border-error-500 focus:ring-error-200'
        : 'border-gray-300 focus:border-primary-500 focus:ring-primary-200',
      
      // Dark mode
      'dark:bg-gray-800 dark:border-gray-600 dark:text-white dark:placeholder:text-gray-400',
      hasError
        ? 'dark:border-error-600 dark:focus:border-error-500 dark:focus:ring-error-800'
        : 'dark:focus:border-primary-500 dark:focus:ring-primary-800',
      
      className
    )

    const containerClasses = cn('w-full', containerClassName)

    const labelClasses = cn(
      'block text-sm font-medium text-gray-700 dark:text-gray-300 mb-1',
      hasError && 'text-error-700 dark:text-error-400',
      labelClassName
    )

    const errorClasses = cn(
      'mt-1 text-sm text-error-600 dark:text-error-400',
      errorClassName
    )

    const helperClasses = cn(
      'mt-1 text-sm text-gray-500 dark:text-gray-400',
      helperClassName
    )

    return (
      <div className={containerClasses}>
        {label && (
          <label className={labelClasses} htmlFor={props.id}>
            {label}
          </label>
        )}
        
        <textarea
          ref={ref}
          className={textareaClasses}
          disabled={disabled}
          {...props}
        />
        
        {error && (
          <p className={errorClasses}>
            {error}
          </p>
        )}
        
        {helperText && !error && (
          <p className={helperClasses}>
            {helperText}
          </p>
        )}
      </div>
    )
  }
)

Textarea.displayName = 'Textarea'
