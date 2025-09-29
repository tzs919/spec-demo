<template>
  <app-layout :loading="appLoading">
    <!-- Global Loading Overlay -->
    <v-overlay
      v-model="appLoading"
      class="align-center justify-center"
      persistent
    >
      <div class="text-center">
        <v-progress-circular
          indeterminate
          size="64"
          color="primary"
        />
        <div class="text-h6 mt-4">
          加载中...
        </div>
      </div>
    </v-overlay>

    <!-- Global Error Snackbar -->
    <v-snackbar
      v-model="showGlobalError"
      :timeout="5000"
      color="error"
      location="top"
    >
      {{ globalErrorMessage }}
      <template #actions>
        <v-btn
          color="white"
          variant="text"
          @click="hideGlobalError"
        >
          关闭
        </v-btn>
      </template>
    </v-snackbar>
  </app-layout>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onErrorCaptured, watch } from 'vue'
import { useTheme } from 'vuetify'
import { useAppStore, useToastStore } from '@/stores'
import { AppLayout } from '@/components/layout'

const appStore = useAppStore()
const toastStore = useToastStore()
const theme = useTheme()

// Local state
const showGlobalError = ref(false)
const globalErrorMessage = ref('')

// Computed
const appLoading = computed(() => appStore?.isLoading || false)

// Error handling
const hideGlobalError = () => {
  showGlobalError.value = false
  globalErrorMessage.value = ''
}

const handleGlobalError = (error: Error | string) => {
  const message = error instanceof Error ? error.message : error
  globalErrorMessage.value = message
  showGlobalError.value = true

  // Also show as toast for better UX
  toastStore.error('系统错误', message)
}

// Component error boundary
onErrorCaptured((error, instance, info) => {
  console.error('Component error captured:', error)
  console.error('Error info:', info)

  handleGlobalError(error)

  // Return false to prevent the error from propagating further
  return false
})

// Watch for theme changes
watch(() => appStore.isDarkTheme, (dark) => {
  if (typeof dark === 'boolean' && theme.global.name) {
    theme.global.name.value = dark ? 'dark' : 'light'
  }
}, { immediate: true })

// Initialize app
onMounted(async () => {
  try {
    // Initialize app store
    await appStore.initializeApp()

    // Apply theme from store
    if (typeof appStore.isDarkTheme === 'boolean' && theme.global.name) {
      theme.global.name.value = appStore.isDarkTheme ? 'dark' : 'light'
    }

    // Listen for unhandled promise rejections
    window.addEventListener('unhandledrejection', (event) => {
      console.error('Unhandled promise rejection:', event.reason)
      handleGlobalError(event.reason)
      event.preventDefault()
    })

    // Listen for global errors
    window.addEventListener('error', (event) => {
      console.error('Global error:', event.error)
      handleGlobalError(event.error)
    })

  } catch (error) {
    console.error('Failed to initialize app:', error)
    handleGlobalError(error as Error)
  }
})
</script>

<style>
/* Global styles */
html {
  overflow-y: auto;
}

body {
  font-family: 'Roboto', sans-serif;
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
}

/* Scrollbar styling */
::-webkit-scrollbar {
  width: 8px;
  height: 8px;
}

::-webkit-scrollbar-track {
  background: rgb(var(--v-theme-surface-variant));
}

::-webkit-scrollbar-thumb {
  background: rgb(var(--v-theme-primary));
  border-radius: 4px;
}

::-webkit-scrollbar-thumb:hover {
  background: rgb(var(--v-theme-primary));
  opacity: 0.8;
}

/* Focus outline for accessibility */
.v-btn:focus,
.v-text-field:focus,
.v-select:focus {
  outline: 2px solid rgb(var(--v-theme-primary));
  outline-offset: 2px;
}

/* Loading animation */
@keyframes pulse {
  0% {
    opacity: 1;
  }
  50% {
    opacity: 0.5;
  }
  100% {
    opacity: 1;
  }
}

.loading {
  animation: pulse 1.5s ease-in-out infinite;
}

/* Print styles */
@media print {
  .v-app-bar,
  .v-footer,
  .v-navigation-drawer {
    display: none !important;
  }

  .v-main {
    padding: 0 !important;
  }
}
</style>