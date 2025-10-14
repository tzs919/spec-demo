import type { StockStatus } from './product'

export interface ApiResponse<T> {
  content: T[]
  totalElements: number
  totalPages: number
  size: number
  number: number
  first: boolean
  last: boolean
}

export interface ErrorResponse {
  timestamp: string
  status: number
  error: string
  message: string
  path: string
}

export interface ProductFilters {
  category?: string
  stockStatus?: StockStatus
  priceMin?: number
  priceMax?: number
  page?: number
  size?: number
}

export interface PaginationParams {
  page: number
  size: number
}

export interface ApiClient {
  get<T>(url: string, params?: Record<string, any>): Promise<T>
  post<T>(url: string, data?: any): Promise<T>
  put<T>(url: string, data?: any): Promise<T>
  delete<T>(url: string): Promise<T>
}

export interface ApiError extends Error {
  status: number
  response: ErrorResponse
}