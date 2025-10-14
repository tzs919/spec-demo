import axios from 'axios'

const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api'

export interface Product {
  id?: number
  name: string
  category: string
  price: number
  description?: string
  specifications?: string
  stockStatus: 'IN_STOCK' | 'OUT_OF_STOCK'
  stockQuantity: number
  supplierInfo?: string
  imageUrl?: string
  createdAt?: string
  updatedAt?: string
}

export interface ProductCreateRequest {
  name: string
  category: string
  price: number
  description?: string
  specifications?: string
  stockStatus: 'IN_STOCK' | 'OUT_OF_STOCK'
  stockQuantity: number
  supplierInfo?: string
}

export interface ValidationResult {
  available: boolean
  message: string
}

export interface UploadResult {
  imageUrl: string
  message: string
}

class ProductService {
  /**
   * 获取产品列表
   */
  async fetchProducts(params?: {
    page?: number
    size?: number
    category?: string
    stockStatus?: string
  }): Promise<Product[]> {
    try {
      const response = await axios.get(`${API_BASE_URL}/products`, { params })
      return response.data.content || response.data
    } catch (error) {
      console.error('获取产品列表失败:', error)
      throw error
    }
  }

  /**
   * 根据ID获取产品详情
   */
  async getProduct(id: number): Promise<Product> {
    try {
      const response = await axios.get(`${API_BASE_URL}/products/${id}`)
      return response.data
    } catch (error) {
      console.error(`获取产品详情失败 (ID: ${id}):`, error)
      throw error
    }
  }

  /**
   * 创建新产品
   */
  async createProduct(productData: ProductCreateRequest, imageFile?: File): Promise<Product> {
    try {
      const formData = new FormData()

      // 添加产品数据
      Object.keys(productData).forEach(key => {
        const value = (productData as any)[key]
        if (value !== null && value !== undefined) {
          formData.append(key, value.toString())
        }
      })

      // 添加图片文件
      if (imageFile) {
        formData.append('image', imageFile)
      }

      const response = await axios.post(`${API_BASE_URL}/products`, formData, {
        headers: {
          'Content-Type': 'multipart/form-data'
        }
      })

      return response.data
    } catch (error) {
      console.error('创建产品失败:', error)
      throw error
    }
  }

  /**
   * 验证产品名称是否可用
   */
  async validateProductName(name: string, excludeId?: number): Promise<ValidationResult> {
    try {
      const params: any = { name }
      if (excludeId) {
        params.excludeId = excludeId
      }

      const response = await axios.get(`${API_BASE_URL}/products/validate-name`, { params })
      return response.data
    } catch (error) {
      console.error('验证产品名称失败:', error)
      throw error
    }
  }

  /**
   * 上传产品图片
   */
  async uploadProductImage(file: File): Promise<UploadResult> {
    try {
      const formData = new FormData()
      formData.append('image', file)

      const response = await axios.post(`${API_BASE_URL}/products/upload-image`, formData, {
        headers: {
          'Content-Type': 'multipart/form-data'
        }
      })

      return response.data
    } catch (error) {
      console.error('上传图片失败:', error)
      throw error
    }
  }

  /**
   * 获取产品分类列表
   */
  async getCategories(): Promise<string[]> {
    try {
      const response = await axios.get(`${API_BASE_URL}/products/categories`)
      return response.data
    } catch (error) {
      console.error('获取产品分类失败:', error)
      throw error
    }
  }

  /**
   * 获取产品统计信息
   */
  async getProductStats(): Promise<any> {
    try {
      const response = await axios.get(`${API_BASE_URL}/products/stats`)
      return response.data
    } catch (error) {
      console.error('获取产品统计失败:', error)
      throw error
    }
  }
}

export const productService = new ProductService()

// 导出单个方法以保持兼容性
export const {
  fetchProducts,
  getProduct,
  createProduct,
  validateProductName,
  uploadProductImage,
  getCategories,
  getProductStats
} = productService