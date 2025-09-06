import { useEffect, useRef } from 'react'

/**
 * Custom hook that handles clicks outside of a referenced element
 */
export function useClickOutside<T extends HTMLElement = HTMLElement>(
  handler: () => void
) {
  const ref = useRef<T>(null)

  useEffect(() => {
    const handleClickOutside = (event: MouseEvent) => {
      if (ref.current && !ref.current.contains(event.target as Node)) {
        handler()
      }
    }

    document.addEventListener('mousedown', handleClickOutside)
    return () => {
      document.removeEventListener('mousedown', handleClickOutside)
    }
  }, [handler])

  return ref
}

/**
 * Custom hook that handles escape key press
 */
export function useEscapeKey(handler: () => void) {
  useEffect(() => {
    const handleEscapeKey = (event: KeyboardEvent) => {
      if (event.key === 'Escape') {
        handler()
      }
    }

    document.addEventListener('keydown', handleEscapeKey)
    return () => {
      document.removeEventListener('keydown', handleEscapeKey)
    }
  }, [handler])
}

/**
 * Custom hook that combines click outside and escape key handling
 */
export function useModal<T extends HTMLElement = HTMLElement>(
  handler: () => void
) {
  const ref = useClickOutside<T>(handler)
  useEscapeKey(handler)
  
  return ref
}
