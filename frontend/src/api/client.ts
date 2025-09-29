import type { ApiClient, ApiError, ErrorResponse } from '@/types'

const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080'

class HttpClient implements ApiClient {
  private baseURL: string

  constructor(baseURL: string = API_BASE_URL) {
    this.baseURL = baseURL
  }

  private async request<T>(
    url: string,
    options: RequestInit = {}
  ): Promise<T> {
    const fullUrl = `${this.baseURL}${url}`

    const config: RequestInit = {
      headers: {
        'Content-Type': 'application/json',
        'Accept': 'application/json',
        ...options.headers,
      },
      ...options,
    }

    try {
      const response = await fetch(fullUrl, config)

      if (!response.ok) {
        const errorData: ErrorResponse = await response.json().catch(() => ({
          timestamp: new Date().toISOString(),
          status: response.status,
          error: response.statusText,
          message: `HTTP ${response.status}: ${response.statusText}`,
          path: url
        }))

        const error = new Error(errorData.message) as ApiError
        error.status = response.status
        error.response = errorData
        throw error
      }

      const contentType = response.headers.get('content-type')
      if (contentType && contentType.includes('application/json')) {
        return await response.json()
      }

      return await response.text() as T
    } catch (error) {
      if (error instanceof TypeError) {
        // 网络错误
        const networkError = new Error('网络连接失败，请检查网络设置') as ApiError
        networkError.status = 0
        networkError.response = {
          timestamp: new Date().toISOString(),
          status: 0,
          error: 'Network Error',
          message: '网络连接失败，请检查网络设置',
          path: url
        }
        throw networkError
      }
      throw error
    }
  }

  async get<T>(url: string, params?: Record<string, any>): Promise<T> {
    const searchParams = new URLSearchParams()

    if (params) {
      Object.entries(params).forEach(([key, value]) => {
        if (value !== undefined && value !== null && value !== '') {
          searchParams.append(key, String(value))
        }
      })
    }

    const queryString = searchParams.toString()
    const fullUrl = queryString ? `${url}?${queryString}` : url

    return this.request<T>(fullUrl, { method: 'GET' })
  }

  async post<T>(url: string, data?: any): Promise<T> {
    return this.request<T>(url, {
      method: 'POST',
      body: data ? JSON.stringify(data) : undefined,
    })
  }

  async put<T>(url: string, data?: any): Promise<T> {
    return this.request<T>(url, {
      method: 'PUT',
      body: data ? JSON.stringify(data) : undefined,
    })
  }

  async delete<T>(url: string): Promise<T> {
    return this.request<T>(url, { method: 'DELETE' })
  }
}

export const apiClient = new HttpClient()
export { HttpClient }