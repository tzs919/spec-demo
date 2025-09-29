<template>
  <v-app>
    <app-header
      :loading="loading"
      @search="handleSearch"
    />

    <v-main>
      <v-container
        :fluid="fluid"
        class="main-container"
      >
        <router-view v-slot="{ Component, route }">
          <transition
            :name="transitionName"
            mode="out-in"
          >
            <component
              :is="Component"
              :key="route.path"
            />
          </transition>
        </router-view>
      </v-container>
    </v-main>

    <app-footer />

    <app-toast-container />
  </v-app>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useDisplay } from 'vuetify'
import AppHeader from './AppHeader.vue'
import AppFooter from './AppFooter.vue'
import AppToastContainer from './AppToastContainer.vue'

interface Props {
  loading?: boolean
}

const props = withDefaults(defineProps<Props>(), {
  loading: false
})

const router = useRouter()
const route = useRoute()
const { mobile } = useDisplay()

const searchQuery = ref('')

const fluid = computed(() => mobile.value)

const transitionName = computed(() => {
  return mobile.value ? 'slide-x' : 'fade'
})

const handleSearch = (query: string) => {
  searchQuery.value = query

  if (route.name !== 'products') {
    router.push({
      name: 'products',
      query: { search: query || undefined }
    })
  } else {
    router.replace({
      name: 'products',
      query: { ...route.query, search: query || undefined, page: undefined }
    })
  }
}
</script>

<style scoped>
.main-container {
  min-height: calc(100vh - 128px);
  padding-top: 24px;
  padding-bottom: 24px;
}

.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}

.slide-x-enter-active,
.slide-x-leave-active {
  transition: transform 0.3s ease;
}

.slide-x-enter-from {
  transform: translateX(30px);
}

.slide-x-leave-to {
  transform: translateX(-30px);
}

@media (max-width: 768px) {
  .main-container {
    padding-top: 16px;
    padding-bottom: 16px;
  }
}
</style>