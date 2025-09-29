<template>
  <responsive-container>
    <div class="not-found-view">
      <div class="error-content">
        <div class="error-illustration mb-6">
          <v-icon
            icon="mdi-file-search"
            size="200"
            color="grey-lighten-1"
          />
        </div>

        <div class="error-text text-center">
          <h1 class="text-h2 font-weight-bold mb-4">
            404
          </h1>
          <h2 class="text-h4 font-weight-medium mb-4">
            页面未找到
          </h2>
          <p class="text-h6 text-medium-emphasis mb-6">
            抱歉，您访问的页面不存在或已被移动
          </p>

          <div class="error-details mb-6">
            <p class="text-body-1 text-medium-emphasis">
              可能的原因：
            </p>
            <ul class="text-body-2 text-medium-emphasis text-start">
              <li>页面链接已过期</li>
              <li>页面已被删除或移动</li>
              <li>您输入的网址有误</li>
              <li>您没有访问该页面的权限</li>
            </ul>
          </div>

          <div class="error-actions">
            <base-button
              size="large"
              color="primary"
              class="me-4 mb-2"
              @click="goHome"
            >
              <v-icon start>mdi-home</v-icon>
              返回首页
            </base-button>
            <base-button
              size="large"
              variant="outlined"
              color="primary"
              class="mb-2"
              @click="goBack"
            >
              <v-icon start>mdi-arrow-left</v-icon>
              返回上页
            </base-button>
          </div>

          <div class="quick-links mt-8">
            <h3 class="text-h6 font-weight-bold mb-4">
              您可能在寻找：
            </h3>
            <div class="quick-link-buttons">
              <base-button
                v-for="link in quickLinks"
                :key="link.name"
                variant="text"
                color="primary"
                class="ma-2"
                @click="router.push(link.path)"
              >
                <v-icon
                  :icon="link.icon"
                  start
                />
                {{ link.label }}
              </base-button>
            </div>
          </div>
        </div>
      </div>

      <!-- Search Section -->
      <div class="search-section mt-8">
        <base-card
          title="搜索产品"
          padding="large"
        >
          <div class="search-content">
            <p class="text-body-1 text-medium-emphasis mb-4">
              如果您在寻找特定的产品，请尝试使用搜索功能：
            </p>
            <div class="search-form">
              <v-text-field
                v-model="searchQuery"
                placeholder="输入产品名称或关键词..."
                variant="outlined"
                density="comfortable"
                hide-details
                clearable
                :append-inner-icon="'mdi-magnify'"
                @keyup.enter="handleSearch"
                @click:append-inner="handleSearch"
              >
                <template #prepend-inner>
                  <v-icon>mdi-magnify</v-icon>
                </template>
              </v-text-field>
              <base-button
                color="primary"
                class="mt-4"
                block
                @click="handleSearch"
              >
                搜索产品
              </base-button>
            </div>
          </div>
        </base-card>
      </div>

      <!-- Help Section -->
      <div class="help-section mt-6">
        <base-card
          title="需要帮助？"
          padding="large"
        >
          <div class="help-content">
            <p class="text-body-1 text-medium-emphasis mb-4">
              如果您在使用过程中遇到问题，请联系我们：
            </p>
            <div class="contact-info">
              <div class="contact-item mb-3">
                <v-icon
                  icon="mdi-email"
                  color="primary"
                  class="me-3"
                />
                <span class="text-body-1">
                  support@productdisplay.com
                </span>
              </div>
              <div class="contact-item mb-3">
                <v-icon
                  icon="mdi-web"
                  color="primary"
                  class="me-3"
                />
                <span class="text-body-1">
                  产品展示系统官网
                </span>
              </div>
              <div class="contact-item">
                <v-icon
                  icon="mdi-github"
                  color="primary"
                  class="me-3"
                />
                <span class="text-body-1">
                  GitHub 仓库
                </span>
              </div>
            </div>
          </div>
        </base-card>
      </div>
    </div>
  </responsive-container>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { BaseButton, BaseCard } from '@/components/base'
import { ResponsiveContainer } from '@/components/responsive'

const router = useRouter()
const searchQuery = ref('')

const quickLinks = [
  {
    name: 'home',
    label: '首页',
    path: '/',
    icon: 'mdi-home'
  },
  {
    name: 'products',
    label: '产品列表',
    path: '/products',
    icon: 'mdi-shopping'
  },
  {
    name: 'about',
    label: '关于我们',
    path: '/about',
    icon: 'mdi-information'
  }
]

const goHome = () => {
  router.push('/')
}

const goBack = () => {
  if (window.history.length > 1) {
    router.go(-1)
  } else {
    router.push('/')
  }
}

const handleSearch = () => {
  const query = searchQuery.value.trim()
  if (query) {
    router.push({
      path: '/products',
      query: { search: query }
    })
  } else {
    router.push('/products')
  }
}
</script>

<style scoped>
.not-found-view {
  min-height: 80vh;
  padding: 48px 0;
}

.error-content {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 60vh;
  text-align: center;
}

.error-illustration {
  opacity: 0.8;
}

.error-text {
  max-width: 600px;
}

.error-text h1 {
  color: rgb(var(--v-theme-error));
  font-size: 6rem;
  line-height: 1;
}

.error-details ul {
  display: inline-block;
  text-align: start;
  margin: 0 auto;
}

.error-details li {
  margin-bottom: 8px;
}

.error-actions {
  display: flex;
  justify-content: center;
  flex-wrap: wrap;
  gap: 16px;
}

.quick-links {
  border-top: 1px solid rgb(var(--v-border-color));
  padding-top: 32px;
}

.quick-link-buttons {
  display: flex;
  justify-content: center;
  flex-wrap: wrap;
  gap: 8px;
}

.search-section,
.help-section {
  max-width: 600px;
  margin: 0 auto;
}

.search-form {
  max-width: 400px;
  margin: 0 auto;
}

.contact-info {
  max-width: 400px;
  margin: 0 auto;
  text-align: start;
}

.contact-item {
  display: flex;
  align-items: center;
}

@media (max-width: 768px) {
  .not-found-view {
    padding: 24px 0;
  }

  .error-content {
    min-height: 50vh;
  }

  .error-text h1 {
    font-size: 4rem;
  }

  .error-text h2 {
    font-size: 1.5rem !important;
  }

  .error-text .text-h6 {
    font-size: 1.125rem !important;
  }

  .error-actions {
    flex-direction: column;
    align-items: center;
  }

  .error-actions .v-btn {
    min-width: 200px;
    margin: 0 0 8px 0 !important;
  }

  .quick-link-buttons {
    flex-direction: column;
    align-items: center;
  }

  .contact-info {
    text-align: center;
  }

  .contact-item {
    justify-content: center;
  }
}

@media (max-width: 480px) {
  .error-text h1 {
    font-size: 3rem;
  }

  .error-illustration .v-icon {
    font-size: 120px !important;
  }
}
</style>