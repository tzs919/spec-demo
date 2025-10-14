<template>
  <responsive-container>
    <div class="products-view">
      <!-- Page Header -->
      <div class="page-header mb-6">
        <div class="d-flex justify-space-between align-center mb-2">
          <h1 class="text-h3 font-weight-bold">
            产品列表
          </h1>
          <v-btn
            color="primary"
            size="large"
            @click="handleCreateProduct"
          >
            <v-icon start>mdi-plus</v-icon>
            创建新产品
          </v-btn>
        </div>
        <p class="text-body-1 text-medium-emphasis">
          浏览我们的全部产品，使用筛选和搜索功能快速找到您需要的商品
        </p>
      </div>

      <!-- Quick Filters -->
      <quick-filters
        :categories="categories"
        :selected-category="filters.category || ''"
        :selected-stock-status="filters.stockStatus || ''"
        :sort-by="sortBy"
        @category-change="handleCategoryChange"
        @stock-status-change="handleStockStatusChange"
        @sort-change="handleSortChange"
      />

      <!-- Filter Chips -->
      <filter-chips
        :filters="filters"
        :search-query="searchQuery"
        :total-results="totalProducts"
        @clear-filter="handleClearFilter"
        @clear-all="handleClearAllFilters"
      />

      <v-row>
        <!-- Sidebar Filters (Desktop) -->
        <v-col
          v-if="!isMobile"
          cols="12"
          md="3"
        >
          <product-filter
            :filters="filters"
            :categories="categories"
            :loading="loading"
            :price-min="0"
            :price-max="50000"
            :price-step="100"
            @update:filters="handleFiltersUpdate"
            @apply="handleApplyFilters"
            @clear="handleClearAllFilters"
          />
        </v-col>

        <!-- Main Content -->
        <v-col
          cols="12"
          :md="isMobile ? 12 : 9"
        >
          <!-- Mobile Filter Button -->
          <div
            v-if="isMobile"
            class="mobile-filter-controls mb-4"
          >
            <base-button
              variant="outlined"
              color="primary"
              @click="showMobileFilters = true"
            >
              <v-icon start>mdi-filter</v-icon>
              筛选条件
              <v-badge
                v-if="hasActiveFilters"
                :content="activeFiltersCount"
                color="error"
                inline
              />
            </base-button>
          </div>

          <!-- Products Grid -->
          <product-grid
            :products="products"
            :loading="loading"
            :pagination="pagination"
            :error="error"
            :sort-by="sortBy"
            :view-mode="viewMode"
            :has-filters="hasActiveFilters"
            :empty-message="emptyMessage"
            :empty-description="emptyDescription"
            :show-retry-button="!!error"
            @product-click="handleProductClick"
            @page-change="handlePageChange"
            @page-size-change="handlePageSizeChange"
            @sort-change="handleSortChange"
            @view-mode-change="handleViewModeChange"
            @retry="handleRetry"
          />
        </v-col>
      </v-row>

      <!-- Mobile Filter Dialog -->
      <v-dialog
        v-if="isMobile"
        v-model="showMobileFilters"
        fullscreen
        transition="dialog-bottom-transition"
      >
        <v-card>
          <v-toolbar
            color="primary"
            dark
          >
            <v-btn
              icon
              @click="showMobileFilters = false"
            >
              <v-icon>mdi-close</v-icon>
            </v-btn>
            <v-toolbar-title>筛选条件</v-toolbar-title>
            <v-spacer />
            <v-btn
              text
              @click="applyMobileFilters"
            >
              应用
            </v-btn>
          </v-toolbar>

          <v-card-text class="pa-4">
            <product-filter
              :filters="mobileFilters"
              :categories="categories"
              :loading="loading"
              :price-min="0"
              :price-max="50000"
              :price-step="100"
              @update:filters="mobileFilters = $event"
              @apply="applyMobileFilters"
              @clear="clearMobileFilters"
            />
          </v-card-text>
        </v-card>
      </v-dialog>
    </div>
  </responsive-container>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useProductsStore, useToastStore } from '@/stores'
import { useBreakpoints } from '@/composables'
import type { ProductFilters, ProductListItem, StockStatus } from '@/types'
import { BaseButton } from '@/components/base'
import { ResponsiveContainer } from '@/components/responsive'
import { ProductFilter, FilterChips, QuickFilters } from '@/components/filter'
import { ProductGrid } from '@/components/product'

const router = useRouter()
const route = useRoute()
const productsStore = useProductsStore()
const toastStore = useToastStore()
const { isMobile } = useBreakpoints()

// Local state
const sortBy = ref('default')
const viewMode = ref<'grid' | 'list'>('grid')
const showMobileFilters = ref(false)
const mobileFilters = ref<ProductFilters>({})

// Store state
const products = computed(() => productsStore.products)
const categories = computed(() => productsStore.categories)
const loading = computed(() => productsStore.loading)
const error = computed(() => productsStore.error)
const pagination = computed(() => productsStore.pagination)
const filters = computed(() => productsStore.filters)
const searchQuery = computed(() => productsStore.searchQuery)
const totalProducts = computed(() => productsStore.totalProducts)
const hasActiveFilters = computed(() => productsStore.hasActiveFilters)

const activeFiltersCount = computed(() => {
  let count = 0
  if (filters.value.category) count++
  if (filters.value.stockStatus) count++
  if (filters.value.priceMin || filters.value.priceMax) count++
  if (searchQuery.value) count++
  return count
})

const emptyMessage = computed(() => {
  if (hasActiveFilters.value) {
    return '没有找到符合条件的产品'
  }
  return '暂无产品'
})

const emptyDescription = computed(() => {
  if (hasActiveFilters.value) {
    return '请尝试调整筛选条件或清除所有筛选器'
  }
  return '当前没有可用的产品，请稍后再试'
})

// Event handlers
const handleCreateProduct = () => {
  router.push('/products/create')
}

const handleProductClick = (product: ProductListItem) => {
  router.push(`/products/${product.id}`)
}

const handlePageChange = (page: number) => {
  productsStore.changePage(page)
}

const handlePageSizeChange = (size: number) => {
  productsStore.changePageSize(size)
}

const handleSortChange = (newSortBy: string) => {
  sortBy.value = newSortBy
  // TODO: Implement sorting in API
}

const handleViewModeChange = (newViewMode: 'grid' | 'list') => {
  viewMode.value = newViewMode
  localStorage.setItem('product-view-mode', newViewMode)
}

const handleCategoryChange = (category: string) => {
  const newFilters = { ...filters.value, category: category || undefined, page: 0 }
  productsStore.applyFilters(newFilters)
  updateRouteQuery(newFilters)
}

const handleStockStatusChange = (stockStatus: StockStatus | '') => {
  const newFilters = { ...filters.value, stockStatus: stockStatus || undefined, page: 0 }
  productsStore.applyFilters(newFilters)
  updateRouteQuery(newFilters)
}

const handleFiltersUpdate = (newFilters: ProductFilters) => {
  // This handles real-time filter updates (for preview)
  if (isMobile.value) {
    mobileFilters.value = newFilters
  }
}

const handleApplyFilters = (newFilters: ProductFilters) => {
  const filtersWithPage = { ...newFilters, page: 0 }
  productsStore.applyFilters(filtersWithPage)
  updateRouteQuery(filtersWithPage)
}

const handleClearFilter = (key: string) => {
  const newFilters = { ...filters.value }

  switch (key) {
    case 'category':
      delete newFilters.category
      break
    case 'stockStatus':
      delete newFilters.stockStatus
      break
    case 'price':
      delete newFilters.priceMin
      delete newFilters.priceMax
      break
    case 'search':
      productsStore.setSearchQuery('')
      break
  }

  newFilters.page = 0
  productsStore.applyFilters(newFilters)
  updateRouteQuery(newFilters)
}

const handleClearAllFilters = () => {
  productsStore.clearFilters()
  sortBy.value = 'default'
  updateRouteQuery({})
}

const handleRetry = () => {
  productsStore.refreshProducts()
}

// Mobile filter handlers
const applyMobileFilters = () => {
  const filtersWithPage = { ...mobileFilters.value, page: 0 }
  productsStore.applyFilters(filtersWithPage)
  updateRouteQuery(filtersWithPage)
  showMobileFilters.value = false
}

const clearMobileFilters = () => {
  mobileFilters.value = {}
  productsStore.clearFilters()
  updateRouteQuery({})
  showMobileFilters.value = false
}

// Utility functions
const updateRouteQuery = (newFilters: ProductFilters) => {
  const query: Record<string, string> = {}

  if (newFilters.category) query.category = newFilters.category
  if (newFilters.stockStatus) query.stockStatus = newFilters.stockStatus
  if (newFilters.priceMin) query.priceMin = newFilters.priceMin.toString()
  if (newFilters.priceMax) query.priceMax = newFilters.priceMax.toString()
  if (newFilters.page && newFilters.page > 0) query.page = (newFilters.page + 1).toString()
  if (newFilters.size && newFilters.size !== 20) query.size = newFilters.size.toString()
  if (searchQuery.value) query.search = searchQuery.value

  router.replace({ query })
}

const loadFromRouteQuery = () => {
  const query = route.query
  const routeFilters: ProductFilters = {}

  if (query.category && typeof query.category === 'string') {
    routeFilters.category = query.category
  }
  if (query.stockStatus && typeof query.stockStatus === 'string') {
    routeFilters.stockStatus = query.stockStatus as StockStatus
  }
  if (query.priceMin && typeof query.priceMin === 'string') {
    const priceMin = parseInt(query.priceMin)
    if (!isNaN(priceMin)) routeFilters.priceMin = priceMin
  }
  if (query.priceMax && typeof query.priceMax === 'string') {
    const priceMax = parseInt(query.priceMax)
    if (!isNaN(priceMax)) routeFilters.priceMax = priceMax
  }
  if (query.page && typeof query.page === 'string') {
    const page = parseInt(query.page) - 1
    if (!isNaN(page) && page >= 0) routeFilters.page = page
  }
  if (query.size && typeof query.size === 'string') {
    const size = parseInt(query.size)
    if (!isNaN(size) && size > 0) routeFilters.size = size
  }
  if (query.search && typeof query.search === 'string') {
    productsStore.setSearchQuery(query.search)
  }

  return routeFilters
}

// Lifecycle
onMounted(async () => {
  try {
    // Load saved view mode
    const savedViewMode = localStorage.getItem('product-view-mode')
    if (savedViewMode === 'list' || savedViewMode === 'grid') {
      viewMode.value = savedViewMode
    }

    // Load categories
    await productsStore.fetchCategories()

    // Load filters from route and fetch products
    const routeFilters = loadFromRouteQuery()
    mobileFilters.value = { ...routeFilters }

    await productsStore.fetchProducts(routeFilters)
  } catch (err) {
    toastStore.error('加载失败', '无法加载产品数据，请检查网络连接')
  }
})

// Watch for route changes
watch(
  () => route.query,
  () => {
    const routeFilters = loadFromRouteQuery()
    if (JSON.stringify(routeFilters) !== JSON.stringify(filters.value)) {
      productsStore.fetchProducts(routeFilters)
    }
  }
)
</script>

<style scoped>
.products-view {
  min-height: 80vh;
}

.page-header {
  border-bottom: 1px solid rgb(var(--v-border-color));
  padding-bottom: 24px;
}

.mobile-filter-controls {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

@media (max-width: 768px) {
  .page-header {
    padding-bottom: 16px;
  }

  .page-header .text-h3 {
    font-size: 1.5rem !important;
  }
}
</style>