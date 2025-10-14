import { describe, it, expect, beforeEach, vi } from 'vitest'
import { setActivePinia, createPinia } from 'pinia'
import { useProductsStore } from '@/stores/products'
import * as productService from '@/services/productService'

vi.mock('@/services/productService')

describe('Products Store', () => {
  let store: any

  beforeEach(() => {
    setActivePinia(createPinia())
    store = useProductsStore()
  })

  it('initializes with empty products list', () => {
    expect(store.products).toEqual([])
    expect(store.loading).toBe(false)
    expect(store.error).toBe(null)
  })

  it('creates a new product successfully', async () => {
    const newProduct = {
      id: 1,
      name: '测试产品',
      category: '电子产品',
      price: 99.99,
      stockStatus: 'IN_STOCK'
    }

    vi.mocked(productService.createProduct).mockResolvedValue(newProduct)

    const result = await store.createProduct({
      name: '测试产品',
      category: '电子产品',
      price: 99.99
    })

    expect(result).toEqual(newProduct)
    expect(store.products).toContain(newProduct)
    expect(store.error).toBe(null)
  })

  it('handles product creation error', async () => {
    const error = new Error('产品名称已存在')
    vi.mocked(productService.createProduct).mockRejectedValue(error)

    try {
      await store.createProduct({
        name: '重复产品',
        category: '电子产品',
        price: 99.99
      })
    } catch (e) {
      expect(e).toBe(error)
    }

    expect(store.error).toBe('产品名称已存在')
  })

  it('validates product name availability', async () => {
    vi.mocked(productService.validateProductName).mockResolvedValue({
      available: true,
      message: '产品名称可用'
    })

    const result = await store.validateProductName('新产品')

    expect(result.available).toBe(true)
    expect(result.message).toBe('产品名称可用')
  })

  it('uploads product image', async () => {
    const file = new File(['test'], 'test.jpg', { type: 'image/jpeg' })
    const uploadResult = {
      imageUrl: '/uploads/test.jpg',
      message: '图片上传成功'
    }

    vi.mocked(productService.uploadProductImage).mockResolvedValue(uploadResult)

    const result = await store.uploadProductImage(file)

    expect(result).toEqual(uploadResult)
  })

  it('sets loading state during async operations', async () => {
    vi.mocked(productService.createProduct).mockImplementation(() =>
      new Promise(resolve => setTimeout(() => resolve({ id: 1 }), 100))
    )

    const promise = store.createProduct({ name: 'Test' })
    expect(store.loading).toBe(true)

    await promise
    expect(store.loading).toBe(false)
  })

  it('fetches all products', async () => {
    const products = [
      { id: 1, name: '产品1' },
      { id: 2, name: '产品2' }
    ]

    vi.mocked(productService.fetchProducts).mockResolvedValue(products)

    await store.fetchProducts()

    expect(store.products).toEqual(products)
    expect(store.loading).toBe(false)
  })

  it('finds product by id', () => {
    store.products = [
      { id: 1, name: '产品1' },
      { id: 2, name: '产品2' }
    ]

    const product = store.getProductById(2)
    expect(product.name).toBe('产品2')
  })

  it('calculates total products count', () => {
    store.products = [
      { id: 1, name: '产品1' },
      { id: 2, name: '产品2' },
      { id: 3, name: '产品3' }
    ]

    expect(store.totalProducts).toBe(3)
  })

  it('filters products by category', () => {
    store.products = [
      { id: 1, name: '产品1', category: '电子产品' },
      { id: 2, name: '产品2', category: '服装' },
      { id: 3, name: '产品3', category: '电子产品' }
    ]

    const electronics = store.getProductsByCategory('电子产品')
    expect(electronics.length).toBe(2)
  })

  it('clears error state', () => {
    store.error = 'Some error'
    store.clearError()
    expect(store.error).toBe(null)
  })
})