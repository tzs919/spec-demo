import { apiClient } from './client'
import type {
  Product,
  ProductListItem,
  ApiResponse,
  ProductFilters,
  ProductFilterOptions
} from '@/types'

const API_ENDPOINTS = {
  PRODUCTS: '/api/products',
  PRODUCT_DETAIL: (id: number) => `/api/products/${id}`,
  CATEGORIES: '/api/products/categories'
} as const

export class ProductsApi {
  /**
   * 获取产品列表（分页）
   */
  static async getProducts(filters: ProductFilters = {}): Promise<ApiResponse<ProductListItem>> {
    const params = {
      page: filters.page || 0,
      size: filters.size || 20,
      ...(filters.category && { category: filters.category }),
      ...(filters.stockStatus && { stockStatus: filters.stockStatus })
    }

    return apiClient.get<ApiResponse<ProductListItem>>(API_ENDPOINTS.PRODUCTS, params)
  }

  /**
   * 获取产品详情
   */
  static async getProductById(id: number): Promise<Product> {
    return apiClient.get<Product>(API_ENDPOINTS.PRODUCT_DETAIL(id))
  }

  /**
   * 获取所有产品分类
   */
  static async getCategories(): Promise<string[]> {
    return apiClient.get<string[]>(API_ENDPOINTS.CATEGORIES)
  }

  /**
   * 获取筛选选项（分类和库存状态）
   */
  static async getFilterOptions(): Promise<ProductFilterOptions> {
    const categories = await this.getCategories()

    return {
      categories,
      stockStatuses: ['IN_STOCK', 'OUT_OF_STOCK']
    }
  }

  /**
   * 搜索产品（预留接口，当前通过分类筛选实现）
   */
  static async searchProducts(
    query: string,
    filters: ProductFilters = {}
  ): Promise<ApiResponse<ProductListItem>> {
    // 暂时通过分类筛选实现，后续可扩展为全文搜索
    return this.getProducts(filters)
  }
}

// 导出单例方法
export const productsApi = ProductsApi