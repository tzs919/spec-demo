import type { App } from 'vue'

// Base Components
import {
  BaseCard,
  BaseButton,
  BaseInput,
  BasePagination,
  BaseLoading
} from '@/components/base'

// Layout Components
import {
  AppLayout,
  AppHeader,
  AppFooter,
  AppToastContainer
} from '@/components/layout'

// Responsive Components
import {
  ResponsiveContainer,
  ResponsiveGrid
} from '@/components/responsive'

// Product Components
import {
  ProductCard,
  ProductList,
  ProductGrid,
  ProductDetail
} from '@/components/product'

// Filter Components
import {
  ProductFilter,
  FilterChips,
  QuickFilters
} from '@/components/filter'

// Global component registration
export function installGlobalComponents(app: App) {
  // Base Components - frequently used, so globally registered
  app.component('BaseCard', BaseCard)
  app.component('BaseButton', BaseButton)
  app.component('BaseInput', BaseInput)
  app.component('BasePagination', BasePagination)
  app.component('BaseLoading', BaseLoading)

  // Layout Components - used in main layout
  app.component('AppLayout', AppLayout)
  app.component('AppHeader', AppHeader)
  app.component('AppFooter', AppFooter)
  app.component('AppToastContainer', AppToastContainer)

  // Responsive Components - frequently used
  app.component('ResponsiveContainer', ResponsiveContainer)
  app.component('ResponsiveGrid', ResponsiveGrid)

  // Product Components - core functionality
  app.component('ProductCard', ProductCard)
  app.component('ProductList', ProductList)
  app.component('ProductGrid', ProductGrid)
  app.component('ProductDetail', ProductDetail)

  // Filter Components - core functionality
  app.component('ProductFilter', ProductFilter)
  app.component('FilterChips', FilterChips)
  app.component('QuickFilters', QuickFilters)
}

// Component library for on-demand importing
export const ComponentLibrary = {
  // Base
  BaseCard,
  BaseButton,
  BaseInput,
  BasePagination,
  BaseLoading,

  // Layout
  AppLayout,
  AppHeader,
  AppFooter,
  AppToastContainer,

  // Responsive
  ResponsiveContainer,
  ResponsiveGrid,

  // Product
  ProductCard,
  ProductList,
  ProductGrid,
  ProductDetail,

  // Filter
  ProductFilter,
  FilterChips,
  QuickFilters
}

export default installGlobalComponents