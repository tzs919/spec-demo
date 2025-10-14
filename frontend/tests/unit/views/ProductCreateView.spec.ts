import { describe, it, expect, beforeEach, vi } from 'vitest'
import { mount } from '@vue/test-utils'
import { createVuetify } from 'vuetify'
import { createPinia } from 'pinia'
import { createRouter, createWebHistory } from 'vue-router'
import ProductCreateView from '@/views/ProductCreateView.vue'

const vuetify = createVuetify()
const pinia = createPinia()
const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/products/create', component: ProductCreateView },
    { path: '/products', component: { template: '<div>Products List</div>' } }
  ]
})

describe('ProductCreateView.vue', () => {
  let wrapper: any

  beforeEach(async () => {
    router.push('/products/create')
    await router.isReady()

    wrapper = mount(ProductCreateView, {
      global: {
        plugins: [vuetify, pinia, router]
      }
    })
  })

  it('renders page title and form', () => {
    expect(wrapper.find('h1').text()).toContain('创建新产品')
    expect(wrapper.findComponent({ name: 'ProductForm' }).exists()).toBe(true)
  })

  it('handles successful product creation', async () => {
    const productForm = wrapper.findComponent({ name: 'ProductForm' })
    const mockProductData = {
      name: '测试产品',
      category: '电子产品',
      price: 99.99,
      description: '测试描述',
      stockStatus: 'IN_STOCK',
      stockQuantity: 100
    }

    await productForm.vm.$emit('submit', mockProductData)

    expect(wrapper.vm.loading).toBe(true)
  })

  it('shows success message after creation', async () => {
    const productForm = wrapper.findComponent({ name: 'ProductForm' })
    const mockProductData = {
      name: '测试产品',
      category: '电子产品',
      price: 99.99
    }

    await productForm.vm.$emit('submit', mockProductData)

    // 模拟成功响应
    wrapper.vm.loading = false
    wrapper.vm.showSuccessMessage = true
    await wrapper.vm.$nextTick()

    expect(wrapper.find('.success-message').exists()).toBe(true)
    expect(wrapper.find('.success-message').text()).toContain('产品创建成功')
  })

  it('handles creation error', async () => {
    const productForm = wrapper.findComponent({ name: 'ProductForm' })
    const mockProductData = {
      name: '已存在的产品',
      category: '电子产品',
      price: 99.99
    }

    await productForm.vm.$emit('submit', mockProductData)

    // 模拟错误响应
    wrapper.vm.loading = false
    wrapper.vm.errorMessage = '产品名称已存在'
    await wrapper.vm.$nextTick()

    expect(wrapper.find('.error-message').exists()).toBe(true)
    expect(wrapper.find('.error-message').text()).toContain('产品名称已存在')
  })

  it('navigates back on cancel', async () => {
    const cancelButton = wrapper.find('button.cancel-button')
    await cancelButton.trigger('click')

    expect(router.currentRoute.value.path).toBe('/products')
  })

  it('validates name availability in real-time', async () => {
    const nameInput = wrapper.find('input[name="name"]')
    await nameInput.setValue('新产品名称')

    // 等待防抖延迟
    await new Promise(resolve => setTimeout(resolve, 500))

    expect(wrapper.vm.nameAvailable).toBeDefined()
  })

  it('disables submit button while loading', async () => {
    wrapper.vm.loading = true
    await wrapper.vm.$nextTick()

    const submitButton = wrapper.find('button[type="submit"]')
    expect(submitButton.attributes('disabled')).toBeDefined()
  })

  it('clears form after successful creation', async () => {
    const productForm = wrapper.findComponent({ name: 'ProductForm' })
    const mockProductData = {
      name: '测试产品',
      category: '电子产品',
      price: 99.99
    }

    await productForm.vm.$emit('submit', mockProductData)

    // 模拟成功响应
    wrapper.vm.handleSuccess()
    await wrapper.vm.$nextTick()

    expect(productForm.vm.formData.name).toBe('')
    expect(productForm.vm.formData.price).toBe(null)
  })
})