import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { productsApi } from '@/api'
import {
  createProduct as apiCreateProduct,
  validateProductName as apiValidateProductName,
  uploadProductImage as apiUploadProductImage
} from '@/services/productService'
import type {
  Product,
  ProductListItem,
  ApiResponse,
  ProductFilters,
  PaginationInfo,
  ApiError
} from '@/types'

export const useProductsStore = defineStore('products', () => {
  // State
  const products = ref<ProductListItem[]>([])
  const currentProduct = ref<Product | null>(null)
  const categories = ref<string[]>([])
  const loading = ref(false)
  const error = ref<string | null>(null)
  const pagination = ref<PaginationInfo | null>(null)
  const filters = ref<ProductFilters>({})
  const searchQuery = ref('')

  // Getters
  const hasProducts = computed(() => products.value.length > 0)
  const hasError = computed(() => !!error.value)
  const isLoading = computed(() => loading.value)
  const totalProducts = computed(() => pagination.value?.totalElements || 0)
  const hasNextPage = computed(() => pagination.value && !pagination.value.last)
  const hasPreviousPage = computed(() => pagination.value && !pagination.value.first)
  const currentPage = computed(() => (pagination.value?.number || 0) + 1)
  const totalPages = computed(() => pagination.value?.totalPages || 0)

  const hasActiveFilters = computed(() => {
    return !!(
      filters.value.category ||
      filters.value.stockStatus ||
      filters.value.priceMin ||
      filters.value.priceMax ||
      searchQuery.value
    )
  })

  // Actions
  const setLoading = (isLoading: boolean) => {
    loading.value = isLoading
  }

  const setError = (errorMessage: string | null) => {
    error.value = errorMessage
  }

  const clearError = () => {
    error.value = null
  }

  const setProducts = (newProducts: ProductListItem[]) => {
    products.value = newProducts
  }

  const addProducts = (newProducts: ProductListItem[]) => {
    products.value.push(...newProducts)
  }

  const setPagination = (paginationInfo: PaginationInfo) => {
    pagination.value = paginationInfo
  }

  const setFilters = (newFilters: ProductFilters) => {
    filters.value = { ...newFilters }
  }

  const updateFilter = (key: keyof ProductFilters, value: any) => {
    filters.value = { ...filters.value, [key]: value }
  }

  const clearFilters = () => {
    filters.value = {}
    searchQuery.value = ''
  }

  const setSearchQuery = (query: string) => {
    searchQuery.value = query
  }

  const setCurrentProduct = (product: Product | null) => {
    currentProduct.value = product
  }

  const setCategories = (newCategories: string[]) => {
    categories.value = newCategories
  }

  // API Actions
  const fetchProducts = async (params: ProductFilters = {}) => {
    try {
      setLoading(true)
      clearError()

      const mergedParams = { ...filters.value, ...params }
      const response: ApiResponse<ProductListItem> = await productsApi.getProducts(mergedParams)

      setProducts(response.content)
      setPagination({
        page: response.number + 1,
        size: response.size,
        totalElements: response.totalElements,
        totalPages: response.totalPages,
        first: response.first,
        last: response.last
      })

      setFilters(mergedParams)
    } catch (err) {
      const errorMessage = err instanceof Error ? err.message : '获取产品列表失败'
      setError(errorMessage)
      setProducts([])
      setPagination(null)
    } finally {
      setLoading(false)
    }
  }

  const loadMoreProducts = async () => {
    if (!hasNextPage.value || loading.value) return

    try {
      setLoading(true)
      clearError()

      const nextPage = currentPage.value
      const params = { ...filters.value, page: nextPage }
      const response: ApiResponse<ProductListItem> = await productsApi.getProducts(params)

      addProducts(response.content)
      setPagination({
        page: response.number + 1,
        size: response.size,
        totalElements: response.totalElements,
        totalPages: response.totalPages,
        first: response.first,
        last: response.last
      })
    } catch (err) {
      const errorMessage = err instanceof Error ? err.message : '加载更多产品失败'
      setError(errorMessage)
    } finally {
      setLoading(false)
    }
  }

  const fetchProductById = async (id: number) => {
    try {
      setLoading(true)
      clearError()

      const product = await productsApi.getProductById(id)
      setCurrentProduct(product)
      return product
    } catch (err) {
      const errorMessage = err instanceof Error ? err.message : '获取产品详情失败'
      setError(errorMessage)
      setCurrentProduct(null)
      throw err
    } finally {
      setLoading(false)
    }
  }

  const fetchCategories = async () => {
    try {
      const categoriesList = await productsApi.getCategories()
      setCategories(categoriesList)
      return categoriesList
    } catch (err) {
      const errorMessage = err instanceof Error ? err.message : '获取分类列表失败'
      setError(errorMessage)
      setCategories([])
      throw err
    }
  }

  const searchProducts = async (query: string, params: ProductFilters = {}) => {
    setSearchQuery(query)
    const searchParams = { ...params, search: query, page: 0 }
    return fetchProducts(searchParams)
  }

  const changePage = async (page: number) => {
    const params = { ...filters.value, page: page - 1 }
    return fetchProducts(params)
  }

  const changePageSize = async (size: number) => {
    const params = { ...filters.value, size, page: 0 }
    return fetchProducts(params)
  }

  const applyFilters = async (newFilters: ProductFilters) => {
    const params = { ...newFilters, page: 0 }
    return fetchProducts(params)
  }

  const refreshProducts = async () => {
    const params = { ...filters.value, page: 0 }
    return fetchProducts(params)
  }

  const resetStore = () => {
    products.value = []
    currentProduct.value = null
    categories.value = []
    loading.value = false
    error.value = null
    pagination.value = null
    filters.value = {}
    searchQuery.value = ''
  }

  // Product creation actions
  const createProduct = async (productData: any, imageFile?: File) => {
    try {
      setLoading(true)
      clearError()

      const newProduct = await apiCreateProduct(productData, imageFile)

      // Add new product to the list
      products.value.unshift(newProduct as ProductListItem)

      // Update pagination count
      if (pagination.value) {
        pagination.value.totalElements += 1
      }

      return newProduct
    } catch (err: any) {
      const errorMessage = err.response?.data?.message || err.message || '创建产品失败'
      setError(errorMessage)
      throw err
    } finally {
      setLoading(false)
    }
  }

  const validateProductName = async (name: string, excludeId?: number) => {
    try {
      const result = await apiValidateProductName(name, excludeId)
      return result
    } catch (err) {
      console.error('验证产品名称失败:', err)
      throw err
    }
  }

  const uploadProductImage = async (file: File) => {
    try {
      const result = await apiUploadProductImage(file)
      return result
    } catch (err) {
      console.error('上传图片失败:', err)
      throw err
    }
  }

  const getProductById = (id: number) => {
    return products.value.find(p => p.id === id)
  }

  const getProductsByCategory = (category: string) => {
    return products.value.filter(p => p.category === category)
  }

  return {
    // State
    products,
    currentProduct,
    categories,
    loading,
    error,
    pagination,
    filters,
    searchQuery,

    // Getters
    hasProducts,
    hasError,
    isLoading,
    totalProducts,
    hasNextPage,
    hasPreviousPage,
    currentPage,
    totalPages,
    hasActiveFilters,

    // Actions
    setLoading,
    setError,
    clearError,
    setProducts,
    addProducts,
    setPagination,
    setFilters,
    updateFilter,
    clearFilters,
    setSearchQuery,
    setCurrentProduct,
    setCategories,

    // API Actions
    fetchProducts,
    loadMoreProducts,
    fetchProductById,
    fetchCategories,
    searchProducts,
    changePage,
    changePageSize,
    applyFilters,
    refreshProducts,
    resetStore,

    // Product creation actions
    createProduct,
    validateProductName,
    uploadProductImage,
    getProductById,
    getProductsByCategory
  }
})