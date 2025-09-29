<template>
  <v-footer
    app
    color="grey-lighten-3"
    class="footer"
  >
    <v-container>
      <v-row
        align="center"
        justify="space-between"
        no-gutters
      >
        <v-col
          cols="12"
          md="6"
          class="text-center text-md-start"
        >
          <div class="text-body-2 text-medium-emphasis">
            © 2025 产品展示系统. 版本 {{ appVersion }}
          </div>
        </v-col>

        <v-col
          cols="12"
          md="6"
          class="text-center text-md-end"
        >
          <div class="footer-links">
            <a
              href="#"
              class="text-decoration-none text-primary me-4"
              @click.prevent="showAbout"
            >
              关于我们
            </a>
            <a
              href="#"
              class="text-decoration-none text-primary me-4"
              @click.prevent="showHelp"
            >
              帮助中心
            </a>
            <a
              href="#"
              class="text-decoration-none text-primary"
              @click.prevent="showContact"
            >
              联系我们
            </a>
          </div>
          <div class="text-body-2 text-medium-emphasis mt-2">
            技术栈: Vue 3 + TypeScript + Vuetify 3 + Spring Boot
          </div>
        </v-col>
      </v-row>
    </v-container>

    <!-- 关于对话框 -->
    <v-dialog
      v-model="aboutDialog"
      max-width="500"
    >
      <v-card>
        <v-card-title class="text-h5">
          关于产品展示系统
        </v-card-title>
        <v-card-text>
          <div class="text-body-1 mb-4">
            产品展示系统是一个现代化的Web应用程序，专为产品目录管理和展示而设计。
          </div>
          <div class="mb-3">
            <strong>主要功能：</strong>
            <ul class="mt-2">
              <li>产品列表浏览（支持分页和筛选）</li>
              <li>产品详情查看</li>
              <li>分类管理</li>
              <li>响应式设计</li>
              <li>现代化UI界面</li>
            </ul>
          </div>
          <div class="mb-3">
            <strong>技术特性：</strong>
            <ul class="mt-2">
              <li>基于Vue 3 + TypeScript开发</li>
              <li>使用Vuetify 3组件库</li>
              <li>Spring Boot后端API</li>
              <li>响应式设计，支持移动端</li>
              <li>现代化的用户体验</li>
            </ul>
          </div>
        </v-card-text>
        <v-card-actions>
          <v-spacer />
          <v-btn
            color="primary"
            @click="aboutDialog = false"
          >
            关闭
          </v-btn>
        </v-card-actions>
      </v-card>
    </v-dialog>
  </v-footer>
</template>

<script setup lang="ts">
import { ref } from 'vue'

const appVersion = import.meta.env.VITE_APP_VERSION || '1.0.0'

const aboutDialog = ref(false)

const showAbout = () => {
  aboutDialog.value = true
}

const showHelp = () => {
  // TODO: 实现帮助中心
  console.log('打开帮助中心')
}

const showContact = () => {
  // TODO: 实现联系我们
  console.log('打开联系我们')
}
</script>

<style scoped>
.footer {
  border-top: 1px solid rgba(0, 0, 0, 0.12);
}

.footer-links {
  display: flex;
  flex-wrap: wrap;
  justify-content: center;
  gap: 16px;
}

.footer-links a {
  transition: color 0.3s ease;
}

.footer-links a:hover {
  color: rgb(var(--v-theme-primary)) !important;
  text-decoration: underline !important;
}

@media (max-width: 768px) {
  .footer-links {
    margin-bottom: 8px;
  }

  .footer .v-col {
    margin-bottom: 8px;
  }
}
</style>