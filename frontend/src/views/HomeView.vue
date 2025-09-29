<template>
  <responsive-container>
    <div class="home-view">
      <!-- Hero Section -->
      <section class="hero-section mb-8">
        <base-card
          class="hero-card"
          padding="large"
        >
          <div class="text-center">
            <div class="hero-content">
              <h1 class="text-h2 font-weight-bold text-primary mb-4">
                欢迎使用产品展示系统
              </h1>
              <p class="text-h6 text-medium-emphasis mb-6">
                现代化的产品目录管理平台，提供便捷的产品浏览和管理体验
              </p>
              <div class="hero-actions">
                <base-button
                  size="large"
                  color="primary"
                  class="me-4 mb-2"
                  @click="goToProducts"
                >
                  <v-icon start>mdi-shopping</v-icon>
                  浏览产品
                </base-button>
                <base-button
                  size="large"
                  variant="outlined"
                  color="primary"
                  class="mb-2"
                  @click="scrollToFeatures"
                >
                  <v-icon start>mdi-information</v-icon>
                  了解更多
                </base-button>
              </div>
            </div>
          </div>
        </base-card>
      </section>

      <!-- Features Section -->
      <section
        id="features"
        class="features-section mb-8"
      >
        <div class="text-center mb-6">
          <h2 class="text-h3 font-weight-bold mb-3">
            核心功能
          </h2>
          <p class="text-h6 text-medium-emphasis">
            为您提供全面的产品管理解决方案
          </p>
        </div>

        <v-row>
          <v-col
            v-for="feature in features"
            :key="feature.title"
            cols="12"
            md="4"
          >
            <base-card
              :hover="true"
              class="feature-card h-100"
              padding="large"
            >
              <div class="text-center">
                <v-icon
                  :icon="feature.icon"
                  size="64"
                  :color="feature.color"
                  class="mb-4"
                />
                <h3 class="text-h5 font-weight-bold mb-3">
                  {{ feature.title }}
                </h3>
                <p class="text-body-1 text-medium-emphasis">
                  {{ feature.description }}
                </p>
              </div>
            </base-card>
          </v-col>
        </v-row>
      </section>

      <!-- Stats Section -->
      <section class="stats-section mb-8">
        <base-card
          class="stats-card"
          padding="large"
        >
          <div class="text-center mb-6">
            <h2 class="text-h4 font-weight-bold mb-3">
              平台数据统计
            </h2>
          </div>

          <v-row>
            <v-col
              v-for="stat in stats"
              :key="stat.label"
              cols="6"
              md="3"
            >
              <div class="text-center">
                <div class="text-h3 font-weight-bold text-primary mb-2">
                  {{ stat.value }}
                </div>
                <div class="text-body-1 text-medium-emphasis">
                  {{ stat.label }}
                </div>
              </div>
            </v-col>
          </v-row>
        </base-card>
      </section>

      <!-- Quick Actions Section -->
      <section class="quick-actions-section">
        <div class="text-center mb-6">
          <h2 class="text-h4 font-weight-bold mb-3">
            快速开始
          </h2>
          <p class="text-body-1 text-medium-emphasis">
            选择您需要的功能，立即开始使用
          </p>
        </div>

        <v-row>
          <v-col
            v-for="action in quickActions"
            :key="action.title"
            cols="12"
            sm="6"
            md="3"
          >
            <base-card
              :hover="true"
              class="action-card h-100 cursor-pointer"
              @click="action.onClick"
            >
              <div class="text-center pa-4">
                <v-icon
                  :icon="action.icon"
                  size="48"
                  :color="action.color"
                  class="mb-3"
                />
                <h4 class="text-h6 font-weight-bold mb-2">
                  {{ action.title }}
                </h4>
                <p class="text-body-2 text-medium-emphasis">
                  {{ action.description }}
                </p>
              </div>
            </base-card>
          </v-col>
        </v-row>
      </section>
    </div>
  </responsive-container>
</template>

<script setup lang="ts">
import { onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useProductsStore } from '@/stores'
import { BaseCard, BaseButton } from '@/components/base'
import { ResponsiveContainer } from '@/components/responsive'

const router = useRouter()
const productsStore = useProductsStore()

const features = [
  {
    title: '产品浏览',
    description: '支持分页、筛选和搜索的现代化产品浏览体验',
    icon: 'mdi-view-grid',
    color: 'primary'
  },
  {
    title: '详情查看',
    description: '完整的产品信息展示，包括规格、图片和供应商信息',
    icon: 'mdi-information-outline',
    color: 'success'
  },
  {
    title: '分类管理',
    description: '灵活的产品分类系统，快速定位您需要的产品',
    icon: 'mdi-tag-multiple',
    color: 'warning'
  }
]

const stats = [
  { label: '产品总数', value: '100+' },
  { label: '产品分类', value: '5' },
  { label: '平均响应时间', value: '<200ms' },
  { label: '系统可用性', value: '99.9%' }
]

const quickActions = [
  {
    title: '浏览全部产品',
    description: '查看所有可用产品',
    icon: 'mdi-apps',
    color: 'primary',
    onClick: () => goToProducts()
  },
  {
    title: '电子产品',
    description: '浏览电子产品分类',
    icon: 'mdi-cellphone',
    color: 'info',
    onClick: () => goToCategory('电子产品')
  },
  {
    title: '服装',
    description: '浏览服装分类',
    icon: 'mdi-tshirt-crew',
    color: 'success',
    onClick: () => goToCategory('服装')
  },
  {
    title: '家居用品',
    description: '浏览家居用品分类',
    icon: 'mdi-home',
    color: 'warning',
    onClick: () => goToCategory('家居用品')
  }
]

const goToProducts = () => {
  router.push('/products')
}

const goToCategory = (category: string) => {
  router.push({
    path: '/products',
    query: { category }
  })
}

const scrollToFeatures = () => {
  const element = document.getElementById('features')
  element?.scrollIntoView({ behavior: 'smooth' })
}

onMounted(() => {
  // 预加载分类数据
  productsStore.fetchCategories()
})
</script>

<style scoped>
.home-view {
  min-height: 80vh;
}

.hero-section {
  min-height: 60vh;
  display: flex;
  align-items: center;
}

.hero-card {
  background: linear-gradient(135deg, rgb(var(--v-theme-primary)) 0%, rgb(var(--v-theme-secondary)) 100%);
  color: white;
}

.hero-card :deep(.v-card-text) {
  color: white;
}

.hero-content {
  max-width: 800px;
  margin: 0 auto;
}

.hero-actions {
  display: flex;
  justify-content: center;
  flex-wrap: wrap;
  gap: 16px;
}

.feature-card {
  transition: all 0.3s ease;
  border: 1px solid rgb(var(--v-border-color));
}

.feature-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 12px 40px rgba(0, 0, 0, 0.15);
}

.stats-card {
  background: rgb(var(--v-theme-surface-variant));
}

.action-card {
  transition: all 0.3s ease;
  border: 1px solid rgb(var(--v-border-color));
}

.action-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.15);
}

.cursor-pointer {
  cursor: pointer;
}

@media (max-width: 768px) {
  .hero-section {
    min-height: 50vh;
  }

  .hero-card .text-h2 {
    font-size: 1.75rem !important;
  }

  .hero-card .text-h6 {
    font-size: 1.125rem !important;
  }

  .hero-actions {
    flex-direction: column;
    align-items: center;
  }

  .hero-actions .v-btn {
    margin: 0 0 8px 0 !important;
    min-width: 200px;
  }
}

@media (max-width: 480px) {
  .hero-card .text-h2 {
    font-size: 1.5rem !important;
  }

  .hero-card .text-h6 {
    font-size: 1rem !important;
  }
}
</style>