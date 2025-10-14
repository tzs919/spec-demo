import { describe, it, expect, beforeEach, vi } from 'vitest'
import { mount } from '@vue/test-utils'
import { createVuetify } from 'vuetify'
import ProductForm from '@/components/ProductForm.vue'

const vuetify = createVuetify()

describe('ProductForm.vue', () => {
  let wrapper: any

  beforeEach(() => {
    wrapper = mount(ProductForm, {
      global: {
        plugins: [vuetify]
      }
    })
  })

  it('renders product form with all fields', () => {
    expect(wrapper.find('input[name="name"]').exists()).toBe(true)
    expect(wrapper.find('select[name="category"]').exists()).toBe(true)
    expect(wrapper.find('input[name="price"]').exists()).toBe(true)
    expect(wrapper.find('textarea[name="description"]').exists()).toBe(true)
    expect(wrapper.find('select[name="stockStatus"]').exists()).toBe(true)
    expect(wrapper.find('input[name="stockQuantity"]').exists()).toBe(true)
    expect(wrapper.find('input[type="file"]').exists()).toBe(true)
  })

  it('validates required fields', async () => {
    const submitButton = wrapper.find('button[type="submit"]')
    await submitButton.trigger('click')

    expect(wrapper.emitted('submit')).toBeUndefined()
    expect(wrapper.find('.error-message').exists()).toBe(true)
  })

  it('emits submit event with form data', async () => {
    await wrapper.find('input[name="name"]').setValue('测试产品')
    await wrapper.find('select[name="category"]').setValue('电子产品')
    await wrapper.find('input[name="price"]').setValue('99.99')
    await wrapper.find('textarea[name="description"]').setValue('测试描述')
    await wrapper.find('select[name="stockStatus"]').setValue('IN_STOCK')
    await wrapper.find('input[name="stockQuantity"]').setValue('100')

    await wrapper.find('form').trigger('submit')

    expect(wrapper.emitted('submit')).toBeTruthy()
    const submitData = wrapper.emitted('submit')[0][0]
    expect(submitData.name).toBe('测试产品')
    expect(submitData.category).toBe('电子产品')
    expect(submitData.price).toBe(99.99)
  })

  it('validates price format', async () => {
    await wrapper.find('input[name="price"]').setValue('-10')
    await wrapper.find('form').trigger('submit')

    expect(wrapper.emitted('submit')).toBeUndefined()
    expect(wrapper.find('.price-error').text()).toContain('价格必须大于0')
  })

  it('handles image upload', async () => {
    const file = new File(['test'], 'test.jpg', { type: 'image/jpeg' })
    const input = wrapper.find('input[type="file"]')

    Object.defineProperty(input.element, 'files', {
      value: [file],
      writable: false
    })

    await input.trigger('change')

    expect(wrapper.vm.selectedImage).toBeTruthy()
  })

  it('validates image file type', async () => {
    const file = new File(['test'], 'test.pdf', { type: 'application/pdf' })
    const input = wrapper.find('input[type="file"]')

    Object.defineProperty(input.element, 'files', {
      value: [file],
      writable: false
    })

    await input.trigger('change')

    expect(wrapper.find('.file-error').text()).toContain('只支持JPG和PNG格式')
  })

  it('validates image file size', async () => {
    const largeFile = new File([new ArrayBuffer(3 * 1024 * 1024)], 'large.jpg', { type: 'image/jpeg' })
    const input = wrapper.find('input[type="file"]')

    Object.defineProperty(input.element, 'files', {
      value: [largeFile],
      writable: false
    })

    await input.trigger('change')

    expect(wrapper.find('.file-error').text()).toContain('文件大小不能超过2MB')
  })

  it('clears form on reset', async () => {
    await wrapper.find('input[name="name"]').setValue('测试产品')
    await wrapper.find('input[name="price"]').setValue('99.99')

    await wrapper.find('button[type="reset"]').trigger('click')

    expect(wrapper.find('input[name="name"]').element.value).toBe('')
    expect(wrapper.find('input[name="price"]').element.value).toBe('')
  })
})