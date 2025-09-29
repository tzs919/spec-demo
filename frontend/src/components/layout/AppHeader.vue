<template>
  <v-app-bar
    :elevation="2"
    color="primary"
    dark
    app
  >
    <div class="d-flex align-center w-100">
      <v-app-bar-title
        class="font-weight-bold cursor-pointer"
        @click="goHome"
      >
        <v-icon
          icon="mdi-shopping"
          class="me-2"
        />
        产品展示系统
      </v-app-bar-title>

      <v-spacer />

      <div class="search-container">
        <v-text-field
          v-model="searchQuery"
          placeholder="搜索产品..."
          variant="solo"
          density="compact"
          hide-details
          single-line
          clearable
          :loading="loading"
          :prepend-inner-icon="'mdi-magnify'"
          class="search-field"
          @keyup.enter="handleSearch"
          @click:clear="handleClear"
        />
      </div>

      <v-spacer />

      <div class="header-actions">
        <v-btn
          icon
          variant="text"
          :loading="loading"
          @click="handleRefresh"
        >
          <v-icon>mdi-refresh</v-icon>
          <v-tooltip
            activator="parent"
            location="bottom"
          >
            刷新
          </v-tooltip>
        </v-btn>

        <v-btn
          icon
          variant="text"
          @click="toggleTheme"
        >
          <v-icon>
            {{ isDark ? 'mdi-weather-sunny' : 'mdi-weather-night' }}
          </v-icon>
          <v-tooltip
            activator="parent"
            location="bottom"
          >
            {{ isDark ? '切换到浅色主题' : '切换到深色主题' }}
          </v-tooltip>
        </v-btn>
      </div>
    </div>
  </v-app-bar>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useTheme } from 'vuetify'

interface Props {
  loading?: boolean
}

const props = withDefaults(defineProps<Props>(), {
  loading: false
})

const emit = defineEmits<{
  search: [query: string]
  refresh: []
}>()

const router = useRouter()
const theme = useTheme()

const searchQuery = ref('')

const isDark = computed(() => theme.global.name?.value === 'dark')

const goHome = () => {
  router.push('/')
}

const handleSearch = () => {
  emit('search', searchQuery.value.trim())
}

const handleClear = () => {
  searchQuery.value = ''
  emit('search', '')
}

const handleRefresh = () => {
  emit('refresh')
  // 刷新当前页面
  router.go(0)
}

const toggleTheme = () => {
  if (theme.global.name) {
    theme.global.name.value = isDark.value ? 'light' : 'dark'
    localStorage.setItem('theme', theme.global.name.value)
  }
}
</script>

<style scoped>
.cursor-pointer {
  cursor: pointer;
}

.search-container {
  flex: 0 1 400px;
  max-width: 400px;
}

.search-field :deep(.v-field) {
  border-radius: 24px;
}

.search-field :deep(.v-field__input) {
  min-height: 40px;
}

.header-actions {
  display: flex;
  gap: 8px;
}

@media (max-width: 768px) {
  .search-container {
    flex: 1;
    max-width: none;
    margin: 0 16px;
  }

  .header-actions {
    gap: 4px;
  }

  .v-app-bar-title {
    font-size: 1rem;
  }
}

@media (max-width: 480px) {
  .search-container {
    margin: 0 8px;
  }

  .v-app-bar-title {
    font-size: 0.875rem;
  }

  .v-app-bar-title .v-icon {
    display: none;
  }
}
</style>