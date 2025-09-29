<template>
  <div class="product-list">
    <!-- 加载状态 -->
    <template v-if="loading && products.length === 0">
      <v-row>
        <v-col
          v-for="n in skeletonCount"
          :key="`skeleton-${n}`"
          cols="12"
          sm="6"
          md="4"
          lg="3"
        >
          <v-skeleton-loader
            type="card"
            elevation="2"
          />
        </v-col>
      </v-row>
    </template>

    <!-- 产品列表 -->
    <template v-else-if="products.length > 0">
      <v-row>
        <v-col
          v-for="product in products"
          :key="product.id"
          cols="12"
          sm="6"
          md="4"
          lg="3"
        >
          <product-card
            :product="product"
            @click="$emit('product-click', product)"
          />
        </v-col>
      </v-row>

      <!-- 分页 -->
      <div
        v-if="pagination && pagination.totalPages > 1"
        class="mt-6"
      >
        <base-pagination
          :current-page="pagination.number + 1"
          :page-size="pagination.size"
          :total-items="pagination.totalElements"
          :total-pages="pagination.totalPages"
          :disabled="loading"
          @update:page="handlePageChange"
          @update:page-size="handlePageSizeChange"
        />
      </div>
    </template>

    <!-- 空状态 -->
    <template v-else>
      <div class="empty-state">
        <v-icon
          icon="mdi-package-variant"
          size="120"
          color="grey-lighten-1"
          class="mb-4"
        />
        <div class="text-h5 font-weight-medium text-medium-emphasis mb-2">
          {{ emptyMessage }}
        </div>
        <div class="text-body-1 text-medium-emphasis mb-4">
          {{ emptyDescription }}
        </div>
        <base-button
          v-if="showRetryButton"
          color="primary"
          variant="outlined"
          @click="$emit('retry')"
        >
          重新加载
        </base-button>
      </div>
    </template>

    <!-- 加载更多指示器 -->
    <div
      v-if="loading && products.length > 0"
      class="loading-more mt-4"
    >
      <v-progress-linear
        indeterminate
        color="primary"
        height="2"
      />
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import type { ProductListItem, PaginationInfo } from '@/types'
import ProductCard from './ProductCard.vue'
import { BaseButton, BasePagination } from '@/components/base'

interface Props {
  products: ProductListItem[]
  loading?: boolean
  pagination?: PaginationInfo | null
  error?: string | null
  emptyMessage?: string
  emptyDescription?: string
  showRetryButton?: boolean
}

const props = withDefaults(defineProps<Props>(), {
  loading: false,
  pagination: null,
  error: null,
  emptyMessage: '暂无产品',
  emptyDescription: '当前没有找到符合条件的产品，请尝试调整筛选条件',
  showRetryButton: false
})

const emit = defineEmits<{
  'product-click': [product: ProductListItem]
  'page-change': [page: number]
  'page-size-change': [pageSize: number]
  'retry': []
}>()

const skeletonCount = computed(() => {
  // 根据当前页面大小决定骨架屏数量
  return props.pagination?.size || 20
})

const handlePageChange = (page: number) => {
  emit('page-change', page)
}

const handlePageSizeChange = (pageSize: number) => {
  emit('page-size-change', pageSize)
}
</script>

<style scoped>
.product-list {
  min-height: 400px;
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 400px;
  text-align: center;
  padding: 48px 24px;
}

.loading-more {
  padding: 16px 0;
}

@media (max-width: 600px) {
  .empty-state {
    min-height: 300px;
    padding: 32px 16px;
  }

  .empty-state .v-icon {
    font-size: 80px !important;
  }

  .empty-state .text-h5 {
    font-size: 1.25rem !important;
  }
}
</style>