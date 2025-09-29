<template>
  <div class="product-grid">
    <!-- 网格视图控制 -->
    <div class="grid-controls mb-4">
      <v-row
        align="center"
        justify="space-between"
        no-gutters
      >
        <v-col cols="auto">
          <div class="text-body-1 font-weight-medium">
            共 {{ totalItems }} 件商品
            <span
              v-if="hasFilters"
              class="text-medium-emphasis"
            >
              (已筛选)
            </span>
          </div>
        </v-col>

        <v-col cols="auto">
          <div class="d-flex align-center gap-3">
            <!-- 排序选择 -->
            <v-select
              :model-value="sortBy"
              :items="sortOptions"
              label="排序方式"
              variant="outlined"
              density="compact"
              hide-details
              style="width: 140px"
              @update:model-value="$emit('sort-change', $event)"
            />

            <!-- 视图切换 -->
            <v-btn-toggle
              :model-value="viewMode"
              mandatory
              variant="outlined"
              density="compact"
              @update:model-value="$emit('view-mode-change', $event)"
            >
              <v-btn
                value="grid"
                icon="mdi-view-grid"
                size="small"
              >
                <v-tooltip
                  activator="parent"
                  location="bottom"
                >
                  网格视图
                </v-tooltip>
              </v-btn>
              <v-btn
                value="list"
                icon="mdi-view-list"
                size="small"
              >
                <v-tooltip
                  activator="parent"
                  location="bottom"
                >
                  列表视图
                </v-tooltip>
              </v-btn>
            </v-btn-toggle>
          </div>
        </v-col>
      </v-row>
    </div>

    <!-- 产品列表组件 -->
    <product-list
      :products="products"
      :loading="loading"
      :pagination="pagination"
      :error="error"
      :empty-message="emptyMessage"
      :empty-description="emptyDescription"
      :show-retry-button="showRetryButton"
      @product-click="$emit('product-click', $event)"
      @page-change="$emit('page-change', $event)"
      @page-size-change="$emit('page-size-change', $event)"
      @retry="$emit('retry')"
    />
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import type { ProductListItem, PaginationInfo, ProductSortOption } from '@/types'
import ProductList from './ProductList.vue'

interface Props {
  products: ProductListItem[]
  loading?: boolean
  pagination?: PaginationInfo | null
  error?: string | null
  sortBy?: string
  viewMode?: 'grid' | 'list'
  hasFilters?: boolean
  emptyMessage?: string
  emptyDescription?: string
  showRetryButton?: boolean
}

const props = withDefaults(defineProps<Props>(), {
  loading: false,
  pagination: null,
  error: null,
  sortBy: 'default',
  viewMode: 'grid',
  hasFilters: false,
  emptyMessage: '暂无产品',
  emptyDescription: '当前没有找到符合条件的产品，请尝试调整筛选条件',
  showRetryButton: false
})

const emit = defineEmits<{
  'product-click': [product: ProductListItem]
  'page-change': [page: number]
  'page-size-change': [pageSize: number]
  'sort-change': [sortBy: string]
  'view-mode-change': [viewMode: 'grid' | 'list']
  'retry': []
}>()

const totalItems = computed(() => {
  return props.pagination?.totalElements || 0
})

const sortOptions = computed((): Array<{ title: string; value: string }> => [
  { title: '默认排序', value: 'default' },
  { title: '价格升序', value: 'price-asc' },
  { title: '价格降序', value: 'price-desc' },
  { title: '名称排序', value: 'name-asc' },
  { title: '最新上架', value: 'created-desc' }
])
</script>

<style scoped>
.product-grid {
  width: 100%;
}

.grid-controls {
  border-bottom: 1px solid rgb(var(--v-border-color));
  padding-bottom: 16px;
}

.gap-3 {
  gap: 12px;
}

@media (max-width: 768px) {
  .grid-controls .v-row {
    flex-direction: column;
    gap: 16px;
  }

  .grid-controls .v-col {
    text-align: center;
  }

  .d-flex.align-center {
    justify-content: center;
  }
}

@media (max-width: 480px) {
  .d-flex.align-center {
    flex-direction: column;
    gap: 12px;
  }
}
</style>