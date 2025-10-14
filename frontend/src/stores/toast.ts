import { defineStore } from 'pinia'
import { ref } from 'vue'
import type { ToastMessage } from '@/types'

export const useToastStore = defineStore('toast', () => {
  // State
  const toasts = ref<ToastMessage[]>([])

  // Actions
  const addToast = (toast: Omit<ToastMessage, 'id'>) => {
    const id = generateId()
    const duration = toast.duration || getDefaultDuration(toast.type)

    const newToast: ToastMessage = {
      ...toast,
      id
    }

    toasts.value.push(newToast)

    // Auto remove toast after duration (unless persistent)
    if (!toast.persistent && duration > 0) {
      setTimeout(() => {
        removeToast(id)
      }, duration)
    }

    return id
  }

  const removeToast = (id: string) => {
    const index = toasts.value.findIndex(toast => toast.id === id)
    if (index > -1) {
      toasts.value.splice(index, 1)
    }
  }

  const clearAllToasts = () => {
    toasts.value = []
  }

  const success = (title: string, message?: string, options?: Partial<ToastMessage>) => {
    return addToast({
      type: 'success',
      title,
      message,
      ...options
    })
  }

  const error = (title: string, message?: string, options?: Partial<ToastMessage>) => {
    return addToast({
      type: 'error',
      title,
      message,
      persistent: true, // Errors are persistent by default
      ...options
    })
  }

  const warning = (title: string, message?: string, options?: Partial<ToastMessage>) => {
    return addToast({
      type: 'warning',
      title,
      message,
      ...options
    })
  }

  const info = (title: string, message?: string, options?: Partial<ToastMessage>) => {
    return addToast({
      type: 'info',
      title,
      message,
      ...options
    })
  }

  // Helper functions
  const generateId = (): string => {
    return Date.now().toString(36) + Math.random().toString(36).substr(2, 9)
  }

  const getDefaultDuration = (type: ToastMessage['type']): number => {
    switch (type) {
      case 'success':
        return 3000
      case 'info':
        return 4000
      case 'warning':
        return 5000
      case 'error':
        return 0 // Persistent by default
      default:
        return 4000
    }
  }

  return {
    // State
    toasts,

    // Actions
    addToast,
    removeToast,
    clearAllToasts,

    // Convenience methods
    success,
    error,
    warning,
    info,

    // Aliases for backward compatibility
    showSuccess: success,
    showError: error
  }
})