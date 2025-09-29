<template>
  <responsive-container>
    <div class="about-view">
      <!-- Page Header -->
      <div class="page-header mb-8">
        <h1 class="text-h3 font-weight-bold mb-4">
          关于产品展示系统
        </h1>
        <p class="text-h6 text-medium-emphasis">
          现代化的Web产品展示平台，为您提供最佳的产品浏览体验
        </p>
      </div>

      <!-- Overview Section -->
      <section class="overview-section mb-8">
        <base-card padding="large">
          <v-row align="center">
            <v-col cols="12" md="6">
              <h2 class="text-h4 font-weight-bold mb-4">
                项目概述
              </h2>
              <div class="text-body-1 mb-4">
                产品展示系统是一个基于现代Web技术构建的产品目录管理和展示平台。
                系统采用前后端分离架构，提供了直观易用的用户界面和强大的功能特性。
              </div>
              <div class="text-body-1 mb-4">
                我们致力于为用户提供最佳的产品浏览体验，包括快速的搜索、
                灵活的筛选、详细的产品信息展示以及响应式的设计，确保在各种设备上都能完美运行。
              </div>
            </v-col>
            <v-col cols="12" md="6">
              <v-img
                src="/images/about-hero.jpg"
                alt="About Hero"
                height="300"
                cover
                class="rounded"
              >
                <template #error>
                  <div class="d-flex align-center justify-center fill-height bg-grey-lighten-2">
                    <v-icon
                      icon="mdi-image-off"
                      size="120"
                      color="grey"
                    />
                  </div>
                </template>
              </v-img>
            </v-col>
          </v-row>
        </base-card>
      </section>

      <!-- Features Section -->
      <section class="features-section mb-8">
        <div class="text-center mb-6">
          <h2 class="text-h4 font-weight-bold mb-3">
            核心特性
          </h2>
          <p class="text-body-1 text-medium-emphasis">
            为您提供全面而强大的产品管理功能
          </p>
        </div>

        <v-row>
          <v-col
            v-for="feature in features"
            :key="feature.title"
            cols="12"
            md="6"
            lg="4"
          >
            <base-card
              class="feature-card h-100"
              padding="large"
            >
              <div class="text-center">
                <v-icon
                  :icon="feature.icon"
                  size="48"
                  :color="feature.color"
                  class="mb-4"
                />
                <h3 class="text-h6 font-weight-bold mb-3">
                  {{ feature.title }}
                </h3>
                <p class="text-body-2 text-medium-emphasis">
                  {{ feature.description }}
                </p>
              </div>
            </base-card>
          </v-col>
        </v-row>
      </section>

      <!-- Tech Stack Section -->
      <section class="tech-stack-section mb-8">
        <base-card padding="large">
          <div class="text-center mb-6">
            <h2 class="text-h4 font-weight-bold mb-3">
              技术架构
            </h2>
            <p class="text-body-1 text-medium-emphasis">
              采用现代化的技术栈，确保系统的性能、可维护性和扩展性
            </p>
          </div>

          <v-row>
            <v-col
              v-for="tech in techStack"
              :key="tech.category"
              cols="12"
              md="6"
            >
              <div class="tech-category mb-4">
                <h3 class="text-h6 font-weight-bold mb-3">
                  {{ tech.category }}
                </h3>
                <div class="tech-items">
                  <v-chip
                    v-for="item in tech.items"
                    :key="item.name"
                    :color="item.color"
                    variant="tonal"
                    size="small"
                    class="ma-1"
                  >
                    <v-icon
                      v-if="item.icon"
                      :icon="item.icon"
                      start
                      size="small"
                    />
                    {{ item.name }}
                  </v-chip>
                </div>
              </div>
            </v-col>
          </v-row>
        </base-card>
      </section>

      <!-- Performance Section -->
      <section class="performance-section mb-8">
        <base-card padding="large">
          <div class="text-center mb-6">
            <h2 class="text-h4 font-weight-bold mb-3">
              性能指标
            </h2>
            <p class="text-body-1 text-medium-emphasis">
              追求卓越的性能表现，为用户提供流畅的使用体验
            </p>
          </div>

          <v-row>
            <v-col
              v-for="metric in performanceMetrics"
              :key="metric.label"
              cols="6"
              md="3"
            >
              <div class="text-center">
                <div class="text-h3 font-weight-bold text-primary mb-2">
                  {{ metric.value }}
                </div>
                <div class="text-body-2 text-medium-emphasis">
                  {{ metric.label }}
                </div>
                <div class="text-caption text-medium-emphasis">
                  {{ metric.description }}
                </div>
              </div>
            </v-col>
          </v-row>
        </base-card>
      </section>

      <!-- Team Section -->
      <section class="team-section">
        <base-card padding="large">
          <div class="text-center">
            <h2 class="text-h4 font-weight-bold mb-3">
              开发团队
            </h2>
            <p class="text-body-1 text-medium-emphasis mb-6">
              感谢所有参与项目开发的团队成员
            </p>
            <div class="team-info">
              <div class="text-body-1 mb-4">
                <strong>项目类型:</strong> 演示项目
              </div>
              <div class="text-body-1 mb-4">
                <strong>开发时间:</strong> 2025年
              </div>
              <div class="text-body-1 mb-4">
                <strong>版本:</strong> 1.0.0
              </div>
              <div class="text-body-1">
                <strong>许可证:</strong> MIT License
              </div>
            </div>
          </div>
        </base-card>
      </section>
    </div>
  </responsive-container>
</template>

<script setup lang="ts">
import { BaseCard } from '@/components/base'
import { ResponsiveContainer } from '@/components/responsive'

const features = [
  {
    title: '产品浏览',
    description: '支持分页、搜索和多种筛选条件的产品浏览功能',
    icon: 'mdi-view-grid',
    color: 'primary'
  },
  {
    title: '响应式设计',
    description: '完美适配桌面、平板和手机等各种设备',
    icon: 'mdi-responsive',
    color: 'success'
  },
  {
    title: '高性能',
    description: 'API响应时间小于200ms，提供流畅的用户体验',
    icon: 'mdi-speedometer',
    color: 'warning'
  },
  {
    title: '现代化UI',
    description: '采用Material Design设计语言，界面美观易用',
    icon: 'mdi-palette',
    color: 'info'
  },
  {
    title: '数据安全',
    description: '完善的输入验证和错误处理机制',
    icon: 'mdi-shield-check',
    color: 'error'
  },
  {
    title: '易于扩展',
    description: '模块化的架构设计，便于功能扩展和维护',
    icon: 'mdi-puzzle',
    color: 'secondary'
  }
]

const techStack = [
  {
    category: '前端技术',
    items: [
      { name: 'Vue 3', color: 'success', icon: 'mdi-vuejs' },
      { name: 'TypeScript', color: 'info', icon: 'mdi-language-typescript' },
      { name: 'Vuetify 3', color: 'primary' },
      { name: 'Pinia', color: 'warning' },
      { name: 'Vue Router', color: 'success' },
      { name: 'Vite', color: 'secondary' }
    ]
  },
  {
    category: '后端技术',
    items: [
      { name: 'Java 21', color: 'error', icon: 'mdi-language-java' },
      { name: 'Spring Boot 3', color: 'success' },
      { name: 'Spring Data JPA', color: 'info' },
      { name: 'H2 Database', color: 'warning' },
      { name: 'Maven', color: 'primary' },
      { name: 'OpenAPI 3', color: 'secondary' }
    ]
  }
]

const performanceMetrics = [
  {
    label: 'API响应时间',
    value: '<200ms',
    description: '95百分位数'
  },
  {
    label: '页面加载时间',
    value: '<3s',
    description: '首次内容绘制'
  },
  {
    label: '并发用户',
    value: '1-50',
    description: '支持用户数'
  },
  {
    label: '系统可用性',
    value: '99.9%',
    description: '运行时间'
  }
]
</script>

<style scoped>
.about-view {
  min-height: 80vh;
}

.page-header {
  text-align: center;
  border-bottom: 1px solid rgb(var(--v-border-color));
  padding-bottom: 32px;
}

.feature-card {
  border: 1px solid rgb(var(--v-border-color));
  transition: all 0.3s ease;
}

.feature-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.15);
}

.tech-category {
  border: 1px solid rgb(var(--v-border-color));
  border-radius: 8px;
  padding: 20px;
  background: rgb(var(--v-theme-surface-variant));
}

.tech-items {
  display: flex;
  flex-wrap: wrap;
  gap: 4px;
}

.team-info {
  max-width: 400px;
  margin: 0 auto;
  text-align: left;
}

@media (max-width: 768px) {
  .page-header .text-h3 {
    font-size: 1.75rem !important;
  }

  .page-header .text-h6 {
    font-size: 1.125rem !important;
  }

  .team-info {
    text-align: center;
  }
}
</style>