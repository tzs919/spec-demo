<template>
  <div
    v-if="hasFilters"
    class="filter-chips"
  >
    <div class="d-flex align-center flex-wrap gap-2">
      <span class="text-body-2 text-medium-emphasis me-2">
        筛选条件:
      </span>

      <v-chip
        v-if="filters.category"
        closable
        size="small"
        color="primary"
        variant="tonal"
        @click:close="clearFilter('category')"
      >
        <v-icon start>mdi-tag</v-icon>
        {{ filters.category }}
      </v-chip>

      <v-chip
        v-if="filters.stockStatus"
        closable
        size="small"
        color="success"
        variant="tonal"
        @click:close="clearFilter('stockStatus')"
      >
        <v-icon start>mdi-package-variant</v-icon>
        {{ getStockStatusLabel(filters.stockStatus) }}
      </v-chip>

      <v-chip
        v-if="hasPriceRange"
        closable
        size="small"
        color="warning"
        variant="tonal"
        @click:close="clearFilter('price')"
      >
        <v-icon start>mdi-currency-cny</v-icon>
        ¥{{ formatPrice(filters.priceMin || 0) }} - ¥{{ formatPrice(filters.priceMax || 999999) }}
      </v-chip>

      <v-chip
        v-if="searchQuery"
        closable
        size="small"
        color="info"
        variant="tonal"
        @click:close="clearFilter('search')"
      >
        <v-icon start>mdi-magnify</v-icon>
        "{{ searchQuery }}"
      </v-chip>

      <v-btn
        v-if="hasFilters"
        variant="text"
        size="small"
        color="error"
        @click="clearAllFilters"
      >
        <v-icon start>mdi-close-circle</v-icon>
        清除全部
      </v-btn>
    </div>

    <div class="filter-results mt-2">
      <span class="text-body-2 text-medium-emphasis">
        找到 {{ totalResults }} 个结果
        <template v-if="searchQuery || hasOtherFilters">
          (已筛选)
        </template>
      </span>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import type { ProductFilters, StockStatus } from '@/types'

interface Props {
  filters: ProductFilters
  searchQuery?: string
  totalResults?: number
}

const props = withDefaults(defineProps<Props>(), {
  searchQuery: '',
  totalResults: 0
})

const emit = defineEmits<{
  'clear-filter': [key: string]
  'clear-all': []
}>()

const hasFilters = computed(() => {
  return !!(
    props.filters.category ||
    props.filters.stockStatus ||
    hasPriceRange.value ||
    props.searchQuery
  )
})

const hasPriceRange = computed(() => {
  return !!(props.filters.priceMin || props.filters.priceMax)
})

const hasOtherFilters = computed(() => {
  return !!(
    props.filters.category ||
    props.filters.stockStatus ||
    hasPriceRange.value
  )
})

const getStockStatusLabel = (status: StockStatus) => {
  return status === 'IN_STOCK' ? '有库存' : '缺货'
}

const formatPrice = (price: number) => {
  return new Intl.NumberFormat('zh-CN', {
    minimumFractionDigits: 0,
    maximumFractionDigits: 0
  }).format(price)
}

const clearFilter = (key: string) => {
  emit('clear-filter', key)
}

const clearAllFilters = () => {
  emit('clear-all')
}
</script>

<style scoped>
.filter-chips {
  padding: 12px 0;
  border-bottom: 1px solid rgb(var(--v-border-color));
  margin-bottom: 16px;
}

.gap-2 {
  gap: 8px;
}

.filter-results {
  opacity: 0.8;
}

@media (max-width: 600px) {
  .filter-chips .d-flex {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
  }

  .filter-chips .d-flex > span {
    margin-right: 0;
    margin-bottom: 4px;
  }
}
</style>