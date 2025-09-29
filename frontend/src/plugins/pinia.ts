import { createPinia } from 'pinia'
import type { App } from 'vue'

// Pinia persistence plugin
const piniaPersist = (context: any) => {
  const { store } = context

  // Only persist certain stores
  const persistStores = ['app']

  if (persistStores.includes(store.$id)) {
    const stored = localStorage.getItem(`pinia-${store.$id}`)

    if (stored) {
      try {
        const data = JSON.parse(stored)
        store.$patch(data)
      } catch (error) {
        console.warn(`Failed to restore store ${store.$id}:`, error)
      }
    }

    // Subscribe to store changes
    store.$subscribe((mutation: any, state: any) => {
      // Only persist certain state properties
      const persistState: any = {}

      if (store.$id === 'app') {
        persistState.isDarkTheme = state.isDarkTheme
        persistState.sidebarOpen = state.sidebarOpen
      }

      try {
        localStorage.setItem(`pinia-${store.$id}`, JSON.stringify(persistState))
      } catch (error) {
        console.warn(`Failed to persist store ${store.$id}:`, error)
      }
    }, { detached: true })
  }
}

// Error handling plugin
const piniaErrorHandler = (context: any) => {
  const { store } = context

  // Wrap actions to catch errors
  const originalActions = { ...store }

  Object.keys(originalActions).forEach(key => {
    if (typeof originalActions[key] === 'function' && !key.startsWith('$')) {
      const originalAction = originalActions[key]

      store[key] = async (...args: any[]) => {
        try {
          return await originalAction.apply(store, args)
        } catch (error) {
          console.error(`Error in store ${store.$id} action ${key}:`, error)

          // You could integrate with error reporting service here
          // errorReporting.captureException(error, {
          //   tags: { store: store.$id, action: key }
          // })

          throw error
        }
      }
    }
  })
}

// Create Pinia instance
export const pinia = createPinia()

// Add plugins
pinia.use(piniaPersist)
pinia.use(piniaErrorHandler)

// Install function for Vue app
export function installPinia(app: App) {
  app.use(pinia)
}

export default pinia