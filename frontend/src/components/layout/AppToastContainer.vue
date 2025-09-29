<template>
  <teleport to="body">
    <div class="toast-container">
      <transition-group
        name="toast"
        tag="div"
      >
        <div
          v-for="toast in toasts"
          :key="toast.id"
          :class="toastClasses(toast)"
        >
          <v-alert
            :type="toast.type"
            :title="toast.title"
            :text="toast.message"
            variant="elevated"
            closable
            elevation="6"
            @click:close="removeToast(toast.id)"
          >
            <template #prepend>
              <v-icon :icon="getToastIcon(toast.type)" />
            </template>
          </v-alert>
        </div>
      </transition-group>
    </div>
  </teleport>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useToastStore } from '@/stores/toast'
import type { ToastMessage } from '@/types'

const toastStore = useToastStore()

const toasts = computed(() => toastStore.toasts)

const toastClasses = (toast: ToastMessage) => ({
  'toast-item': true,
  [`toast-item--${toast.type}`]: toast.type
})

const getToastIcon = (type: ToastMessage['type']) => {
  const icons = {
    success: 'mdi-check-circle',
    error: 'mdi-alert-circle',
    warning: 'mdi-alert',
    info: 'mdi-information'
  }
  return icons[type]
}

const removeToast = (id: string) => {
  toastStore.removeToast(id)
}
</script>

<style scoped>
.toast-container {
  position: fixed;
  top: 80px;
  right: 24px;
  z-index: 2000;
  display: flex;
  flex-direction: column;
  gap: 12px;
  pointer-events: none;
}

.toast-item {
  pointer-events: auto;
  min-width: 320px;
  max-width: 480px;
}

.toast-enter-active,
.toast-leave-active {
  transition: all 0.3s ease;
}

.toast-enter-from {
  transform: translateX(100%);
  opacity: 0;
}

.toast-leave-to {
  transform: translateX(100%);
  opacity: 0;
}

.toast-move {
  transition: transform 0.3s ease;
}

@media (max-width: 768px) {
  .toast-container {
    top: 72px;
    right: 16px;
    left: 16px;
  }

  .toast-item {
    min-width: auto;
    max-width: none;
  }
}

@media (max-width: 480px) {
  .toast-container {
    top: 64px;
    right: 8px;
    left: 8px;
  }
}
</style>