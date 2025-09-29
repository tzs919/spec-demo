import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { useTheme } from 'vuetify'

export const useAppStore = defineStore('app', () => {
  // State
  const loading = ref(false)
  const title = ref('产品展示系统')
  const version = ref('1.0.0')
  const initialized = ref(false)
  const sidebarOpen = ref(false)
  const breadcrumbs = ref<Array<{ title: string; href?: string; disabled?: boolean }>>([])

  // Theme state
  const isDarkTheme = ref(false)

  // Getters
  const isLoading = computed(() => loading.value)
  const appTitle = computed(() => title.value)
  const appVersion = computed(() => version.value)
  const isInitialized = computed(() => initialized.value)
  const isSidebarOpen = computed(() => sidebarOpen.value)
  const currentBreadcrumbs = computed(() => breadcrumbs.value)

  // Actions
  const setLoading = (isLoading: boolean) => {
    loading.value = isLoading
  }

  const setTitle = (newTitle: string) => {
    title.value = newTitle
    // Update document title
    document.title = `${newTitle} - ${version.value}`
  }

  const setVersion = (newVersion: string) => {
    version.value = newVersion
  }

  const setInitialized = (value: boolean) => {
    initialized.value = value
  }

  const toggleSidebar = () => {
    sidebarOpen.value = !sidebarOpen.value
  }

  const setSidebarOpen = (open: boolean) => {
    sidebarOpen.value = open
  }

  const setBreadcrumbs = (newBreadcrumbs: Array<{ title: string; href?: string; disabled?: boolean }>) => {
    breadcrumbs.value = newBreadcrumbs
  }

  const addBreadcrumb = (breadcrumb: { title: string; href?: string; disabled?: boolean }) => {
    breadcrumbs.value.push(breadcrumb)
  }

  const removeBreadcrumb = (index: number) => {
    if (index >= 0 && index < breadcrumbs.value.length) {
      breadcrumbs.value.splice(index, 1)
    }
  }

  const clearBreadcrumbs = () => {
    breadcrumbs.value = []
  }

  // Theme actions
  const initializeTheme = () => {
    const savedTheme = localStorage.getItem('theme')
    if (savedTheme) {
      isDarkTheme.value = savedTheme === 'dark'
    } else {
      // Default to system preference
      isDarkTheme.value = window.matchMedia('(prefers-color-scheme: dark)').matches
    }
  }

  const toggleTheme = () => {
    isDarkTheme.value = !isDarkTheme.value
    localStorage.setItem('theme', isDarkTheme.value ? 'dark' : 'light')

    // Apply theme to Vuetify
    const theme = useTheme()
    theme.global.name.value = isDarkTheme.value ? 'dark' : 'light'
  }

  const setTheme = (dark: boolean) => {
    isDarkTheme.value = dark
    localStorage.setItem('theme', dark ? 'dark' : 'light')

    // Apply theme to Vuetify
    const theme = useTheme()
    theme.global.name.value = dark ? 'dark' : 'light'
  }

  // App initialization
  const initializeApp = async () => {
    try {
      setLoading(true)

      // Initialize theme
      initializeTheme()

      // Set initial document title
      document.title = `${title.value} - ${version.value}`

      // Set app as initialized
      setInitialized(true)
    } catch (error) {
      console.error('Failed to initialize app:', error)
    } finally {
      setLoading(false)
    }
  }

  // Error handling
  const showGlobalError = (error: string | Error) => {
    const message = error instanceof Error ? error.message : error
    console.error('Global error:', message)
    // Could integrate with toast store here
  }

  // Performance monitoring
  const trackPageView = (path: string) => {
    // Could integrate with analytics here
    console.log('Page view:', path)
  }

  const trackEvent = (event: string, data?: any) => {
    // Could integrate with analytics here
    console.log('Event:', event, data)
  }

  return {
    // State
    loading,
    title,
    version,
    initialized,
    sidebarOpen,
    breadcrumbs,
    isDarkTheme,

    // Getters
    isLoading,
    appTitle,
    appVersion,
    isInitialized,
    isSidebarOpen,
    currentBreadcrumbs,

    // Actions
    setLoading,
    setTitle,
    setVersion,
    setInitialized,
    toggleSidebar,
    setSidebarOpen,
    setBreadcrumbs,
    addBreadcrumb,
    removeBreadcrumb,
    clearBreadcrumbs,

    // Theme actions
    initializeTheme,
    toggleTheme,
    setTheme,

    // App lifecycle
    initializeApp,
    showGlobalError,
    trackPageView,
    trackEvent
  }
})