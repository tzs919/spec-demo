export type StockStatus = 'IN_STOCK' | 'OUT_OF_STOCK'

export interface ProductSpecifications {
  brand?: string
  model?: string
  storage?: string
  color?: string
  warranty?: string
  [key: string]: string | undefined
}

export interface Product {
  id: number
  name: string
  category: string
  price: number
  stockStatus: StockStatus
  description?: string
  specifications?: ProductSpecifications
  imageUrl?: string
  stockQuantity: number
  supplierInfo?: string
  createdAt: string
  updatedAt: string
}

export interface ProductListItem {
  id: number
  name: string
  category: string
  price: number
  stockStatus: StockStatus
  imageUrl?: string
}

export interface ProductCategory {
  name: string
  count: number
}

export interface ProductFilterOptions {
  categories: string[]
  stockStatuses: StockStatus[]
}

export interface ProductSearchParams {
  category?: string
  stockStatus?: StockStatus
  page: number
  size: number
}

export interface ProductSortOption {
  value: string
  label: string
  field: keyof Product
  direction: 'asc' | 'desc'
}