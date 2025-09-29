<template>
  <div class="quick-filters">
    <div class="d-flex align-center flex-wrap gap-2">
      <span class="text-body-2 font-weight-medium me-2">
        快速筛选:
      </span>

      <!-- 分类快速筛选 -->
      <div class="filter-group">
        <v-chip-group
          :model-value="selectedCategory"
          selected-class="text-primary"
          mandatory
          @update:model-value="handleCategoryChange"
        >
          <v-chip
            value=""
            size="small"
            variant="outlined"
          >
            全部
          </v-chip>
          <v-chip
            v-for="category in categories"
            :key="category"
            :value="category"
            size="small"
            variant="outlined"
          >
            {{ category }}
          </v-chip>
        </v-chip-group>
      </div>

      <v-divider
        vertical
        class="mx-2"
      />

      <!-- 库存状态快速筛选 -->
      <div class="filter-group">
        <v-chip-group
          :model-value="selectedStockStatus"
          selected-class="text-success"
          @update:model-value="handleStockStatusChange"
        >
          <v-chip
            value=""
            size="small"
            variant="outlined"
            prepend-icon="mdi-all-inclusive"
          >
            全部库存
          </v-chip>
          <v-chip
            value="IN_STOCK"
            size="small"
            variant="outlined"
            prepend-icon="mdi-check-circle"
          >
            有库存
          </v-chip>
          <v-chip
            value="OUT_OF_STOCK"
            size="small"
            variant="outlined"
            prepend-icon="mdi-alert-circle"
          >
            缺货
          </v-chip>
        </v-chip-group>
      </div>

      <v-spacer />

      <!-- 排序选择 -->
      <div class="sort-controls">
        <v-select
          :model-value="sortBy"
          :items="sortOptions"
          label="排序"
          variant="outlined"
          density="compact"
          hide-details
          style="min-width: 120px"
          @update:model-value="handleSortChange"
        >
          <template #prepend-inner>
            <v-icon size="small">mdi-sort</v-icon>
          </template>
        </v-select>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import type { StockStatus } from '@/types'

interface Props {
  categories: string[]
  selectedCategory?: string
  selectedStockStatus?: StockStatus | ''
  sortBy?: string
}

const props = withDefaults(defineProps<Props>(), {
  selectedCategory: '',
  selectedStockStatus: '',
  sortBy: 'default'
})

const emit = defineEmits<{
  'category-change': [category: string]
  'stock-status-change': [stockStatus: StockStatus | '']
  'sort-change': [sortBy: string]
}>()

const sortOptions = computed(() => [
  { title: '默认排序', value: 'default' },
  { title: '价格升序', value: 'price-asc' },
  { title: '价格降序', value: 'price-desc' },
  { title: '名称排序', value: 'name-asc' },
  { title: '最新上架', value: 'created-desc' }
])

const handleCategoryChange = (category: string) => {
  emit('category-change', category || '')
}

const handleStockStatusChange = (stockStatus: string) => {
  emit('stock-status-change', (stockStatus as StockStatus) || '')
}

const handleSortChange = (sortBy: string) => {
  emit('sort-change', sortBy)
}
</script>

<style scoped>
.quick-filters {
  background: rgb(var(--v-theme-surface-variant));
  border-radius: 8px;
  padding: 12px 16px;
  margin-bottom: 16px;
  border: 1px solid rgb(var(--v-border-color));
}

.filter-group {
  display: flex;
  align-items: center;
}

.gap-2 {
  gap: 8px;
}

.sort-controls {
  min-width: 140px;
}

@media (max-width: 1024px) {
  .quick-filters .d-flex {
    flex-direction: column;
    align-items: flex-start;
    gap: 16px;
  }

  .quick-filters .v-spacer {
    display: none;
  }

  .sort-controls {
    align-self: stretch;
    min-width: auto;
  }
}

@media (max-width: 768px) {
  .quick-filters {
    padding: 8px 12px;
  }

  .filter-group .v-chip-group {
    flex-wrap: wrap;
  }

  .v-divider {
    display: none;
  }
}
</style>