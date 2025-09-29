<template>
  <base-card
    title="筛选条件"
    class="product-filter"
  >
    <v-form @submit.prevent="applyFilters">
      <!-- 分类筛选 -->
      <div class="filter-section mb-4">
        <v-label class="text-subtitle-2 font-weight-bold mb-2">
          产品分类
        </v-label>
        <v-select
          v-model="localFilters.category"
          :items="categoryOptions"
          label="选择分类"
          variant="outlined"
          density="compact"
          clearable
          hide-details
          @update:model-value="handleFilterChange"
        >
          <template #prepend-inner>
            <v-icon>mdi-tag</v-icon>
          </template>
        </v-select>
      </div>

      <!-- 库存状态筛选 -->
      <div class="filter-section mb-4">
        <v-label class="text-subtitle-2 font-weight-bold mb-2">
          库存状态
        </v-label>
        <v-select
          v-model="localFilters.stockStatus"
          :items="stockStatusOptions"
          label="选择库存状态"
          variant="outlined"
          density="compact"
          clearable
          hide-details
          @update:model-value="handleFilterChange"
        >
          <template #prepend-inner>
            <v-icon>mdi-package-variant</v-icon>
          </template>
        </v-select>
      </div>

      <!-- 价格范围筛选 -->
      <div class="filter-section mb-4">
        <v-label class="text-subtitle-2 font-weight-bold mb-3">
          价格范围
        </v-label>
        <v-range-slider
          v-model="priceRange"
          :min="priceMin"
          :max="priceMax"
          :step="priceStep"
          color="primary"
          track-color="grey-lighten-3"
          thumb-label
          hide-details
          @end="handlePriceRangeChange"
        >
          <template #thumb-label="{ modelValue }">
            ¥{{ formatPrice(modelValue) }}
          </template>
        </v-range-slider>
        <div class="d-flex justify-space-between text-body-2 text-medium-emphasis mt-2">
          <span>¥{{ formatPrice(priceRange[0]) }}</span>
          <span>¥{{ formatPrice(priceRange[1]) }}</span>
        </div>
      </div>

      <!-- 操作按钮 -->
      <div class="filter-actions">
        <v-row>
          <v-col cols="6">
            <base-button
              block
              variant="outlined"
              color="secondary"
              @click="clearFilters"
            >
              清除筛选
            </base-button>
          </v-col>
          <v-col cols="6">
            <base-button
              block
              color="primary"
              :loading="loading"
              @click="applyFilters"
            >
              应用筛选
            </base-button>
          </v-col>
        </v-row>
      </div>

      <!-- 活跃筛选条件显示 -->
      <div
        v-if="hasActiveFilters"
        class="active-filters mt-4"
      >
        <v-label class="text-subtitle-2 font-weight-bold mb-2">
          当前筛选
        </v-label>
        <div class="d-flex flex-wrap gap-2">
          <v-chip
            v-if="localFilters.category"
            closable
            size="small"
            color="primary"
            variant="tonal"
            @click:close="clearCategory"
          >
            分类: {{ localFilters.category }}
          </v-chip>
          <v-chip
            v-if="localFilters.stockStatus"
            closable
            size="small"
            color="success"
            variant="tonal"
            @click:close="clearStockStatus"
          >
            状态: {{ getStockStatusLabel(localFilters.stockStatus) }}
          </v-chip>
          <v-chip
            v-if="isPriceRangeActive"
            closable
            size="small"
            color="warning"
            variant="tonal"
            @click:close="clearPriceRange"
          >
            价格: ¥{{ formatPrice(priceRange[0]) }} - ¥{{ formatPrice(priceRange[1]) }}
          </v-chip>
        </div>
      </div>
    </v-form>
  </base-card>
</template>

<script setup lang="ts">
import { ref, computed, watch, onMounted } from 'vue'
import type { ProductFilters, StockStatus } from '@/types'
import { BaseCard, BaseButton } from '@/components/base'

interface Props {
  filters: ProductFilters
  categories?: string[]
  loading?: boolean
  priceMin?: number
  priceMax?: number
  priceStep?: number
}

const props = withDefaults(defineProps<Props>(), {
  categories: () => [],
  loading: false,
  priceMin: 0,
  priceMax: 50000,
  priceStep: 100
})

const emit = defineEmits<{
  'update:filters': [filters: ProductFilters]
  'apply': [filters: ProductFilters]
  'clear': []
}>()

const localFilters = ref<ProductFilters>({ ...props.filters })
const priceRange = ref<[number, number]>([props.priceMin, props.priceMax])

const categoryOptions = computed(() => [
  { title: '全部分类', value: null },
  ...props.categories.map(category => ({
    title: category,
    value: category
  }))
])

const stockStatusOptions = computed(() => [
  { title: '全部状态', value: null },
  { title: '有库存', value: 'IN_STOCK' },
  { title: '缺货', value: 'OUT_OF_STOCK' }
])

const hasActiveFilters = computed(() => {
  return !!(
    localFilters.value.category ||
    localFilters.value.stockStatus ||
    isPriceRangeActive.value
  )
})

const isPriceRangeActive = computed(() => {
  return priceRange.value[0] > props.priceMin || priceRange.value[1] < props.priceMax
})

const formatPrice = (price: number) => {
  return new Intl.NumberFormat('zh-CN', {
    minimumFractionDigits: 0,
    maximumFractionDigits: 0
  }).format(price)
}

const getStockStatusLabel = (status: StockStatus) => {
  return status === 'IN_STOCK' ? '有库存' : '缺货'
}

const handleFilterChange = () => {
  emit('update:filters', { ...localFilters.value })
}

const handlePriceRangeChange = () => {
  const updatedFilters = {
    ...localFilters.value,
    priceMin: priceRange.value[0] > props.priceMin ? priceRange.value[0] : undefined,
    priceMax: priceRange.value[1] < props.priceMax ? priceRange.value[1] : undefined
  }
  localFilters.value = updatedFilters
  emit('update:filters', updatedFilters)
}

const applyFilters = () => {
  emit('apply', { ...localFilters.value })
}

const clearFilters = () => {
  localFilters.value = {}
  priceRange.value = [props.priceMin, props.priceMax]
  emit('clear')
  emit('update:filters', {})
}

const clearCategory = () => {
  localFilters.value.category = undefined
  handleFilterChange()
}

const clearStockStatus = () => {
  localFilters.value.stockStatus = undefined
  handleFilterChange()
}

const clearPriceRange = () => {
  priceRange.value = [props.priceMin, props.priceMax]
  localFilters.value.priceMin = undefined
  localFilters.value.priceMax = undefined
  handleFilterChange()
}

// 监听外部筛选条件变化
watch(
  () => props.filters,
  (newFilters) => {
    localFilters.value = { ...newFilters }
    if (newFilters.priceMin !== undefined || newFilters.priceMax !== undefined) {
      priceRange.value = [
        newFilters.priceMin || props.priceMin,
        newFilters.priceMax || props.priceMax
      ]
    }
  },
  { deep: true }
)

onMounted(() => {
  // 初始化价格范围
  if (props.filters.priceMin !== undefined || props.filters.priceMax !== undefined) {
    priceRange.value = [
      props.filters.priceMin || props.priceMin,
      props.filters.priceMax || props.priceMax
    ]
  }
})
</script>

<style scoped>
.product-filter {
  position: sticky;
  top: 24px;
}

.filter-section {
  border-bottom: 1px solid rgb(var(--v-border-color));
  padding-bottom: 16px;
}

.filter-section:last-of-type {
  border-bottom: none;
  margin-bottom: 24px;
}

.filter-actions {
  border-top: 1px solid rgb(var(--v-border-color));
  padding-top: 16px;
}

.active-filters {
  border-top: 1px solid rgb(var(--v-border-color));
  padding-top: 16px;
}

.gap-2 {
  gap: 8px;
}

@media (max-width: 768px) {
  .product-filter {
    position: static;
    margin-bottom: 24px;
  }
}
</style>